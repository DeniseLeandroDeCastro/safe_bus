package br.com.denisecastro.safebus.feature.notifications.receiver

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.util.Log

class SmsBroadcastReceiver : BroadcastReceiver() {

    override fun onReceive(
        context: Context,
        intent: Intent
    ) {
        val contactId = intent.getStringExtra(EXTRA_CONTACT_ID)
            ?: return

        val requestId = intent.getStringExtra(EXTRA_REQUEST_ID)
            ?: return

        val partIndex = intent.getIntExtra(EXTRA_PART_INDEX, -1)
        val totalParts = intent.getIntExtra(EXTRA_TOTAL_PARTS, 0)

        if (partIndex !in 0 until totalParts) {
            return
        }

        when (intent.action) {
            ACTION_SMS_SENT,
            ACTION_SMS_DELIVERED -> {
                Log.d(
                    TAG,
                    "Action: ${intent.action}, " +
                            "Request: $requestId, " +
                            "Part: ${partIndex + 1}/$totalParts, " +
                            "Result: $resultCode"
                )
            }
        }
    }

    companion object {
        private const val TAG = "SafeBusSMS"

        const val ACTION_SMS_SENT =
            "br.com.denisecastro.safebus.SMS_SENT"

        const val ACTION_SMS_DELIVERED =
            "br.com.denisecastro.safebus.SMS_DELIVERED"

        const val EXTRA_CONTACT_ID = "contact_id"
        const val EXTRA_REQUEST_ID = "request_id"
        const val EXTRA_PART_INDEX = "part_index"
        const val EXTRA_TOTAL_PARTS = "total_parts"
    }
}
