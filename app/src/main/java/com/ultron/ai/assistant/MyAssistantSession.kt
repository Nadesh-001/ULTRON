package com.ultron.ai.assistant

import android.content.Context
import android.os.Bundle
import android.service.voice.VoiceInteractionSession
import android.util.Log
import android.view.View
import android.widget.Toast
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.platform.ViewCompositionStrategy
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.LifecycleRegistry
import androidx.lifecycle.setViewTreeLifecycleOwner
import androidx.savedstate.SavedStateRegistry
import androidx.savedstate.SavedStateRegistryController
import androidx.savedstate.SavedStateRegistryOwner
import androidx.savedstate.setViewTreeSavedStateRegistryOwner
import com.ultron.ai.ui.theme.ULTRONTheme

/**
 * VoiceInteractionSession that hosts a Jetpack Compose bottom-sheet overlay directly inside
 * Android's dedicated TYPE_VOICE_INTERACTION session window — rendering on top of any app
 * without requiring SYSTEM_ALERT_WINDOW or background activity launches.
 */
class MyAssistantSession(private val hostContext: Context) :
    VoiceInteractionSession(hostContext),
    LifecycleOwner,
    SavedStateRegistryOwner {

    private val lifecycleRegistry = LifecycleRegistry(this)
    private val savedStateController = SavedStateRegistryController.create(this)
    private var composeView: ComposeView? = null

    override val lifecycle: Lifecycle get() = lifecycleRegistry
    override val savedStateRegistry: SavedStateRegistry get() = savedStateController.savedStateRegistry

    override fun onCreate() {
        super.onCreate()
        savedStateController.performRestore(null)
        lifecycleRegistry.handleLifecycleEvent(Lifecycle.Event.ON_CREATE)
    }

    override fun onCreateContentView(): View {
        val view = ComposeView(hostContext).apply {
            setViewCompositionStrategy(ViewCompositionStrategy.DisposeOnDetachedFromWindow)
            setViewTreeLifecycleOwner(this@MyAssistantSession)
            setViewTreeSavedStateRegistryOwner(this@MyAssistantSession)
            setContent {
                ULTRONTheme {
                    AssistantOverlaySheet(
                        onDismiss = { finish() },
                        onSubmit = { query ->
                            Log.i(TAG, "Assist query submitted: ${query.take(60)}")
                            Toast.makeText(hostContext, "ULTRON: $query", Toast.LENGTH_SHORT).show()
                            finish()
                        },
                        onMicClick = {
                            Toast.makeText(hostContext, "Listening...", Toast.LENGTH_SHORT).show()
                        }
                    )
                }
            }
        }
        composeView = view
        return view
    }

    override fun onShow(args: Bundle?, showFlags: Int) {
        super.onShow(args, showFlags)
        lifecycleRegistry.handleLifecycleEvent(Lifecycle.Event.ON_START)
        lifecycleRegistry.handleLifecycleEvent(Lifecycle.Event.ON_RESUME)
        Log.i(TAG, "VoiceInteractionSession shown (flags=$showFlags)")
    }

    override fun onHide() {
        lifecycleRegistry.handleLifecycleEvent(Lifecycle.Event.ON_PAUSE)
        lifecycleRegistry.handleLifecycleEvent(Lifecycle.Event.ON_STOP)
        super.onHide()
    }

    override fun onDestroy() {
        lifecycleRegistry.handleLifecycleEvent(Lifecycle.Event.ON_DESTROY)
        composeView = null
        super.onDestroy()
    }

    private companion object {
        const val TAG = "MyAssistantSession"
    }
}
