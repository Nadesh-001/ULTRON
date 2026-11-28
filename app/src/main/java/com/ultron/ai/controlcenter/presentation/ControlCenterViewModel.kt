package com.ultron.ai.controlcenter.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ultron.ai.controlcenter.core.AIModelRouter
import com.ultron.ai.controlcenter.core.ModelInfo
import com.ultron.ai.controlcenter.data.AIControlCenterPreferences
import com.ultron.ai.controlcenter.data.AIUsageEntity
import com.ultron.ai.controlcenter.health.ModelHealthMonitor
import com.ultron.ai.controlcenter.usage.UsageTracker
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

enum class ControlCenterTab {
    OVERVIEW,
    USAGE,
    MODELS,
    HEALTH
}

enum class UsageTimeframe(val label: String) {
    TODAY("Today"),
    SEVEN_DAYS("7 Days"),
    THIRTY_DAYS("30 Days"),
    CUSTOM("Custom")
}

class ControlCenterViewModel(
    val preferences: AIControlCenterPreferences,
    val router: AIModelRouter,
    val usageTracker: UsageTracker,
    val healthMonitor: ModelHealthMonitor
) : ViewModel() {

    private val _currentTab = MutableStateFlow(ControlCenterTab.OVERVIEW)
    val currentTab: StateFlow<ControlCenterTab> = _currentTab.asStateFlow()

    private val _selectedTimeframe = MutableStateFlow(UsageTimeframe.TODAY)
    val selectedTimeframe: StateFlow<UsageTimeframe> = _selectedTimeframe.asStateFlow()

    private val _pendingPrimaryModel = MutableStateFlow<String?>(null)
    val pendingPrimaryModel: StateFlow<String?> = _pendingPrimaryModel.asStateFlow()

    val telemetry: StateFlow<ModelHealthMonitor.TelemetryState> = healthMonitor.telemetry

    val config: StateFlow<AIControlCenterPreferences.ControlCenterConfig> = preferences.config

    data class ModelShare(
        val modelId: String,
        val tokens: Int,
        val ratio: Float
    )

    data class UsageUiState(
        val totalRequests: Int = 0,
        val inputTokens: Int = 0,
        val outputTokens: Int = 0,
        val totalTokens: Int = 0,
        val failoverEvents: Int = 0,
        val rateLimitErrors: Int = 0,
        val serverErrors: Int = 0,
        val successRatePercentage: Float = 100f,
        val avgLatencyMs: Long = 0L,
        val chartBuckets: List<Float> = List(7) { 0f },
        val modelShares: List<ModelShare> = emptyList(),
        val recentRecords: List<AIUsageEntity> = emptyList()
    )

    @OptIn(ExperimentalCoroutinesApi::class)
    val usageState: StateFlow<UsageUiState> = _selectedTimeframe
        .flatMapLatest { tf ->
            val now = System.currentTimeMillis()
            val windowMs = when (tf) {
                UsageTimeframe.TODAY -> 86_400_000L
                UsageTimeframe.SEVEN_DAYS -> 7 * 86_400_000L
                UsageTimeframe.THIRTY_DAYS -> 30 * 86_400_000L
                UsageTimeframe.CUSTOM -> 14 * 86_400_000L
            }
            val since = now - windowMs
            usageTracker.observeSummary(since).map { summary ->
                val buckets = FloatArray(7)
                val bucketSpan = (windowMs / 7L).coerceAtLeast(1L)
                summary.records.forEach { rec ->
                    val idx = (((rec.timestamp - since) / bucketSpan).toInt()).coerceIn(0, 6)
                    buckets[idx] += rec.totalTokens.toFloat()
                }
                val totalTok = summary.totalTokens.coerceAtLeast(1)
                val shares = summary.records
                    .groupBy { it.modelId }
                    .map { (model, list) ->
                        val tok = list.sumOf { it.totalTokens }
                        ModelShare(model, tok, tok.toFloat() / totalTok.toFloat())
                    }
                    .sortedByDescending { it.tokens }
                    .take(5)
                val avgLat = if (summary.records.isNotEmpty()) {
                    summary.records.sumOf { it.latencyMs } / summary.records.size
                } else 0L

                UsageUiState(
                    totalRequests = summary.totalRequests,
                    inputTokens = summary.totalInputTokens,
                    outputTokens = summary.totalOutputTokens,
                    totalTokens = summary.totalTokens,
                    failoverEvents = summary.failoverEvents,
                    rateLimitErrors = summary.rateLimitErrors,
                    serverErrors = summary.serverErrors,
                    successRatePercentage = summary.successRatePercentage,
                    avgLatencyMs = avgLat,
                    chartBuckets = buckets.toList(),
                    modelShares = shares,
                    recentRecords = summary.records.sortedByDescending { it.timestamp }.take(15)
                )
            }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), UsageUiState())

    fun selectTab(tab: ControlCenterTab) {
        _currentTab.value = tab
    }

    fun selectTimeframe(timeframe: UsageTimeframe) {
        _selectedTimeframe.value = timeframe
    }

    fun refreshUsage() {
        // Reactive Room Flow updates usageState automatically in real time.
    }

    fun promptSwitchPrimaryModel(modelId: String) {
        _pendingPrimaryModel.value = modelId
    }

    fun confirmSwitchPrimaryModel() {
        val model = _pendingPrimaryModel.value ?: return
        preferences.setPrimaryModel(model)
        _pendingPrimaryModel.value = null
    }

    fun cancelSwitchPrimaryModel() {
        _pendingPrimaryModel.value = null
    }

    fun setBackupModel(modelId: String) {
        preferences.setBackupModel(modelId)
    }

    fun toggleAutoModelSwitching(enabled: Boolean) {
        preferences.setAutoModelSwitching(enabled)
    }

    fun toggleSmartRouting(enabled: Boolean) {
        preferences.setSmartRouting(enabled)
    }

    fun toggleRateLimitMonitoring(enabled: Boolean) {
        preferences.setRateLimitMonitoring(enabled)
    }

    fun testConnection() {
        viewModelScope.launch {
            healthMonitor.testConnection()
        }
    }

    fun getModels(): List<ModelInfo> = router.getAvailableModels()
}
