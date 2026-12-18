package br.com.denisecastro.safebus.feature.notifications.model

data class SmsSendResult(
    val contactId: String,
    val state: SmsSendState = SmsSendState.Pending
)
