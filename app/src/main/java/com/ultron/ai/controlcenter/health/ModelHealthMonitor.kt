package com.ultron.ai.controlcenter.health

import com.ultron.ai.data.local.dao.UserPreferenceDao
import com.ultron.ai.data.remote.GroqApiService
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.withContext

/**
 * Real-time health, connectivity, and rate-limit header monitor.
 */
class ModelHealthMonitor(
    private val prefDao: UserPreferenceDao,
    private val groqApi: GroqApiService
) {

    enum class HealthStatus {
        HEALTHY,
        WARNING,
        UNAVAILABLE,
        UNSET
    }

    data class TelemetryState(
        val isGroqConnected: Boolean = false,
        val lastHttpStatus: Int = 0,
        val averageLatencyMs: Long = 0,
        val lastSuccessTimeAgo: String = "No requests yet",
        val remainingRpm: Int = 0,
        val totalRpm: Int = 30,
        val remainingTpm: Int = 0,
        val totalTpm: Int = 6_000,
        val rateLimitResetSeconds: Int = 0,
        val isChecking: Boolean = false,
        val statusMessage: String = "STANDBY • AWAITING CALL"
    )

    private val _telemetry = MutableStateFlow(TelemetryState())
    val telemetry: StateFlow<TelemetryState> = _telemetry.asStateFlow()

    @Volatile
    private var samples = 0L

    fun recordApiTelemetry(t: GroqApiService.ApiUsageTelemetry) {
        val current = _telemetry.value
        val nextAvg = if (samples == 0L) t.latencyMs else {
            ((current.averageLatencyMs * samples) + t.latencyMs) / (samples + 1)
        }
        samples++
        _telemetry.value = current.copy(
            isGroqConnected = t.isSuccess || (t.httpStatus in 200..499 && t.httpStatus != 401),
            lastHttpStatus = t.httpStatus,
            averageLatencyMs = nextAvg,
            lastSuccessTimeAgo = if (t.isSuccess) "Just now" else current.lastSuccessTimeAgo,
            remainingRpm = t.remainingRpm ?: current.remainingRpm,
            totalRpm = t.totalRpm ?: current.totalRpm,
            remainingTpm = t.remainingTpm ?: current.remainingTpm,
            totalTpm = t.totalTpm ?: current.totalTpm,
            rateLimitResetSeconds = t.resetSeconds ?: current.rateLimitResetSeconds,
            statusMessage = when {
                t.isSuccess -> "LIVE • ${t.httpStatus} OK (${t.latencyMs}ms)"
                t.httpStatus == 429 -> "RATE LIMITED • 429"
                t.httpStatus == 401 -> "AUTH FAILED • 401"
                else -> "ERROR • ${t.httpStatus}"
            }
        )
    }

    /**
     * Executes manual "Test Connection" ping to verify live Groq API status.
     */
    suspend fun testConnection(): Boolean = withContext(Dispatchers.IO) {
        _telemetry.value = _telemetry.value.copy(isChecking = true)
        val apiKey = prefDao.get("groq_api_key")?.takeIf { it.isNotBlank() }

        if (apiKey.isNullOrBlank()) {
            _telemetry.value = _telemetry.value.copy(
                isGroqConnected = false,
                isChecking = false,
                lastHttpStatus = 401,
                statusMessage = "NO API KEY CONFIGURED"
            )
            return@withContext false
        }

        val startTime = System.currentTimeMillis()
        try {
            val models = groqApi.listModels(apiKey)
            val latency = (System.currentTimeMillis() - startTime).coerceAtLeast(10)
            val success = models.isNotEmpty()

            _telemetry.value = _telemetry.value.copy(
                isGroqConnected = success,
                isChecking = false,
                lastHttpStatus = 200,
                averageLatencyMs = latency,
                lastSuccessTimeAgo = "Just now",
                statusMessage = if (success) "CONNECTED • 200 OK" else "CONNECTED • 0 MODELS"
            )
            success
        } catch (e: Exception) {
            _telemetry.value = _telemetry.value.copy(
                isGroqConnected = false,
                isChecking = false,
                lastHttpStatus = 503,
                statusMessage = "DISCONNECTED • ${e.localizedMessage?.take(25) ?: "NET ERR"}"
            )
            false
        }
    }

    fun updateRateLimits(remainingRpm: Int, remainingTpm: Int, resetSeconds: Int) {
        _telemetry.value = _telemetry.value.copy(
            remainingRpm = remainingRpm,
            remainingTpm = remainingTpm,
            rateLimitResetSeconds = resetSeconds
        )
    }
}
