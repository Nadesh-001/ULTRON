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
}
