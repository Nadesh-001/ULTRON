package com.ultron.ai.ui.chat

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.ultron.ai.ui.chat.components.AddContextPopup
import com.ultron.ai.ui.chat.components.ContextOption
import com.ultron.ai.ui.chat.components.ChatInputBar
import com.ultron.ai.ui.chat.components.MessageBubble
import com.ultron.ai.ui.chat.components.SessionDrawer
import com.ultron.ai.ui.components.LanguagePickerDialog
import com.ultron.ai.ui.components.UltronBottomNavDock
import com.ultron.ai.ui.components.UltronNavTab
import com.ultron.ai.ui.theme.OnBackground
import com.ultron.ai.ui.theme.OnSurfaceMuted
import com.ultron.ai.ui.theme.OutlineDim
import com.ultron.ai.ui.theme.OutlineVariant
import com.ultron.ai.ui.theme.SuccessGreen
import com.ultron.ai.ui.theme.SurfaceContainer
import com.ultron.ai.ui.theme.SurfaceContainerHigh
import com.ultron.ai.ui.theme.SurfaceLow
import com.ultron.ai.ui.theme.UltronRed
import com.ultron.ai.ui.theme.UserBubble
import kotlinx.coroutines.launch
import org.koin.androidx.compose.koinViewModel

/**
 * ULTRON Chat — redesigned immersive dark interface.
 * No duplicate headers. Session drawer on the left. Shared bottom nav.
 */
@Composable
fun ChatScreen(
    onNavigateToHome: () -> Unit = {},
    onNavigateToVoice: () -> Unit = {},
    onNavigateToSettings: () -> Unit = {},
    onNavigateToModes: () -> Unit = {},
    onNavigateToNotebook: () -> Unit = {},
    viewModel: ChatViewModel = koinViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val inputText by viewModel.inputText.collectAsStateWithLifecycle()
    val sessions by viewModel.sessions.collectAsStateWithLifecycle()
    val currentSessionId by viewModel.currentSessionId.collectAsStateWithLifecycle()
    val clipboardSnippet by viewModel.clipboardSnippet.collectAsStateWithLifecycle()
    val liveTranslateTarget by viewModel.liveTranslateTarget.collectAsStateWithLifecycle()
    val listState = rememberLazyListState()
    val drawerState = rememberDrawerState(DrawerValue.Closed)
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }
    var showAddContextSheet by remember { mutableStateOf(false) }
    var showLanguagePicker by remember { mutableStateOf(false) }

    val filePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        uri?.let {
            val name = it.lastPathSegment?.substringAfterLast('/') ?: "document"
            viewModel.onInputChange("Analyze file: $name")
            viewModel.onSend()
        }
    }

    LaunchedEffect(uiState.messages.size, uiState.messages.lastOrNull()?.content?.length) {
        if (uiState.messages.isNotEmpty()) listState.animateScrollToItem(uiState.messages.size - 1)
    }

    LaunchedEffect(uiState.error) {
        uiState.error?.let { snackbarHostState.showSnackbar(it); viewModel.onDismissError() }
    }

    ModalNavigationDrawer(
        drawerState = drawerState,
        drawerContent = {
            ModalDrawerSheet(
                drawerContainerColor = SurfaceContainerHigh,
                drawerContentColor = OnBackground
            ) {
                SessionDrawer(
                    sessions = sessions,
                    currentSessionId = currentSessionId,
                    onNewChat = { viewModel.onNewChat(); scope.launch { drawerState.close() } },
                    onOpenSession = { id -> viewModel.onOpenSession(id); scope.launch { drawerState.close() } },
                    onDeleteSession = { id -> viewModel.onDeleteSession(id) }
                )
            }
        }
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(SurfaceLow)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .statusBarsPadding()
                    .navigationBarsPadding()
                    .imePadding(),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                // ── Top bar ───────────────────────────────────────────────
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(SurfaceContainer)
                        .padding(horizontal = 16.dp, vertical = 13.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        IconButton(
                            onClick = { scope.launch { drawerState.open() } },
                            modifier = Modifier.size(32.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Menu,
                                contentDescription = "Session history",
                                tint = OnSurfaceMuted,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        Box(
                            modifier = Modifier
                                .size(7.dp)
                                .clip(CircleShape)
                                .background(UltronRed)
                        )
                        Text(
                            text = "NEURAL CHANNEL",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = OnBackground,
                            letterSpacing = 2.sp
                        )
                    }

                    // Status pill
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(999.dp))
                            .background(SurfaceContainerHigh)
                            .border(1.dp, OutlineDim, RoundedCornerShape(999.dp))
                            .padding(horizontal = 10.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(5.dp)
                                .clip(CircleShape)
                                .background(if (uiState.isLoading) UltronRed else SuccessGreen)
                        )
                        Text(
                            text = if (uiState.isLoading) "STREAMING" else "ONLINE",
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Bold,
                            color = OnBackground,
                            letterSpacing = 0.8.sp
                        )
                    }
                }

                // ── Chat messages ─────────────────────────────────────────
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                ) {
                    if (uiState.messages.isEmpty()) {
                        ChatEmptyState(
                            modifier = Modifier.align(Alignment.Center)
                        )
                    } else {
                        LazyColumn(
                            state = listState,
                            modifier = Modifier.fillMaxSize(),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            item { Spacer(Modifier.height(8.dp)) }
                            items(uiState.messages, key = { it.id }) { message ->
                                MessageBubble(message = message)
                            }
                            item { Spacer(Modifier.height(8.dp)) }
                        }
                    }
                }

                // ── Quick directive chips ──────────────────────────────────
                val chipScroll = rememberScrollState()
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(chipScroll)
                        .padding(horizontal = 16.dp, vertical = 6.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    DirectiveChip(
                        if (liveTranslateTarget == null) "TRANSLATE: ALL" else "TRANSLATE → ${liveTranslateTarget!!.uppercase()}"
                    ) {
                        showLanguagePicker = true
                    }
                    DirectiveChip("SYSTEM SCAN") {
                        viewModel.onInputChange("Run a full system and diagnostic scan")
                        viewModel.onSend()
                    }
                    DirectiveChip("VOICE CHECK") {
                        viewModel.onInputChange("Check voice engine, acoustic calibration, and latency")
                        viewModel.onSend()
                    }
                    DirectiveChip("NETWORK") {
                        viewModel.onInputChange("Inspect active network latency and API routing")
                        viewModel.onSend()
                    }
                    DirectiveChip("CLEAR") { viewModel.onNewChat() }
                }

                // ── Clipboard banner ───────────────────────────────────────
                AnimatedVisibility(
                    visible = clipboardSnippet != null,
                    enter = fadeIn(),
                    exit = fadeOut()
                ) {
                    clipboardSnippet?.let { snippet ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 4.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(SurfaceContainer)
                                .border(1.dp, OutlineDim, RoundedCornerShape(12.dp))
                                .padding(horizontal = 14.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(
                                modifier = Modifier
                                    .weight(1f)
                                    .clickable { viewModel.onUseClipboardSnippet() }
                            ) {
                                Text(
                                    text = if (snippet.isUrl) "CLIPBOARD URL" else "CLIPBOARD",
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = UltronRed,
                                    letterSpacing = 1.sp
                                )
                                Text(
                                    text = snippet.text.take(60).replace('\n', ' '),
                                    fontSize = 12.sp,
                                    color = OnBackground,
                                    maxLines = 1
                                )
                            }
                            Spacer(Modifier.width(8.dp))
                            DirectiveChip("ASK") { viewModel.onUseClipboardSnippet() }
                            Spacer(Modifier.width(6.dp))
                            DirectiveChip("✕") { viewModel.onDismissClipboardSnippet() }
                        }
                    }
                }

                // ── Input bar ─────────────────────────────────────────────
                ChatInputBar(
                    text = inputText,
                    onTextChange = viewModel::onInputChange,
                    onSend = viewModel::onSend,
                    onMicClick = viewModel::onMicClick,
                    isLoading = uiState.isLoading,
                    isListening = uiState.isVoiceListening,
                    onToggleAddContext = { showAddContextSheet = true },
                    onAttachFileClick = { filePickerLauncher.launch("*/*") }
                )

                // ── Bottom nav ────────────────────────────────────────────
                UltronBottomNavDock(
                    currentTab = UltronNavTab.CHAT,
                    onNavigateToHome = onNavigateToHome,
                    onNavigateToVoice = onNavigateToVoice,
                    onNavigateToChat = {},
                    onNavigateToSettings = onNavigateToSettings
                )
            }

            // Context sheet overlay
            AddContextPopup(
                isOpen = showAddContextSheet,
                onDismiss = { showAddContextSheet = false },
                onOptionSelected = { option ->
                    showAddContextSheet = false
                    when (option) {
                        ContextOption.FILES, ContextOption.FOLDER -> viewModel.onAnalyzeFileRequested?.invoke(null)
                        ContextOption.ACTIONS -> { viewModel.onInputChange("Run system diagnostic"); viewModel.onSend() }
                        ContextOption.BROWSER -> viewModel.onInputChange("Extract web content: ")
                        ContextOption.DRIVE -> viewModel.onInputChange("Search Google Drive: ")
                        ContextOption.MENTIONS -> viewModel.onInputChange("$inputText @")
                    }
                }
            )

            if (showLanguagePicker) {
                LanguagePickerDialog(
                    currentLanguage = liveTranslateTarget,
                    allowDisable = true,
                    onSelect = { viewModel.setLiveTranslateTarget(it) },
                    onDismiss = { showLanguagePicker = false }
                )
            }

            SnackbarHost(
                hostState = snackbarHostState,
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = 72.dp)
            )
        }
    }
}

@Composable
private fun ChatEmptyState(modifier: Modifier = Modifier) {
    Column(
        modifier = modifier.padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Box(
            modifier = Modifier
                .size(72.dp)
                .clip(CircleShape)
                .background(UserBubble)
                .border(1.5.dp, UltronRed.copy(alpha = 0.5f), CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Box(
                modifier = Modifier
                    .size(26.dp)
                    .clip(CircleShape)
                    .background(UltronRed)
            )
        }
        Text(
            text = "NEURAL LINK STANDBY",
            fontSize = 14.sp,
            fontWeight = FontWeight.Black,
            color = OnBackground,
            letterSpacing = 2.sp
        )
        Text(
            text = "Encrypted channel active.\nIssue a directive or select a quick action below.",
            fontSize = 12.sp,
            color = OnSurfaceMuted,
            lineHeight = 18.sp,
            textAlign = androidx.compose.ui.text.style.TextAlign.Center
        )
    }
}

@Composable
private fun DirectiveChip(label: String, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(8.dp))
            .background(SurfaceContainer)
            .border(1.dp, OutlineVariant, RoundedCornerShape(8.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 6.dp)
    ) {
        Text(
            text = label,
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold,
            color = OnSurfaceMuted,
            letterSpacing = 0.8.sp
        )
    }
}
