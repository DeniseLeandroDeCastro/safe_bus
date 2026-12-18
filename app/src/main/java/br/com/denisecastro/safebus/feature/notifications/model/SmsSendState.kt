package br.com.denisecastro.safebus.feature.notifications.model

sealed interface SmsSendState {

    data object Pending : SmsSendState

    data object Sending : SmsSendState

    data object Sent : SmsSendState

    data object Delivered : SmsSendState

    data class Error(
        val resultCode: Int
    ) : SmsSendState
}