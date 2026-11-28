package com.ultron.ai.service

import android.content.Intent
import android.net.VpnService
import android.util.Log

/**
 * Local VPN service entry point for ULTRON traffic inspection/filtering.
 */
class UltronVpnService : VpnService() {

    companion object {
        private const val TAG = "UltronVpnService"
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        Log.i(TAG, "UltronVpnService started")
        return START_NOT_STICKY
    }

    override fun onRevoke() {
        Log.w(TAG, "UltronVpnService revoked by user or system")
        stopSelf()
        super.onRevoke()
    }
}
