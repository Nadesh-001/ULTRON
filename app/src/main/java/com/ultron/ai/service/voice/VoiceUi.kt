package com.ultron.ai.service.voice

import android.os.SystemClock
import com.ultron.ai.core.voice.VoicePanelStore

/**
 * The one voice session every surface shows: the floating panel, the layer
 * inside ULTRON's own screen, and the lock-screen panel. The voice service
 * writes it ([com.ultron.ai.service.ULTRONOverlayManager]); the surfaces
 * only read it, and ask through [close] to end it.
 */
object VoiceUi {

    val store = VoicePanelStore(SystemClock::elapsedRealtime)

    /** Set by the voice service: stop speaking and listening, and close the session. */
    @Volatile var onClose: (() -> Unit)? = null

    /** Set by the voice service: interrupt active TTS playback and start listening immediately. */
    @Volatile var onBargeIn: (() -> Unit)? = null

    /** The owner closed the panel. What was already done stays done. */
    fun close() {
        onClose?.invoke() ?: store.end()
    }

    /** Interrupts active speech so the user can speak without waiting for TTS to finish. */
    fun bargeIn() {
        onBargeIn?.invoke()
    }
}
