package com.ultron.ai.core.people

import com.ultron.ai.core.mail.Confirmation

/** Sends an SMS from the phone itself; [com.ultron.ai.service.messages.AndroidSms] on a real one. */
interface SmsLine {

    sealed interface Result {
        data object Sent : Result
        /** Android reported a failure: no signal, radio off, refused by the carrier… */
        data class Failed(val reason: String) : Result
        /** Handed to the radio, but no report came back in time. */
        data object Unconfirmed : Result
    }

    /** Telephony messaging supported and the phone can send messages. */
    fun canSend(): Boolean

    suspend fun send(number: String, text: String): Result
}

/**
 * "text SMS to person: «message»?" — and only a yes opens the SMS app with it prefilled.
 *
 * The message is prepared and prefilled via Intent.ACTION_SENDTO once confirmed.
 */
class SmsConfirmation(
    private val line: SmsLine,
    private val clock: () -> Long = System::currentTimeMillis
) {

    companion object {
        /** An answer comes within this, or the draft is gone. */
        const val TTL_MS = 60_000L
    }

    private class Draft(val name: String, val number: String, val text: String, val at: Long)

    @Volatile private var draft: Draft? = null

    /** Whether messages can be sent via prefilled SMS app. */
    val available: Boolean get() = line.canSend()

    /** Holds the message and asks. */
    fun ask(name: String, number: String, text: String, russian: Boolean): String {
        draft = Draft(name, number, text, clock())
        return "Send an SMS to $name: \"$text\"? Yes or no."
    }

    /** Forgets the draft; true when there was one. */
    fun drop(): Boolean = draft.also { draft = null } != null

    /** The answer to [ask], carried out; null when nothing was asked or [text] is a new request. */
    suspend fun answer(text: String, russian: Boolean): String? {
        val d = draft ?: return null
        draft = null
        if (clock() - d.at > TTL_MS) return null
        return when (Confirmation.classify(text)) {
            Confirmation.Answer.YES -> report(line.send(d.number, d.text), d.name, russian)
            Confirmation.Answer.NO -> "Not sending it."
            Confirmation.Answer.OTHER -> null
        }
    }

    private fun report(result: SmsLine.Result, name: String, russian: Boolean): String = when (result) {
        SmsLine.Result.Sent -> "Opened Messages for $name. Tap Send to dispatch."
        is SmsLine.Result.Failed ->
            "Couldn't open Messages: ${result.reason}."
        SmsLine.Result.Unconfirmed ->
            "Opened Messages for $name. Please check and send."
    }
}
