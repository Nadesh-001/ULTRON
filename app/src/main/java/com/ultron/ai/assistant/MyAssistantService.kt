package com.ultron.ai.assistant

import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.provider.Settings
import android.service.voice.VoiceInteractionService
import android.util.Log
import android.widget.Toast

/**
 * System-bound VoiceInteractionService that registers ULTRON as a selectable
 * default digital assistant (long-press Home / corner-swipe gesture).
 */
class MyAssistantService : VoiceInteractionService() {

    override fun onReady() {
        super.onReady()
        Log.i(TAG, "MyAssistantService ready — active default assistant")
    }

    override fun onShutdown() {
        Log.i(TAG, "MyAssistantService shutting down")
        super.onShutdown()
    }

    companion object {
        private const val TAG = "MyAssistantService"

        fun isDefaultAssistant(context: Context): Boolean = runCatching {
            isActiveService(context, ComponentName(context, MyAssistantService::class.java))
        }.getOrDefault(false)

        fun openAssistantSettings(context: Context) {
            val intent = Intent(Settings.ACTION_VOICE_INPUT_SETTINGS).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            val started = runCatching {
                context.startActivity(intent)
            }.isSuccess
            if (!started) {
                Log.w(TAG, "OEM ROM blocked ACTION_VOICE_INPUT_SETTINGS")
                Toast.makeText(
                    context,
                    "Please enable ULTRON as your default Digital Assistant in System Settings.",
                    Toast.LENGTH_LONG
                ).show()
            }
        }
    }
}
