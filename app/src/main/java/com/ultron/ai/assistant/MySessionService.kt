package com.ultron.ai.assistant

import android.os.Bundle
import android.service.voice.VoiceInteractionSession
import android.service.voice.VoiceInteractionSessionService

/**
 * Factory service bound by the system to instantiate [MyAssistantSession]
 * whenever the user triggers the assist gesture.
 */
class MySessionService : VoiceInteractionSessionService() {
    override fun onNewSession(args: Bundle?): VoiceInteractionSession = MyAssistantSession(this)
}
