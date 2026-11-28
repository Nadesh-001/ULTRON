package com.ultron.ai.service

import android.content.ClipboardManager
import android.content.Context
import android.net.Uri
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

data class SharedPayload(
    val text: String? = null,
    val imageUri: Uri? = null,
    val mimeType: String? = null
)

data class ClipboardSnippet(
    val text: String,
    val isUrl: Boolean,
    val timestamp: Long = System.currentTimeMillis()
)

/**
 * Coordinates Android Share-sheet payloads and foreground clipboard snippets
 * into the active ULTRON Chat UI without background clipboard polling.
 */
object SharedContentBus {

    private const val MIN_CLIP_LEN = 4
    private const val MAX_CLIP_LEN = 4000

    private val _pendingShare = MutableStateFlow<SharedPayload?>(null)
    val pendingShare: StateFlow<SharedPayload?> = _pendingShare.asStateFlow()

    private val _clipboardSnippet = MutableStateFlow<ClipboardSnippet?>(null)
    val clipboardSnippet: StateFlow<ClipboardSnippet?> = _clipboardSnippet.asStateFlow()

    @Volatile
    private var lastClipboardHash: Int = 0

    fun postShare(payload: SharedPayload) {
        _pendingShare.value = payload
    }

    fun consumeShare() {
        _pendingShare.value = null
    }

    fun checkClipboard(context: Context) {
        runCatching {
            val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager ?: return
            val clip = cm.primaryClip ?: return
            if (clip.itemCount == 0) return
            val raw = clip.getItemAt(0).coerceToText(context)?.toString()?.trim().orEmpty()
            if (raw.length < MIN_CLIP_LEN || raw.length > MAX_CLIP_LEN) return
            val hash = raw.hashCode()
            if (hash == lastClipboardHash) return
            lastClipboardHash = hash
            val isUrl = raw.startsWith("http://", ignoreCase = true) ||
                raw.startsWith("https://", ignoreCase = true)
            _clipboardSnippet.value = ClipboardSnippet(text = raw, isUrl = isUrl)
        }
    }

    fun dismissClipboard() {
        _clipboardSnippet.value = null
    }
}
