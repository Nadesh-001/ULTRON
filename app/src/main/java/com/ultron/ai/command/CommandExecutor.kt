package com.ultron.ai.command

import android.util.Log
import com.ultron.ai.agent.LearnedCommands
import com.ultron.ai.core.CommandRouter
import com.ultron.ai.core.modes.ModeEngine
import java.time.LocalDateTime
import com.ultron.ai.domain.model.CommandResult
import com.ultron.ai.service.UltronAccessibilityService
import com.ultron.ai.service.links.LinkOpener
import com.ultron.ai.service.links.QuickLinkStore
import com.ultron.ai.service.mail.MailAssistant
import com.ultron.ai.service.messages.MessageAssistant
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONObject
import java.util.concurrent.TimeUnit

/**
 * Carries out what the user asked for, the same way whether it was typed in
 * the chat or said aloud.
 *
 * Before this existed the chat and the voice service each had their own copy
 * of every command, and the copies had drifted: the chat caught failures and
 * the voice loop did not, so one exception in a spoken command silenced
 * ULTRON for the rest of the turn. One implementation means one behaviour.
 */
// One collaborator per kind of command, plus the two that hold a pending
// "text?"; grouping them would only hide that.
@Suppress("LongParameterList")
class CommandExecutor(
    private val router: CommandRouter,
    private val phone: PhoneActions,
    private val planner: PlannerActions,
    private val info: InfoActions,
    private val mail: MailAssistant,
    private val io: CoroutineDispatcher = Dispatchers.IO,
    private val messages: MessageAssistant? = null,
    private val learned: LearnedCommands? = null,
    private val now: () -> LocalDateTime = LocalDateTime::now,
    private val modes: ModeEngine? = null,
    /** The owner's quick links: their phrases come before everything else. */
    private val links: QuickLinkStore? = null,
    private val opener: LinkOpener? = null,
    /** Whether the phone is locked, and whether the owner's voice is verified ([LockPolicy]). */
    private val lock: suspend () -> Pair<Boolean, Boolean> = { false to true },
    /** What the owner allows on a locked phone (settings). */
    private val lockLevel: suspend () -> LockPolicy.Level = { LockPolicy.Level.VOICE },
    /** Android's own unlock screen, when a command needs the phone unlocked. */
    private val unlocker: Unlocker = Unlocker { Unlocker.Result.CANNOT_ASK }
) {

    /** What came of a command. Most are a reply; three need the caller. */
    sealed interface Outcome {
        data class Reply(val text: String) : Outcome

        /** Plain conversation: the caller asks the model, in its own way. */
        data class Conversation(val text: String) : Outcome

        /** Needs the screen captured, which only the app's UI can start. */
        data object NeedsScreen : Outcome

        /** Needs a file picked, which only the app's UI can start. */
        data class NeedsFile(val hint: String?) : Outcome

        /** Done, and nothing is to be said or kept: a silent quick link. */
        data object Silent : Outcome
    }

    companion object {
        private const val TAG = "CommandExecutor"
        private const val FAILED_EN = "Couldn't do that: "

        /** Whether [reply] is this executor's report of a command that threw. */
        fun isFailure(reply: String): Boolean = reply.startsWith(FAILED_EN)
    }

    /** True when the last [route] was answered from what the model taught, not the patterns. */
    @Volatile
    var lastRouteLearned = false
        private set

    /**
     * What [text] asks for: the phrase patterns first, then phrases the model
     * worked out before ([LearnedCommands]); anything else is conversation.
     * Each call also lets the learner hear a "text, text text" about its last lesson.
     */
    fun route(text: String): CommandResult {
        learned?.noteReply(text)
        // The owner's own phrases for their sites, before anything else reads them.
        links?.match(text)?.let {
            lastRouteLearned = false
            return CommandResult.OpenLink(it.name, it.url, it.silent)
        }
        // The owner's own modes come first: one named "text" means theirs, not the DND phrase.
        modes?.route(text)?.let {
            lastRouteLearned = false
            return it
        }
        val routed = router.route(text)
        val fromLesson = if (routed is CommandResult.ChatMessage) learned?.command(text, now()) else null
        lastRouteLearned = fromLesson != null
        return fromLesson ?: routed
    }

    /**
     * An answer to a pending "text?", or null if [text] is not one. Must
     * be asked before [route]: "text" to a draft is not a request.
     */
    suspend fun answerPending(text: String, russian: Boolean): String? =
        modes?.answerPending(text, russian)
            ?: mail.answerPending(text, russian)
            ?: messages?.answerPending(text, russian)
            ?: phone.answerPending(text, russian)

    /**
     * The answer to a question that would send something was not heard:
     * nothing is sent on a later "text". True when such a question was waiting.
     */
    fun dropPending(): Boolean = phone.dropPending()

    /** After an answer to [answerPending]: keep listening, the owner has more to say. */
    fun awaitsMore(): Boolean = messages?.takeFollowUp() == true

    /**
     * Runs [command]. Never throws for an ordinary failure — it becomes a
     * reply the user hears or reads, rather than an exception that ends the
     * turn without a word.
     */
    suspend fun execute(command: CommandResult, russian: Boolean): Outcome =
        if (command is CommandResult.Sequence) inOrder(command.steps, russian) else single(command, russian)

    /**
     * Each step is carried out even if an earlier one failed — "text text"
     * for the alarm should not also cost the user the flashlight — and the
     * replies are said together.
     */
    private suspend fun inOrder(steps: List<CommandResult>, russian: Boolean): Outcome {
        val replies = steps.mapNotNull { step ->
            when (val outcome = single(step, russian)) {
                is Outcome.Reply -> outcome.text
                Outcome.Silent -> null
                // Not produced by the router inside a sequence; said rather than dropped.
                else -> "That needs doing on its own."
            }
        }.filter { it.isNotBlank() }
        return Outcome.Reply(replies.joinToString(" ") { it.trim().let { r -> if (r.last() in ".!?…") r else "$r." } })
    }

    private fun openLink(link: CommandResult.OpenLink, russian: Boolean): Outcome {
        val opened = opener?.open(link.url) == true
        return when {
            opened && link.silent -> Outcome.Silent
            opened -> Outcome.Reply("Opening ${link.name}.")
            else -> Outcome.Reply("No browser to open it.")
        }
    }

    /** A step inside a mode always yields words. */
    private fun replyOf(outcome: Outcome, russian: Boolean): String =
        (outcome as? Outcome.Reply)?.text
            ?: "That needs doing on its own."

    private suspend fun single(command: CommandResult, russian: Boolean): Outcome {
        val (locked, verified) = lock()
        val decision = LockPolicy.decide(command, locked, verified, lockLevel())
        val refusal = LockPolicy.refusal(decision, unlocker, russian)
        return refusal?.let { Outcome.Reply(it) } ?: carryOut(command, russian)
    }

    private suspend fun carryOut(command: CommandResult, russian: Boolean): Outcome = try {
        // Every action here may touch a content provider, a system service
        // or the network.
        withContext(io) {
            when (command) {
                is CommandResult.Phone -> Outcome.Reply(phone.run(command, russian))
                is CommandResult.Planner -> Outcome.Reply(planner.run(command, russian))
                is CommandResult.Info -> Outcome.Reply(info.run(command, russian))
                is CommandResult.ChatMessage -> Outcome.Conversation(command.text)
                is CommandResult.OpenLink -> openLink(command, russian)
                is CommandResult.AnalyzeScreen -> Outcome.NeedsScreen
                is CommandResult.ReadScreen -> Outcome.Reply(readAccessibilityScreen())
                is CommandResult.AnalyzeFile -> Outcome.NeedsFile(command.fileHint)
                is CommandResult.Webhook -> Outcome.Reply(executeWebhook(command))
                is CommandResult.Sequence -> inOrder(command.steps, russian)
                is CommandResult.Mode -> Outcome.Reply(
                    modes?.handle(command, russian, router = { router.route(it) }) { step ->
                        replyOf(single(step, russian), russian)
                    }
                        ?: "Modes aren't available."
                )
            }
        }
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        Log.e(TAG, "${command::class.simpleName} failed: ${e.message}")
        Outcome.Reply("$FAILED_EN${e.message}")
    }

    private fun readAccessibilityScreen(): String {
        val service = UltronAccessibilityService.instance
            ?: return "Accessibility service is not enabled. Enable ULTRON Accessibility in Settings to read the active screen."
        val snapshot = service.captureScreenContext()
        return if (snapshot.isBlank()) {
            "No readable screen content was detected on the active window."
        } else {
            snapshot
        }
    }

    private fun executeWebhook(cmd: CommandResult.Webhook): String {
        val url = cmd.url.trim()
        if (!url.startsWith("https://", ignoreCase = true)) {
            return "Webhook blocked: only HTTPS URLs are permitted."
        }
        val client = OkHttpClient.Builder()
            .connectTimeout(10, TimeUnit.SECONDS)
            .readTimeout(10, TimeUnit.SECONDS)
            .build()
        val reqBuilder = Request.Builder().url(url)
        cmd.headersJson?.let { raw ->
            runCatching {
                val obj = JSONObject(raw)
                obj.keys().forEach { key -> reqBuilder.addHeader(key, obj.optString(key)) }
            }
        }
        val method = cmd.method.uppercase()
        if (method == "GET") {
            reqBuilder.get()
        } else {
            val mediaType = "application/json; charset=utf-8".toMediaType()
            val body = (cmd.body ?: "{}").toRequestBody(mediaType)
            reqBuilder.method(method, body)
        }
        return client.newCall(reqBuilder.build()).execute().use { resp ->
            if (resp.isSuccessful) {
                "Webhook $method succeeded (${resp.code})."
            } else {
                "Webhook $method returned HTTP ${resp.code}."
            }
        }
    }
}
