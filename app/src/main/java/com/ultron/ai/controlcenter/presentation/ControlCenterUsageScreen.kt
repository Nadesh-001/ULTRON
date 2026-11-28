package com.ultron.ai.controlcenter.presentation

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Info
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.ultron.ai.ui.theme.ArcAmber
import com.ultron.ai.ui.theme.CrimsonRed
import com.ultron.ai.ui.theme.OnBackground
import com.ultron.ai.ui.theme.OnPrimary
import com.ultron.ai.ui.theme.OnSurfaceMuted
import com.ultron.ai.ui.theme.OutlineDim
import com.ultron.ai.ui.theme.OutlineVariant
import com.ultron.ai.ui.theme.SuccessGreen
import com.ultron.ai.ui.theme.SurfaceContainerHighest
import com.ultron.ai.ui.theme.SurfaceContainerLow
import com.ultron.ai.ui.theme.SurfaceDark
import com.ultron.ai.ui.theme.UltronRed

@Composable
fun ControlCenterUsageScreen(
    viewModel: ControlCenterViewModel,
    modifier: Modifier = Modifier
) {
    val selectedTimeframe by viewModel.selectedTimeframe.collectAsStateWithLifecycle()
    val usage by viewModel.usageState.collectAsStateWithLifecycle()
    val telemetry by viewModel.telemetry.collectAsStateWithLifecycle()

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // --- 1. Timeframe Filter Strip ---
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(8.dp))
                .background(SurfaceDark)
                .border(1.dp, OutlineDim, RoundedCornerShape(8.dp))
                .padding(4.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            UsageTimeframe.entries.forEach { tf ->
                val isSelected = selectedTimeframe == tf
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(8.dp))
                        .background(if (isSelected) UltronRed else androidx.compose.ui.graphics.Color.Transparent)
                        .clickable { viewModel.selectTimeframe(tf) }
                        .padding(vertical = 6.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = tf.label,
                        color = if (isSelected) OnPrimary else OnSurfaceMuted,
                        fontSize = 11.sp,
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                    )
                }
            }
        }

        // --- 2. Live API Telemetry & Rate-Limit Strip ---
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(8.dp))
                .background(SurfaceDark)
                .border(1.dp, OutlineDim, RoundedCornerShape(8.dp))
                .padding(12.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "LIVE API TELEMETRY",
                        color = OnBackground,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = telemetry.statusMessage,
                        color = if (telemetry.isGroqConnected) SuccessGreen else ArcAmber,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    ErrorStatCard(
                        label = "REQUESTS",
                        value = usage.totalRequests.toString(),
                        accentColor = OnBackground,
                        modifier = Modifier.weight(1f)
                    )
                    ErrorStatCard(
                        label = "AVG LATENCY",
                        value = if (usage.avgLatencyMs > 0) "${usage.avgLatencyMs}ms" else "${telemetry.averageLatencyMs}ms",
                        accentColor = ArcAmber,
                        modifier = Modifier.weight(1f)
                    )
                    ErrorStatCard(
                        label = "RPM LEFT",
                        value = if (telemetry.totalRpm > 0) "${telemetry.remainingRpm}/${telemetry.totalRpm}" else "--",
                        accentColor = SuccessGreen,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        // --- 3. Real-Time Token Usage Chart ---
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(8.dp))
                .background(SurfaceDark)
                .border(1.dp, OutlineDim, RoundedCornerShape(8.dp))
                .padding(14.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "REAL-TIME TOKEN USAGE",
                        color = OnBackground,
                        fontSize = 11.sp
                    )
                    Text(
                        text = "${String.format("%,d", usage.totalTokens)} TOKENS",
                        color = UltronRed,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                TokenBarChart(
                    values = usage.chartBuckets,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(130.dp)
                )
            }
        }

        // --- 4. Model-Wise Token Distribution ---
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(8.dp))
                .background(SurfaceDark)
                .border(1.dp, OutlineDim, RoundedCornerShape(8.dp))
                .padding(14.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "MODEL-WISE CONSUMPTION",
                    color = OnBackground,
                    fontSize = 11.sp
                )

                if (usage.modelShares.isEmpty()) {
                    Text(
                        text = "No API calls recorded in this timeframe yet.",
                        color = OnSurfaceMuted,
                        fontSize = 12.sp
                    )
                } else {
                    val palette = listOf(UltronRed, CrimsonRed, ArcAmber, SuccessGreen, OnSurfaceMuted)
                    usage.modelShares.forEachIndexed { index, share ->
                        val pct = (share.ratio * 100).toInt()
                        ModelConsumptionBar(
                            modelId = share.modelId,
                            percentageText = "$pct% (${String.format("%,d", share.tokens)})",
                            progress = share.ratio.coerceIn(0.02f, 1f),
                            barColor = palette[index % palette.size]
                        )
                    }
                }
            }
        }

        // --- 5. API Error Frequency & Failovers ---
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(8.dp))
                .background(SurfaceDark)
                .border(1.dp, OutlineDim, RoundedCornerShape(8.dp))
                .padding(14.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "API ERROR FREQUENCY",
                        color = OnBackground,
                        fontSize = 11.sp
                    )
                    Text(
                        text = "${usage.successRatePercentage}% SUCCESS",
                        color = SuccessGreen,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    ErrorStatCard(
                        label = "HTTP 429",
                        value = usage.rateLimitErrors.toString(),
                        accentColor = ArcAmber,
                        modifier = Modifier.weight(1f)
                    )
                    ErrorStatCard(
                        label = "5XX / NET",
                        value = usage.serverErrors.toString(),
                        accentColor = UltronRed,
                        modifier = Modifier.weight(1f)
                    )
                    ErrorStatCard(
                        label = "FAILOVERS",
                        value = usage.failoverEvents.toString(),
                        accentColor = OnSurfaceMuted,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        // --- 6. Live API Request Feed ---
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(8.dp))
                .background(SurfaceDark)
                .border(1.dp, OutlineDim, RoundedCornerShape(8.dp))
                .padding(14.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "RECENT API REQUESTS (${usage.recentRecords.size})",
                    color = OnBackground,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold
                )
                if (usage.recentRecords.isEmpty()) {
                    Text(
                        text = "Send a chat, voice, or vision prompt to see live telemetry.",
                        color = OnSurfaceMuted,
                        fontSize = 12.sp
                    )
                } else {
                    usage.recentRecords.take(8).forEach { rec ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = rec.modelId,
                                    color = OnBackground,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Medium
                                )
                                Text(
                                    text = "IN ${rec.inputTokens} • OUT ${rec.outputTokens} • ${rec.latencyMs}ms",
                                    color = OnSurfaceMuted,
                                    fontSize = 10.sp
                                )
                            }
                            Text(
                                text = if (rec.isSuccess) "${rec.httpStatus} OK" else "ERR ${rec.httpStatus}",
                                color = if (rec.isSuccess) SuccessGreen else UltronRed,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun TokenBarChart(
    values: List<Float>,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val maxVal = (values.maxOrNull() ?: 1f).coerceAtLeast(1f)
        val count = values.size
        val barWidth = 24.dp.toPx()
        val spacing = (size.width - (count * barWidth)) / (count + 1)

        values.forEachIndexed { i, v ->
            val h = (v / maxVal) * (size.height - 20.dp.toPx())
            val x = spacing + i * (barWidth + spacing)
            val y = size.height - h

            val isLast = i == count - 1
            val color = if (isLast) UltronRed else OutlineDim

            drawRoundRect(
                color = color,
                topLeft = Offset(x, y),
                size = Size(barWidth, h),
                cornerRadius = CornerRadius(4.dp.toPx(), 4.dp.toPx())
            )
        }
    }
}

@Composable
private fun ModelConsumptionBar(
    modelId: String,
    percentageText: String,
    progress: Float,
    barColor: androidx.compose.ui.graphics.Color
) {
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = modelId,
                color = OnBackground,
                fontSize = 12.sp
            )
            Text(
                text = percentageText,
                color = OnSurfaceMuted,
                fontSize = 11.sp
            )
        }
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(6.dp)
                .clip(CircleShape)
                .background(SurfaceContainerHighest)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(progress)
                    .height(6.dp)
                    .clip(CircleShape)
                    .background(barColor)
            )
        }
    }
}

@Composable
private fun ErrorStatCard(
    label: String,
    value: String,
    accentColor: androidx.compose.ui.graphics.Color,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(8.dp))
            .background(SurfaceContainerLow)
            .border(1.dp, OutlineVariant, RoundedCornerShape(8.dp))
            .padding(10.dp)
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(
                text = label,
                color = accentColor,
                fontSize = 10.sp
            )
            Text(
                text = value,
                color = OnBackground,
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp,
            )
        }
    }
}
