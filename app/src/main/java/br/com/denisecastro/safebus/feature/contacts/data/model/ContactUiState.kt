package br.com.denisecastro.safebus.feature.contacts.data.model

import br.com.denisecastro.safebus.feature.utils.PhoneNumberUtils

data class ContactUiState(
    val name: String = "",
    val phone: String = "",
    val relationship: String = "",
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val contactId: String = "",
    val photoUrl: String = "",
    val isLoadingContact: Boolean = false,
    val isDeleting: Boolean = false
) {

    val isPhoneValid: Boolean
        get() = PhoneNumberUtils.isValid(phone)

    val isFormValid: Boolean
        get() = name.isNotBlank() && isPhoneValid

    val isEditing: Boolean
        get() = contactId.isNotBlank()
}

