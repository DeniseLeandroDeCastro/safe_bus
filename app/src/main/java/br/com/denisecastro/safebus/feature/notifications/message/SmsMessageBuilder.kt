package br.com.denisecastro.safebus.feature.notifications.message

import android.content.Context
import br.com.denisecastro.safebus.R

class SmsMessageBuilder(context: Context) {

    private val applicationContext = context.applicationContext

    fun build(
        userName: String,
        alertType: String,
        latitude: Double,
        longitude: Double
    ): String {
        require(userName.isNotBlank()) {
            "User name cannot be empty."
        }

        val locationUrl =
            "https://maps.google.com/?q=$latitude,$longitude"

        val messageResource = when (alertType) {
            "DANGER" -> R.string.sms_alert_danger
            "HARASSMENT" -> R.string.sms_alert_harassment

            else -> throw IllegalArgumentException(
                "Invalid alert type."
            )
        }

        return applicationContext.getString(
            messageResource,
            userName,
            locationUrl
        )
    }
}
