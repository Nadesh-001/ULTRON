package com.ultron.ai.service

import android.app.admin.DeviceAdminReceiver
import android.content.Context
import android.content.Intent
import android.util.Log

/**
 * Device Admin receiver for ULTRON device-level lock and policy actions.
 */
class UltronDeviceAdminReceiver : DeviceAdminReceiver() {

    companion object {
        private const val TAG = "UltronDeviceAdmin"
    }

    override fun onEnabled(context: Context, intent: Intent) {
        super.onEnabled(context, intent)
        Log.i(TAG, "ULTRON Device Admin enabled")
    }

    override fun onDisabled(context: Context, intent: Intent) {
        super.onDisabled(context, intent)
        Log.i(TAG, "ULTRON Device Admin disabled")
    }
}
