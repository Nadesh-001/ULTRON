package com.ultron.ai.vision.ui

import android.content.Intent
import android.net.Uri
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Gesture
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.TextFields
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.ultron.ai.ui.theme.BackgroundDark
import com.ultron.ai.ui.theme.CrimsonRed
import com.ultron.ai.ui.theme.OnBackground
import com.ultron.ai.ui.theme.OnPrimary
import com.ultron.ai.ui.theme.OnSurfaceMuted
import com.ultron.ai.ui.theme.OutlineDim
import com.ultron.ai.ui.theme.OutlineVariant
import com.ultron.ai.ui.theme.SurfaceContainerHigh
import com.ultron.ai.ui.theme.SurfaceContainerLow
import com.ultron.ai.ui.theme.SurfaceDark
import com.ultron.ai.ui.theme.UltronRed
import org.koin.androidx.compose.koinViewModel

/**
 * Visual Question Answering (VQA) screen for ULTRON Vision.
 * Maintains locked image context throughout interactive multi-turn conversation.
 */
@Composable
fun VisionChatScreen(
    onNavigateBack: () -> Unit,
    viewModel: VisionViewModel = koinViewModel()
) {
    val context = LocalContext.current
    val state by viewModel.state.collectAsStateWithLifecycle()
    val listState = rememberLazyListState()
    var inputText by remember { mutableStateOf("") }
    var copyFeedback by remember { mutableStateOf(false) }
    var circleSearchMode by remember { mutableStateOf(false) }
    var showSelectTextDialog by remember { mutableStateOf(false) }
    var imageBoxSize by remember { mutableStateOf(IntSize.Zero) }
    val circlePoints = remember { mutableStateListOf<Offset>() }

    LaunchedEffect(state.conversation.size, state.conversation.lastOrNull()?.text?.length) {
        if (state.conversation.isNotEmpty()) {
            listState.animateScrollToItem(state.conversation.size - 1)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(BackgroundDark)
            .statusBarsPadding()
            .navigationBarsPadding()
            .imePadding(),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        // --- 1. Top Contextual Header ---
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(SurfaceContainerLow)
                .border(width = 1.dp, color = OutlineVariant)
                .padding(horizontal = 16.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                IconButton(
                    onClick = onNavigateBack,
                    modifier = Modifier
                        .size(32.dp)
                        .clip(CircleShape)
                        .background(SurfaceDark)
                        .border(1.dp, OutlineDim, CircleShape)
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Back",
                        tint = OnBackground,
                        modifier = Modifier.size(18.dp)
                    )
                }
                Text(
                    text = "VISUAL Q&A",
                    color = OnBackground,
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.sp,
                    letterSpacing = 1.2.sp
                )
            }

            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .background(SurfaceDark)
                    .border(1.dp, OutlineDim, RoundedCornerShape(8.dp))
                    .padding(horizontal = 8.dp, vertical = 4.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(6.dp)
                            .clip(CircleShape)
                            .background(UltronRed)
                    )
                    Text(
                        text = "CONTEXT LOCKED",
                        color = OnBackground,
                        fontSize = 10.sp,
                        letterSpacing = 0.6.sp
                    )
                }
            }
        }

        // --- 2. Main Content Area ---
        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            // Captured Image Context Card
            state.bitmap?.let { bmp ->
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(8.dp))
                        .background(SurfaceDark)
                        .border(1.dp, OutlineDim, RoundedCornerShape(8.dp))
                ) {
                    Column {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(if (circleSearchMode) 240.dp else 160.dp)
                                .background(SurfaceContainerLow)
                                .onSizeChanged { imageBoxSize = it }
                                .then(
                                    if (circleSearchMode) {
                                        Modifier.pointerInput(imageBoxSize) {
                                            detectDragGestures(
                                                onDragStart = { start ->
                                                    circlePoints.clear()
                                                    circlePoints.add(start)
                                                },
                                                onDrag = { change, _ ->
                                                    change.consume()
                                                    circlePoints.add(change.position)
                                                },
                                                onDragEnd = {
                                                    if (circlePoints.size >= 3 && imageBoxSize.width > 0 && imageBoxSize.height > 0) {
                                                        val minX = circlePoints.minOf { it.x } / imageBoxSize.width.toFloat()
                                                        val maxX = circlePoints.maxOf { it.x } / imageBoxSize.width.toFloat()
                                                        val minY = circlePoints.minOf { it.y } / imageBoxSize.height.toFloat()
                                                        val maxY = circlePoints.maxOf { it.y } / imageBoxSize.height.toFloat()
                                                        circleSearchMode = false
                                                        circlePoints.clear()
                                                        viewModel.circleSearch(minX, minY, maxX, maxY)
                                                    } else {
                                                        circlePoints.clear()
                                                    }
                                                },
                                                onDragCancel = { circlePoints.clear() }
                                            )
                                        }
                                    } else Modifier
                                )
                        ) {
                            Image(
                                bitmap = bmp.asImageBitmap(),
                                contentDescription = "Captured Visual Context",
                                modifier = Modifier.fillMaxSize(),
                                contentScale = ContentScale.Crop
                            )

                            if (circleSearchMode) {
                                Canvas(modifier = Modifier.fillMaxSize()) {
                                    if (circlePoints.size >= 2) {
                                        val path = Path().apply {
                                            moveTo(circlePoints.first().x, circlePoints.first().y)
                                            for (i in 1 until circlePoints.size) {
                                                lineTo(circlePoints[i].x, circlePoints[i].y)
                                            }
                                        }
                                        drawPath(
                                            path = path,
                                            color = UltronRed,
                                            style = Stroke(
                                                width = 4.dp.toPx(),
                                                cap = StrokeCap.Round,
                                                join = StrokeJoin.Round
                                            )
                                        )
                                    }
                                }

                                Box(
                                    modifier = Modifier
                                        .align(Alignment.TopCenter)
                                        .padding(top = 8.dp)
                                        .clip(RoundedCornerShape(999.dp))
                                        .background(SurfaceDark.copy(alpha = 0.9f))
                                        .border(1.dp, UltronRed, RoundedCornerShape(999.dp))
                                        .padding(horizontal = 12.dp, vertical = 4.dp)
                                ) {
                                    Text(
                                        text = "DRAW A CIRCLE AROUND ANY OBJECT TO SEARCH",
                                        color = UltronRed,
                                        fontSize = 9.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            } else {
                                // Reticle component highlight box
                                Box(
                                    modifier = Modifier
                                        .padding(start = 24.dp, top = 20.dp)
                                        .size(width = 110.dp, height = 75.dp)
                                        .border(2.dp, UltronRed, RoundedCornerShape(2.dp))
                                )

                                Box(
                                    modifier = Modifier
                                        .padding(start = 24.dp, top = 6.dp)
                                        .clip(RoundedCornerShape(2.dp))
                                        .background(SurfaceDark)
                                        .border(1.dp, UltronRed, RoundedCornerShape(2.dp))
                                        .padding(horizontal = 4.dp, vertical = 2.dp)
                                ) {
                                    Text(
                                        text = state.componentCallout,
                                        color = UltronRed,
                                        fontSize = 9.sp,
                                        fontWeight = FontWeight.Bold,
                                        letterSpacing = 0.6.sp
                                    )
                                }
                            }
                        }

                        // Circle to Search + Select Text from Image & Search Action Bar
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(SurfaceDark)
                                .padding(horizontal = 12.dp, vertical = 6.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(if (circleSearchMode) UltronRed else SurfaceContainerHigh)
                                    .border(1.dp, if (circleSearchMode) UltronRed else OutlineDim, RoundedCornerShape(8.dp))
                                    .clickable {
                                        circleSearchMode = !circleSearchMode
                                        circlePoints.clear()
                                    }
                                    .padding(horizontal = 10.dp, vertical = 7.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Gesture,
                                    contentDescription = "Circle to Search",
                                    tint = if (circleSearchMode) OnPrimary else UltronRed,
                                    modifier = Modifier.size(14.dp)
                                )
                                Spacer(Modifier.width(5.dp))
                                Text(
                                    text = if (circleSearchMode) "CANCEL CIRCLE" else "CIRCLE TO SEARCH",
                                    color = if (circleSearchMode) OnPrimary else OnBackground,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }

                            Row(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(SurfaceContainerHigh)
                                    .border(1.dp, OutlineDim, RoundedCornerShape(8.dp))
                                    .clickable { showSelectTextDialog = true }
                                    .padding(horizontal = 10.dp, vertical = 7.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.TextFields,
                                    contentDescription = "Select Text & Search",
                                    tint = UltronRed,
                                    modifier = Modifier.size(14.dp)
                                )
                                Spacer(Modifier.width(5.dp))
                                Text(
                                    text = "SELECT TEXT",
                                    color = OnBackground,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }

                        // Extracted Summary Strip
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(SurfaceDark)
                                .padding(horizontal = 12.dp, vertical = 8.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "${state.mode.tag} // CONTEXT",
                                    color = OnBackground,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    letterSpacing = 0.6.sp
                                )
                                Text(
                                    text = state.ocrResult?.fullText?.take(60)?.replace("\n", " ") ?: state.detectedSummary,
                                    color = OnSurfaceMuted,
                                    fontSize = 10.sp,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }

                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(SurfaceContainerHigh)
                                    .border(1.dp, OutlineDim, RoundedCornerShape(8.dp))
                                    .clickable {
                                        if (viewModel.copyOcrToClipboard()) {
                                            copyFeedback = true
                                        }
                                    }
                                    .padding(horizontal = 8.dp, vertical = 4.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Icon(
                                        imageVector = if (copyFeedback) Icons.Filled.Check else Icons.Filled.ContentCopy,
                                        contentDescription = "Copy OCR",
                                        tint = if (copyFeedback) UltronRed else OnBackground,
                                        modifier = Modifier.size(12.dp)
                                    )
                                    Text(
                                        text = if (copyFeedback) "COPIED" else "COPY OCR",
                                        color = if (copyFeedback) UltronRed else OnBackground,
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Visual Q&A Conversation Thread
            LazyColumn(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                state = listState,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(state.conversation, key = { it.id }) { msg ->
                    if (msg.role == "OPERATOR") {
                        // User message
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalAlignment = Alignment.End
                        ) {
                            Text(
                                text = "OPERATOR // ${msg.timestamp}",
                                color = OnSurfaceMuted,
                                fontSize = 10.sp,
                                letterSpacing = 0.6.sp
                            )
                            Spacer(Modifier.height(4.dp))
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth(0.85f)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(SurfaceContainerHigh)
                                    .border(1.dp, OutlineDim, RoundedCornerShape(12.dp))
                                    .padding(12.dp)
                            ) {
                                Text(
                                    text = msg.text,
                                    color = OnBackground,
                                    fontSize = 13.sp,
                                    lineHeight = 18.sp
                                )
                            }
                        }
                    } else {
                        // Ultron Vision Core message
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalAlignment = Alignment.Start
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(18.dp)
                                        .clip(CircleShape)
                                        .background(CrimsonRed)
                                        .border(1.dp, UltronRed, CircleShape),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(6.dp)
                                            .clip(CircleShape)
                                            .background(UltronRed)
                                    )
                                }
                                Text(
                                    text = "ULTRON // VISION CORE",
                                    color = UltronRed,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 10.sp,
                                    letterSpacing = 0.6.sp
                                )
                            }
                            Spacer(Modifier.height(4.dp))
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(SurfaceDark)
                                    .border(1.dp, UltronRed.copy(alpha = 0.6f), RoundedCornerShape(12.dp))
                                    .padding(12.dp)
                            ) {
                                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Text(
                                        text = msg.text,
                                        color = OnBackground,
                                        fontSize = 13.sp,
                                        lineHeight = 19.sp
                                    )
                                    if (msg.isStreaming) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                                        ) {
                                            CircularProgressIndicator(
                                                modifier = Modifier.size(12.dp),
                                                color = UltronRed,
                                                strokeWidth = 1.5.dp
                                            )
                                            Text(
                                                text = "Synthesizing visual details...",
                                                color = UltronRed,
                                                fontSize = 10.sp
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // --- 3. Follow-up Quick Prompts Strip ---
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 6.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            val quickChips = listOf(
                "Explain all components",
                "What does this port do?",
                "Is anything damaged?",
                "How do I connect this?",
                "Step-by-step solution"
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                quickChips.forEach { chip ->
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(SurfaceDark)
                            .border(1.dp, OutlineDim, RoundedCornerShape(8.dp))
                            .clickable {
                                inputText = chip
                                viewModel.askFollowUp(chip)
                                inputText = ""
                            }
                            .padding(horizontal = 8.dp, vertical = 5.dp)
                    ) {
                        Text(
                            text = chip,
                            color = OnSurfaceMuted,
                            fontSize = 10.sp,
                            letterSpacing = 0.6.sp
                        )
                    }
                }
            }

            // Input Row
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(8.dp))
                    .background(SurfaceDark)
                    .border(1.dp, OutlineDim, RoundedCornerShape(8.dp))
                    .padding(horizontal = 8.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedTextField(
                    value = inputText,
                    onValueChange = { inputText = it },
                    placeholder = {
                        Text(
                            text = "Ask a follow-up about this image...",
                            color = OnSurfaceMuted,
                            fontSize = 13.sp
                        )
                    },
                    modifier = Modifier.weight(1f),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = Color.Transparent,
                        unfocusedBorderColor = Color.Transparent,
                        cursorColor = UltronRed,
                        focusedTextColor = OnBackground,
                        unfocusedTextColor = OnBackground
                    ),
                    maxLines = 3
                )

                IconButton(
                    onClick = {
                        val q = inputText.trim()
                        if (q.isNotEmpty()) {
                            viewModel.askFollowUp(q)
                            inputText = ""
                        }
                    },
                    modifier = Modifier
                        .size(36.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(UltronRed)
                ) {
                    Icon(
                        imageVector = Icons.Filled.ArrowUpward,
                        contentDescription = "Send",
                        tint = OnPrimary,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }
    }

    if (showSelectTextDialog) {
        SelectImageTextDialog(
            ocrText = state.ocrResult?.fullText.orEmpty(),
            blocks = state.ocrResult?.blocks.orEmpty(),
            onSearchAi = { selected ->
                showSelectTextDialog = false
                viewModel.searchSelectedText(selected)
            },
            onWebSearch = { selected ->
                showSelectTextDialog = false
                val intent = Intent(
                    Intent.ACTION_VIEW,
                    Uri.parse("https://www.google.com/search?q=${Uri.encode(selected)}")
                ).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                runCatching { context.startActivity(intent) }
            },
            onDismiss = { showSelectTextDialog = false }
        )
    }
}

@Composable
private fun SelectImageTextDialog(
    ocrText: String,
    blocks: List<String>,
    onSearchAi: (String) -> Unit,
    onWebSearch: (String) -> Unit,
    onDismiss: () -> Unit
) {
    var selectedText by remember(ocrText) { mutableStateOf(ocrText) }

    Dialog(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .background(SurfaceDark)
                .border(1.dp, OutlineDim, RoundedCornerShape(16.dp))
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "SELECT TEXT & SEARCH",
                    color = OnBackground,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.2.sp
                )
                IconButton(onClick = onDismiss, modifier = Modifier.size(28.dp)) {
                    Icon(Icons.Filled.Close, contentDescription = "Close", tint = OnSurfaceMuted, modifier = Modifier.size(16.dp))
                }
            }

            if (blocks.isNotEmpty()) {
                Text(
                    text = "TAP A BLOCK TO SELECT IT:",
                    color = OnSurfaceMuted,
                    fontSize = 9.sp,
                    fontWeight = FontWeight.Bold
                )
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 130.dp)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    blocks.forEach { block ->
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(8.dp))
                                .background(SurfaceContainerHigh)
                                .border(1.dp, OutlineVariant, RoundedCornerShape(8.dp))
                                .clickable { selectedText = block }
                                .padding(horizontal = 10.dp, vertical = 8.dp)
                        ) {
                            SelectionContainer {
                                Text(text = block, color = OnBackground, fontSize = 12.sp)
                            }
                        }
                    }
                }
            }

            OutlinedTextField(
                value = selectedText,
                onValueChange = { selectedText = it },
                label = { Text("Selected text to search", fontSize = 11.sp) },
                maxLines = 4,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = SurfaceContainerLow,
                    unfocusedContainerColor = SurfaceContainerLow,
                    focusedBorderColor = UltronRed,
                    unfocusedBorderColor = OutlineDim,
                    focusedTextColor = OnBackground,
                    unfocusedTextColor = OnBackground
                ),
                modifier = Modifier.fillMaxWidth()
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(8.dp))
                        .background(UltronRed)
                        .clickable(enabled = selectedText.isNotBlank()) { onSearchAi(selectedText) }
                        .padding(vertical = 10.dp),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Filled.Search, contentDescription = null, tint = OnPrimary, modifier = Modifier.size(15.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("ASK ULTRON", color = OnPrimary, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                }

                Row(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(8.dp))
                        .background(SurfaceContainerHigh)
                        .border(1.dp, OutlineDim, RoundedCornerShape(8.dp))
                        .clickable(enabled = selectedText.isNotBlank()) { onWebSearch(selectedText) }
                        .padding(vertical = 10.dp),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("WEB SEARCH", color = OnBackground, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}
