package br.com.denisecastro.safebus.feature.notifications.service

import android.annotation.SuppressLint
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.telephony.SmsManager
import br.com.denisecastro.safebus.feature.notifications.receiver.SmsBroadcastReceiver
import br.com.denisecastro.safebus.feature.permission.hasSmsPermission
import br.com.denisecastro.safebus.feature.permission.isSmsSupported
import java.util.UUID

class SmsService(context: Context) {

    private val applicationContext = context.applicationContext

    @Suppress("DEPRECATION")
    private fun getSmsManager(): SmsManager {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            applicationContext.getSystemService(SmsManager::class.java)
                ?: throw IllegalStateException("SMS service unavailable.")
        } else {
            SmsManager.getDefault()
        }
    }

    @SuppressLint("MissingPermission")
    fun sendSms(
        contactId: String,
        phone: String,
        message: String
    ): Result<String> {
        return runCatching {
            check(isSmsSupported(applicationContext)) {
                "SMS is not supported on this device."
            }

            check(hasSmsPermission(applicationContext)) {
                "SMS permission not granted."
            }

            require(contactId.isNotBlank()) {
                "Contact ID cannot be empty."
            }

            require(phone.isNotBlank()) {
                "Phone number cannot be empty."
            }

            require(message.isNotBlank()) {
                "Message cannot be empty."
            }

            val requestId = UUID.randomUUID().toString()
            val smsManager = getSmsManager()
            val messageParts = smsManager.divideMessage(message)
            val totalParts = messageParts.size

            val sentIntents = ArrayList<PendingIntent>()
            val deliveredIntents = ArrayList<PendingIntent>()

            messageParts.indices.forEach { partIndex ->

                sentIntents.add(
                    createPendingIntent(
                        action = SmsBroadcastReceiver.ACTION_SMS_SENT,
                        contactId = contactId,
                        requestId = requestId,
                        partIndex = partIndex,
                        totalParts = totalParts
                    )
                )

                deliveredIntents.add(
                    createPendingIntent(
                        action = SmsBroadcastReceiver.ACTION_SMS_DELIVERED,
                        contactId = contactId,
                        requestId = requestId,
                        partIndex = partIndex,
                        totalParts = totalParts
                    )
                )
            }

            if (totalParts == 1) {
                smsManager.sendTextMessage(
                    phone,
                    null,
                    messageParts.first(),
                    sentIntents.first(),
                    deliveredIntents.first()
                )
            } else {
                smsManager.sendMultipartTextMessage(
                    phone,
                    null,
                    messageParts,
                    sentIntents,
                    deliveredIntents
                )
            }

            requestId
        }
    }

    private fun createPendingIntent(
        action: String,
        contactId: String,
        requestId: String,
        partIndex: Int,
        totalParts: Int
    ): PendingIntent {

        val intent = Intent(
            applicationContext,
            SmsBroadcastReceiver::class.java
        ).apply {
            this.action = action

            data = Uri.Builder()
                .scheme("safebus")
                .authority("sms")
                .appendPath(requestId)
                .appendPath(action)
                .appendPath(partIndex.toString())
                .build()

            putExtra(
                SmsBroadcastReceiver.EXTRA_CONTACT_ID,
                contactId
            )

            putExtra(
                SmsBroadcastReceiver.EXTRA_REQUEST_ID,
                requestId
            )

            putExtra(
                SmsBroadcastReceiver.EXTRA_PART_INDEX,
                partIndex
            )

            putExtra(
                SmsBroadcastReceiver.EXTRA_TOTAL_PARTS,
                totalParts
            )
        }

        return PendingIntent.getBroadcast(
            applicationContext,
            0,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or
                    PendingIntent.FLAG_IMMUTABLE
        )
    }
}
