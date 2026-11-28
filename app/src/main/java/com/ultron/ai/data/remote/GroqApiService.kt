package com.ultron.ai.data.remote

import com.ultron.ai.core.GroqModels
import com.ultron.ai.data.remote.dto.ApiMessage
import com.ultron.ai.data.remote.dto.ChatCompletionChunk
import com.ultron.ai.data.remote.dto.ChatCompletionRequest
import com.ultron.ai.data.remote.dto.ToolDefinition
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.channels.ProducerScope
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.channelFlow
import kotlinx.coroutines.flow.filterIsInstance
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import okhttp3.Call
import okhttp3.Callback
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.MultipartBody
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.Response
import okhttp3.RequestBody.Companion.asRequestBody
import okhttp3.RequestBody.Companion.toRequestBody
import java.io.BufferedReader
import java.io.File
import java.io.IOException
import java.util.concurrent.TimeUnit
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException

class GroqApiService private constructor(
    private val client: OkHttpClient,
    private val json: Json
) {

    data class ApiUsageTelemetry(
        val modelId: String,
        val inputTokens: Int,
        val outputTokens: Int,
        val latencyMs: Long,
        val httpStatus: Int,
        val isSuccess: Boolean,
        val isFailover: Boolean = false,
        val errorMessage: String? = null,
        val remainingRpm: Int? = null,
        val totalRpm: Int? = null,
        val remainingTpm: Int? = null,
        val totalTpm: Int? = null,
        val resetSeconds: Int? = null
    )

    @Volatile
    var telemetryListener: ((ApiUsageTelemetry) -> Unit)? = null

    companion object {
        private const val BASE_URL = "https://api.groq.com/openai/v1/chat/completions"
        private const val WHISPER_URL = "https://api.groq.com/openai/v1/audio/transcriptions"
        private const val MODELS_URL = "https://api.groq.com/openai/v1/models"
        private const val WHISPER_MODEL = "whisper-large-v3-turbo"

        /** Text chat: room for a real answer, but not an essay. */
        const val DEFAULT_MAX_TOKENS = 800

        /** Searching takes reasoning tokens of its own before the short answer. */
        private const val BROWSE_MAX_TOKENS = 1500

        /** Spoken replies are one or two sentences — anything more is a bug, not a feature. */
        const val VOICE_MAX_TOKENS = 150

        fun create(): GroqApiService {
            val client = OkHttpClient.Builder()
                .connectTimeout(30, TimeUnit.SECONDS)
                .readTimeout(120, TimeUnit.SECONDS)
                .writeTimeout(30, TimeUnit.SECONDS)
                .build()

            return GroqApiService(client, groqJson)
        }

        /** With a client of the test's own (a fake server behind an interceptor). */
        internal fun create(client: OkHttpClient): GroqApiService = GroqApiService(client, groqJson)
    }

    fun streamCompletion(
        apiKey: String,
        messages: List<ApiMessage>,
        model: String = GroqModels.fallback(GroqModels.Role.CHAT),
        maxTokens: Int = DEFAULT_MAX_TOKENS
    ): Flow<String> = streamChat(apiKey, messages, model, maxTokens)
        .filterIsInstance<ChatEvent.Text>()
        .map { it.token }

    /**
     * A streamed reply that may also ask to use [tools]. Text is emitted as
     * it arrives; tool calls, which come in pieces, are emitted once whole.
     */
    fun streamChat(
        apiKey: String,
        messages: List<ApiMessage>,
        model: String = GroqModels.fallback(GroqModels.Role.CHAT),
        maxTokens: Int = DEFAULT_MAX_TOKENS,
        tools: List<ToolDefinition>? = null
    ): Flow<ChatEvent> {
        val offered = tools?.takeIf { it.isNotEmpty() }
        val thorough = offered != null
        val request = ChatCompletionRequest(
            model = model,
            messages = messages,
            maxTokens = GroqModels.tokenBudget(model, maxTokens, thorough),
            stream = true,
            reasoningEffort = GroqModels.reasoningEffort(model, thorough),
            tools = offered
        )

        val requestBody = json.encodeToString(
            ChatCompletionRequest.serializer(),
            request
        ).toRequestBody("application/json".toMediaType())

        val activeKey = DualApiKeyPool.resolveKey(apiKey)
        val httpRequest = Request.Builder()
            .url(BASE_URL)
            .addHeader("Authorization", "Bearer $activeKey")
            .addHeader("Content-Type", "application/json")
            .post(requestBody)
            .build()

        val startedAt = System.currentTimeMillis()
        val estInputTokens = (messages.sumOf { it.content.length } / 4).coerceAtLeast(1)
        var measuredInput = 0
        var measuredOutput = 0
        var outputChars = 0

        return streamed(httpRequest, model = model, startedAt = startedAt, onUsage = {
            ApiUsageTelemetry(
                modelId = model,
                inputTokens = if (measuredInput > 0) measuredInput else estInputTokens,
                outputTokens = if (measuredOutput > 0) measuredOutput else (outputChars / 4).coerceAtLeast(if (outputChars > 0) 1 else 0),
                latencyMs = (System.currentTimeMillis() - startedAt).coerceAtLeast(1),
                httpStatus = 200,
                isSuccess = true
            )
        }) { reader ->
            val toolCalls = ToolCallAssembler()
            for (data in events(reader)) {
                runCatching {
                    val obj = json.parseToJsonElement(data).jsonObject
                    val usageObj = obj["usage"]?.jsonObject
                        ?: obj["x_groq"]?.jsonObject?.get("usage")?.jsonObject
                    usageObj?.let { u ->
                        u["prompt_tokens"]?.jsonPrimitive?.content?.toIntOrNull()?.let { measuredInput = it }
                        u["completion_tokens"]?.jsonPrimitive?.content?.toIntOrNull()?.let { measuredOutput = it }
                    }
                }
                val delta = json.decodeFromString(ChatCompletionChunk.serializer(), data)
                    .choices.firstOrNull()?.delta ?: continue
                delta.content?.takeIf { it.isNotEmpty() }?.let {
                    outputChars += it.length
                    send(ChatEvent.Text(it))
                }
                delta.toolCalls?.let { toolCalls.add(it) }
            }
            toolCalls.calls().takeIf { it.isNotEmpty() }?.let { send(ChatEvent.ToolCalls(it)) }
        }
    }

    /**
     * A streamed reply that stops with its caller. The call is made once;
     * when the collector goes away — cancelled, or simply done — the HTTP
     * call is cancelled too, so a stalled socket isn't left reading for up
     * to the two-minute timeout. The response is closed on every path.
     */
    private fun <T> streamed(
        request: Request,
        model: String = "unknown",
        startedAt: Long = System.currentTimeMillis(),
        onUsage: (() -> ApiUsageTelemetry)? = null,
        read: suspend ProducerScope<T>.(BufferedReader) -> Unit
    ): Flow<T> =
        channelFlow {
            val call = client.newCall(request)
            val reading = launch(Dispatchers.IO) {
                try {
                    call.execute().use { response ->
                        if (!response.isSuccessful) {
                            val err = failure(response)
                            emitTelemetry(response, model, startedAt, isSuccess = false, errorMessage = err.message)
                            throw err
                        }
                        val body = response.body ?: throw GroqApiException(code = 0, message = "Empty response body")
                        body.charStream().buffered().use { read(it) }
                        val base = onUsage?.invoke() ?: ApiUsageTelemetry(
                            modelId = model,
                            inputTokens = 0,
                            outputTokens = 0,
                            latencyMs = (System.currentTimeMillis() - startedAt).coerceAtLeast(1),
                            httpStatus = response.code,
                            isSuccess = true
                        )
                        emitTelemetry(response, model, startedAt, base = base, isSuccess = true)
                    }
                } catch (e: IOException) {
                    // Our own cancel breaks the read; that is the caller leaving, not a network error.
                    if (call.isCanceled()) throw CancellationException("Request cancelled").apply { initCause(e) }
                    telemetryListener?.invoke(
                        ApiUsageTelemetry(
                            modelId = model,
                            inputTokens = 0,
                            outputTokens = 0,
                            latencyMs = (System.currentTimeMillis() - startedAt).coerceAtLeast(1),
                            httpStatus = 0,
                            isSuccess = false,
                            errorMessage = e.message
                        )
                    )
                    throw e
                }
            }
            try {
                reading.join()
            } finally {
                call.cancel()
            }
        }

    private fun emitTelemetry(
        response: Response,
        model: String,
        startedAt: Long,
        base: ApiUsageTelemetry? = null,
        isSuccess: Boolean,
        errorMessage: String? = null
    ) {
        val remRpm = response.header("x-ratelimit-remaining-requests")?.toIntOrNull()
        val totRpm = response.header("x-ratelimit-limit-requests")?.toIntOrNull()
        val remTpm = response.header("x-ratelimit-remaining-tokens")?.toIntOrNull()
        val totTpm = response.header("x-ratelimit-limit-tokens")?.toIntOrNull()
        val resetSec = parseResetSeconds(
            response.header("x-ratelimit-reset-requests")
                ?: response.header("x-ratelimit-reset-tokens")
        )
        val latency = (System.currentTimeMillis() - startedAt).coerceAtLeast(1)
        val event = (base ?: ApiUsageTelemetry(
            modelId = model,
            inputTokens = 0,
            outputTokens = 0,
            latencyMs = latency,
            httpStatus = response.code,
            isSuccess = isSuccess,
            errorMessage = errorMessage
        )).copy(
            httpStatus = response.code,
            latencyMs = latency,
            isSuccess = isSuccess,
            errorMessage = errorMessage,
            remainingRpm = remRpm,
            totalRpm = totRpm,
            remainingTpm = remTpm,
            totalTpm = totTpm,
            resetSeconds = resetSec
        )
        telemetryListener?.invoke(event)
    }

    private fun parseResetSeconds(raw: String?): Int? {
        if (raw.isNullOrBlank()) return null
        val m = Regex("""(?:(\d+)m)?(?:([\d.]+)s)?(?:(\d+)ms)?""").matchEntire(raw.trim()) ?: return null
        val mins = m.groupValues[1].toIntOrNull() ?: 0
        val secs = m.groupValues[2].toDoubleOrNull()?.toInt() ?: 0
        val ms = m.groupValues[3].toIntOrNull() ?: 0
        return (mins * 60 + secs + if (ms > 0 && mins == 0 && secs == 0) 1 else 0).takeIf { it > 0 }
    }

    /**
     * Sends [request] and reads the reply with [read], cancelling the HTTP
     * call when the caller is cancelled. The response is always closed.
     */
    private suspend fun <T> send(request: Request, read: (Response) -> T): T {
        val call = client.newCall(request)
        return suspendCancellableCoroutine { continuation ->
            continuation.invokeOnCancellation { call.cancel() }
            call.enqueue(object : Callback {
                override fun onFailure(call: Call, e: IOException) {
                    continuation.resumeWithException(e)
                }

                override fun onResponse(call: Call, response: Response) {
                    // A late reply to a cancelled caller is dropped; the response is closed either way.
                    response.use { runCatching { read(it) } }
                        .onSuccess { continuation.resume(it) }
                        .onFailure { continuation.resumeWithException(it) }
                }
            })
        }
    }

    fun analyzeImage(
        apiKey: String,
        imageBase64: String,
        prompt: String = "Describe what you see on this screen in detail. " +
            "Answer in the same language as the user's question.",
        model: String = GroqModels.fallback(GroqModels.Role.VISION)
    ): Flow<String> {
        val messagesJson = JsonArray(listOf(
            JsonObject(mapOf(
                "role" to JsonPrimitive("user"),
                "content" to JsonArray(listOf(
                    JsonObject(mapOf(
                        "type" to JsonPrimitive("text"),
                        "text" to JsonPrimitive(prompt)
                    )),
                    JsonObject(mapOf(
                        "type" to JsonPrimitive("image_url"),
                        "image_url" to JsonObject(mapOf(
                            "url" to JsonPrimitive(
                                "data:${if (imageBase64.startsWith("iVBOR")) "image/png" else "image/jpeg"};base64,$imageBase64"
                            )
                        ))
                    ))
                ))
            ))
        ))

        val bodyJson = JsonObject(mapOf(
            "model" to JsonPrimitive(model),
            "messages" to messagesJson,
            "max_tokens" to JsonPrimitive(4096),
            "stream" to JsonPrimitive(true)
        ))

        val requestBody = bodyJson.toString().toRequestBody("application/json".toMediaType())

        val activeKey = DualApiKeyPool.resolveKey(apiKey)
        val httpRequest = Request.Builder()
            .url(BASE_URL)
            .addHeader("Authorization", "Bearer $activeKey")
            .addHeader("Content-Type", "application/json")
            .post(requestBody)
            .build()

        val startedAt = System.currentTimeMillis()
        var outputChars = 0
        val estInputTokens = (prompt.length / 4).coerceAtLeast(1) + 256

        return streamed(httpRequest, model = model, startedAt = startedAt, onUsage = {
            ApiUsageTelemetry(
                modelId = model,
                inputTokens = estInputTokens,
                outputTokens = (outputChars / 4).coerceAtLeast(if (outputChars > 0) 1 else 0),
                latencyMs = (System.currentTimeMillis() - startedAt).coerceAtLeast(1),
                httpStatus = 200,
                isSuccess = true
            )
        }) { reader ->
            for (data in events(reader)) {
                val choices = json.parseToJsonElement(data).jsonObject["choices"]?.jsonArray ?: continue
                val delta = choices.firstOrNull()?.jsonObject?.get("delta")?.jsonObject
                delta?.get("content")?.jsonPrimitive?.content?.let {
                    outputChars += it.length
                    send(it)
                }
            }
        }
    }

    fun analyzeText(
        apiKey: String,
        text: String,
        prompt: String = "Analyze the following content and provide insights:",
        model: String = GroqModels.fallback(GroqModels.Role.CHAT)
    ): Flow<String> {
        val messages = listOf(
            ApiMessage(role = "user", content = "$prompt\n\n$text")
        )
        return streamCompletion(apiKey, messages, model)
    }

    /**
     * Asks [model] a question it answers after searching the web with Groq's
     * built-in `browser_search` tool. Not streamed: the searching happens on
     * Groq's side and only the finished answer is worth having.
     */
    suspend fun browse(apiKey: String, model: String, system: String, question: String): String {
        val body = JsonObject(
            mapOf(
                "model" to JsonPrimitive(model),
                "reasoning_effort" to JsonPrimitive("low"),
                "max_tokens" to JsonPrimitive(BROWSE_MAX_TOKENS),
                "tools" to JsonArray(listOf(JsonObject(mapOf("type" to JsonPrimitive("browser_search"))))),
                "messages" to JsonArray(
                    listOf(
                        JsonObject(mapOf("role" to JsonPrimitive("system"), "content" to JsonPrimitive(system))),
                        JsonObject(mapOf("role" to JsonPrimitive("user"), "content" to JsonPrimitive(question)))
                    )
                )
            )
        )
        val activeKey = DualApiKeyPool.resolveKey(apiKey)
        val request = Request.Builder()
            .url(BASE_URL)
            .addHeader("Authorization", "Bearer $activeKey")
            .post(body.toString().toRequestBody("application/json".toMediaType()))
            .build()
        return send(request) { response ->
            if (!response.isSuccessful) throw failure(response)
            json.parseToJsonElement(response.body?.string().orEmpty()).jsonObject["choices"]?.jsonArray?.firstOrNull()
                ?.jsonObject?.get("message")?.jsonObject?.get("content")?.jsonPrimitive?.content.orEmpty()
                .ifBlank { throw GroqApiException(0, "The search returned no answer") }
        }
    }

    /** Ids of the models this key can use right now. */
    fun listModels(apiKey: String): Set<String> {
        val activeKey = DualApiKeyPool.resolveKey(apiKey)
        val request = Request.Builder().url(MODELS_URL).addHeader("Authorization", "Bearer $activeKey").get().build()
        client.newCall(request).execute().use { response ->
            val body = response.body?.string().orEmpty()
            if (!response.isSuccessful) throw GroqApiException(response.code, parseErrorMessage(response.code, body))
            val data = json.parseToJsonElement(body).jsonObject["data"]?.jsonArray ?: return emptySet()
            return data.mapNotNull { it.jsonObject["id"]?.jsonPrimitive?.content }.toSet()
        }
    }

    /** @param prompt words to expect — the owner's contacts — so names come back spelled right */
    suspend fun transcribeAudio(
        apiKey: String,
        audioFile: File,
        language: String? = null,
        prompt: String? = null
    ): String {
        val fileBody = audioFile.asRequestBody("audio/wav".toMediaType())

        val multipartBuilder = MultipartBody.Builder()
            .setType(MultipartBody.FORM)
            .addFormDataPart("file", audioFile.name, fileBody)
            .addFormDataPart("model", WHISPER_MODEL)
            .addFormDataPart("response_format", "json")

        if (language != null) {
            multipartBuilder.addFormDataPart("language", language)
        }
        if (prompt != null) {
            multipartBuilder.addFormDataPart("prompt", prompt)
        }

        val activeKey = DualApiKeyPool.resolveKey(apiKey)
        val httpRequest = Request.Builder()
            .url(WHISPER_URL)
            .addHeader("Authorization", "Bearer $activeKey")
            .post(multipartBuilder.build())
            .build()

        return send(httpRequest) { response ->
            if (!response.isSuccessful) throw failure(response)
            val body = response.body?.string() ?: throw GroqApiException(0, "Empty response")
            json.parseToJsonElement(body).jsonObject["text"]?.jsonPrimitive?.content ?: ""
        }
    }

}

/** The payloads of a server-sent-events stream, up to "[DONE]". */
private fun events(reader: BufferedReader): Sequence<String> =
    reader.lineSequence()
        .filter { it.startsWith("data: ") }
        .map { it.removePrefix("data: ").trim() }
        .takeWhile { it != "[DONE]" }

/** What an unsuccessful reply means, read from its body. */
private fun failure(response: Response): GroqApiException {
    val errorBody = response.body?.string() ?: "Unknown error"
    return GroqApiException(
        code = response.code,
        message = parseErrorMessage(response.code, errorBody),
        retryAfterMs = GroqApiException.retryAfterMs(errorBody)
    )
}

private const val HTTP_UNAUTHORIZED = 401
private const val HTTP_RATE_LIMITED = 429
private const val HTTP_UNAVAILABLE = 503

private fun parseErrorMessage(code: Int, body: String): String = when (code) {
    HTTP_UNAUTHORIZED -> "Invalid API key. Check your Groq API key in Settings."
    HTTP_RATE_LIMITED -> "Rate limit exceeded. Please wait a moment and try again."
    HTTP_UNAVAILABLE -> "Groq service is temporarily unavailable. Try again later."
    else -> "API error ($code): $body"
}

/**
 * @param retryAfterMs how long Groq said to wait, when it said; only rate
 *   limits carry it.
 */
class GroqApiException(
    val code: Int,
    override val message: String,
    val retryAfterMs: Long? = null
) : Exception(message) {
    /** This model's per-minute allowance is used up; another model has its own. */
    val rateLimited: Boolean
        get() = code == HTTP_TOO_MANY_REQUESTS

    /** The model's output could not be read back (it happens with browser search); a retry usually works. */
    val outputParseFailed: Boolean
        get() = message.contains("output_parse_failed")

    /** The model wrote a tool call Groq could not parse; another try usually works. */
    val toolUseFailed: Boolean
        get() = message.contains("tool_use_failed")

    /** The requested model is gone or not available to this key; worth re-picking. */
    val modelMissing: Boolean
        get() = code == HTTP_NOT_FOUND && message.contains("model_not_found") ||
            message.contains("does not exist or you do not have access")

    companion object {
        private const val HTTP_NOT_FOUND = 404
        private const val HTTP_TOO_MANY_REQUESTS = 429
        private const val MS_PER_SECOND = 1000

        private val tryAgainIn = Regex("""try again in ([\d.]+)(ms|s)""")

        /** Reads "Please try again in 2.3025s" (or "855ms") from a rate-limit reply. */
        fun retryAfterMs(body: String): Long? {
            val (amount, unit) = tryAgainIn.find(body)?.destructured ?: return null
            val value = amount.toDoubleOrNull() ?: return null
            return (if (unit == "s") value * MS_PER_SECOND else value).toLong()
        }
    }
}

/** How requests to Groq are written and replies read. Shared so tests use the same rules. */
internal val groqJson = Json {
    ignoreUnknownKeys = true
    isLenient = true
    encodeDefaults = true
    // Optional request fields such as reasoning_effort are left out rather
    // than sent as null, which models without that setting may reject.
    explicitNulls = false
}
