package com.ultron.ai.service.messages

import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.util.Log
import com.ultron.ai.core.people.SmsLine

/**
 * Opens the SMS app with the recipient number and text prefilled via Intent.ACTION_SENDTO.
 * This avoids needing the restricted SEND_SMS permission.
 */
class AndroidSms(private val context: Context) : SmsLine {

    private companion object {
        const val TAG = "AndroidSms"
    }

    override fun canSend(): Boolean =
        context.packageManager.hasSystemFeature(PackageManager.FEATURE_TELEPHONY_MESSAGING)

    override suspend fun send(number: String, text: String): SmsLine.Result {
        return try {
            val intent = Intent(Intent.ACTION_SENDTO, Uri.parse("smsto:$number")).apply {
                putExtra("sms_body", text)
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
            SmsLine.Result.Sent
        } catch (e: Exception) {
            Log.e(TAG, "Failed to launch SMS app: ${e.message}", e)
            SmsLine.Result.Failed("Could not open SMS application")
        }
    }
}
