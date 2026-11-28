package com.ultron.ai.ui.chat

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material3.DrawerValue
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.ultron.ai.ui.chat.components.AddContextPopup
import com.ultron.ai.ui.chat.components.ChatInputBar
import com.ultron.ai.ui.chat.components.ContextOption
import com.ultron.ai.ui.chat.components.MessageBubble
import com.ultron.ai.ui.chat.components.SessionDrawer
import com.ultron.ai.ui.components.LanguagePickerDialog
import com.ultron.ai.ui.components.UltronBottomNavDock
import com.ultron.ai.ui.components.UltronNavTab
import com.ultron.ai.ui.theme.NeoBg
import com.ultron.ai.ui.theme.NeoClayCard
import com.ultron.ai.ui.theme.NeoClayIconButton
import com.ultron.ai.ui.theme.NeoClayPill
import com.ultron.ai.ui.theme.NeoClayTopBar
import com.ultron.ai.ui.theme.NeoSurface
import com.ultron.ai.ui.theme.NeoSurfaceElevated
import com.ultron.ai.ui.theme.NeoSurfacePressed
import com.ultron.ai.ui.theme.OnBackground
import com.ultron.ai.ui.theme.OnSurfaceMuted
import com.ultron.ai.ui.theme.SuccessGreen
import com.ultron.ai.ui.theme.UltronRed
import com.ultron.ai.ui.theme.UltronRedGlow
import com.ultron.ai.ui.theme.neoExtruded
import com.ultron.ai.ui.theme.neoRecessed
import kotlinx.coroutines.launch
import org.koin.androidx.compose.koinViewModel

/**
 * ULTRON Chat Screen — rebuilt in NeoClay (Claymorphism + Neomorphism).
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
                drawerContainerColor = NeoSurface,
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
                .background(NeoBg)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .statusBarsPadding()
                    .imePadding(),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                NeoClayTopBar(
                    title = "NEURAL CHAT",
                    subtitle = if (uiState.isLoading) "STREAMING RESPONSE..." else "ENCRYPTED CHANNEL // ONLINE",
                    navigation = {
                        NeoClayIconButton(
                            icon = Icons.Filled.Menu,
                            contentDescription = "Session history",
                            onClick = { scope.launch { drawerState.open() } },
                            shape = CircleShape
                        )
                    },
                    actions = {
                        NeoClayPill(
                            label = if (uiState.isLoading) "LIVE" else "ONLINE",
                            selected = uiState.isLoading,
                            accent = if (uiState.isLoading) UltronRed else SuccessGreen
                        )
                    }
                )

                // Conversation stream
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp)
                ) {
                    if (uiState.messages.isEmpty()) {
                        NeoChatEmptyState(modifier = Modifier.align(Alignment.Center))
                    } else {
                        LazyColumn(
                            state = listState,
                            modifier = Modifier.fillMaxSize(),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            item { Spacer(Modifier.height(6.dp)) }
                            items(uiState.messages, key = { it.id }) { message ->
                                MessageBubble(message = message)
                            }
                            item { Spacer(Modifier.height(6.dp)) }
                        }
                    }
                }

                // NeoClay quick directive & all-language translate pills
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState())
                        .padding(horizontal = 16.dp, vertical = 6.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    NeoClayPill(
                        label = if (liveTranslateTarget == null) "TRANSLATE: ALL" else "TRANSLATE → ${liveTranslateTarget!!.uppercase()}",
                        selected = liveTranslateTarget != null,
                        onClick = { showLanguagePicker = true }
                    )
                    NeoClayPill(label = "SYSTEM SCAN") {
                        viewModel.onInputChange("Run a full system and diagnostic scan")
                        viewModel.onSend()
                    }
                    NeoClayPill(label = "VOICE CHECK") {
                        viewModel.onInputChange("Check voice engine, acoustic calibration, and latency")
                        viewModel.onSend()
                    }
                    NeoClayPill(label = "CLEAR") { viewModel.onNewChat() }
                }

                // Clipboard NeoClay banner
                AnimatedVisibility(visible = clipboardSnippet != null, enter = fadeIn(), exit = fadeOut()) {
                    clipboardSnippet?.let { snippet ->
                        NeoClayCard(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 4.dp),
                            cornerRadius = 12.dp,
                            elevation = 5.dp,
                            containerColor = NeoSurfaceElevated,
                            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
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
                                        color = UltronRed
                                    )
                                    Text(
                                        text = snippet.text.take(56).replace('\n', ' '),
                                        fontSize = 12.sp,
                                        color = OnBackground,
                                        maxLines = 1
                                    )
                                }
                                Spacer(Modifier.width(8.dp))
                                NeoClayPill(label = "ASK", selected = true) { viewModel.onUseClipboardSnippet() }
                                Spacer(Modifier.width(6.dp))
                                NeoClayPill(label = "✕") { viewModel.onDismissClipboardSnippet() }
                            }
                        }
                    }
                }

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

                UltronBottomNavDock(
                    currentTab = UltronNavTab.CHAT,
                    onNavigateToHome = onNavigateToHome,
                    onNavigateToVoice = onNavigateToVoice,
                    onNavigateToChat = {},
                    onNavigateToSettings = onNavigateToSettings
                )
            }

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
                    .padding(bottom = 86.dp)
            )
        }
    }
}

@Composable
private fun NeoChatEmptyState(modifier: Modifier = Modifier) {
    Column(
        modifier = modifier.padding(28.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Box(
            modifier = Modifier
                .size(96.dp)
                .neoExtruded(
                    cornerRadius = 999.dp,
                    elevation = 8.dp,
                    containerColor = NeoSurface,
                    glowColor = UltronRedGlow
                ),
            contentAlignment = Alignment.Center
        ) {
            Box(
                modifier = Modifier
                    .size(58.dp)
                    .neoRecessed(cornerRadius = 999.dp, containerColor = NeoSurfacePressed),
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = Modifier
                        .size(22.dp)
                        .clip(CircleShape)
                        .background(UltronRed)
                )
            }
        }
        Text(
            text = "NEURAL LINK STANDBY",
            fontSize = 14.sp,
            fontWeight = FontWeight.Black,
            color = OnBackground,
            letterSpacing = 2.5.sp
        )
        Text(
            text = "Encrypted channel active.\nIssue a directive or select a quick action below.",
            fontSize = 12.sp,
            color = OnSurfaceMuted,
            lineHeight = 18.sp,
            textAlign = TextAlign.Center
        )
    }
}
