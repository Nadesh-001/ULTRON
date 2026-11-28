package com.ultron.ai.service

import android.accessibilityservice.AccessibilityService
import android.accessibilityservice.GestureDescription
import android.graphics.Path
import android.util.Log
import android.view.accessibility.AccessibilityEvent
import android.view.accessibility.AccessibilityNodeInfo

/**
 * System-level AccessibilityService giving ULTRON screen-reading and
 * gesture-dispatch capabilities when explicitly enabled by the user.
 */
class UltronAccessibilityService : AccessibilityService() {

    companion object {
        private const val TAG = "UltronAccessibility"

        @Volatile
        var instance: UltronAccessibilityService? = null
            private set
    }

    override fun onServiceConnected() {
        super.onServiceConnected()
        instance = this
        Log.i(TAG, "UltronAccessibilityService connected")
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        // Screen context is queried on demand via rootInActiveWindow.
    }

    override fun onInterrupt() {
        Log.w(TAG, "UltronAccessibilityService interrupted")
    }

    override fun onDestroy() {
        if (instance === this) instance = null
        super.onDestroy()
    }

    fun readActiveWindowText(): String {
        val root = rootInActiveWindow ?: return ""
        val sb = StringBuilder()
        collectText(root, sb)
        return sb.toString().trim()
    }

    /**
     * Captures a structured semantic summary of the active screen via Accessibility
     * (active app package, visible text, content descriptions, and interactive node roles).
     */
    fun captureScreenContext(maxNodes: Int = 80, maxChars: Int = 3500): String {
        val root = rootInActiveWindow ?: return ""
        val pkg = root.packageName?.toString().orEmpty()
        val lines = mutableListOf<String>()
        var chars = 0
        collectStructured(root, lines, maxNodes) { addedLen ->
            chars += addedLen
            chars < maxChars
        }
        if (lines.isEmpty()) return ""
        return buildString {
            if (pkg.isNotBlank()) appendLine("Active App: $pkg")
            lines.forEach { appendLine(it) }
        }.trim()
    }

    fun tapAt(x: Float, y: Float): Boolean {
        val path = Path().apply { moveTo(x, y) }
        val gesture = GestureDescription.Builder()
            .addStroke(GestureDescription.StrokeDescription(path, 0L, 50L))
            .build()
        return dispatchGesture(gesture, null, null)
    }

    private fun collectText(node: AccessibilityNodeInfo, out: StringBuilder) {
        node.text?.takeIf { it.isNotBlank() }?.let { out.appendLine(it) }
        for (i in 0 until node.childCount) {
            node.getChild(i)?.let { child ->
                collectText(child, out)
                @Suppress("DEPRECATION")
                child.recycle()
            }
        }
    }

    private fun collectStructured(
        node: AccessibilityNodeInfo,
        out: MutableList<String>,
        maxNodes: Int,
        canContinue: (Int) -> Boolean
    ) {
        if (out.size >= maxNodes) return
        val label = node.text?.toString()?.trim()?.takeIf { it.isNotBlank() }
            ?: node.contentDescription?.toString()?.trim()?.takeIf { it.isNotBlank() }
        if (label != null) {
            val tag = when {
                node.isEditable -> "[input] "
                node.isChecked -> "[checked] "
                node.isClickable -> "[btn] "
                else -> ""
            }
            val line = "$tag$label"
            if (out.lastOrNull() != line) {
                out.add(line)
                if (!canContinue(line.length + 1)) return
            }
        }
        for (i in 0 until node.childCount) {
            if (out.size >= maxNodes) break
            node.getChild(i)?.let { child ->
                collectStructured(child, out, maxNodes, canContinue)
                @Suppress("DEPRECATION")
                child.recycle()
            }
        }
    }
}
