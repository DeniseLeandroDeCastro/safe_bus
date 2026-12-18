package br.com.denisecastro.safebus.feature.contacts.viewmodel

import android.app.Application
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import br.com.denisecastro.safebus.feature.contacts.data.model.Contact
import br.com.denisecastro.safebus.feature.contacts.data.model.ContactUiState
import br.com.denisecastro.safebus.feature.contacts.data.repository.ContactPhotoRepository
import br.com.denisecastro.safebus.feature.contacts.data.repository.ContactRepository
import br.com.denisecastro.safebus.feature.utils.PhoneNumberUtils
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class ContactsViewModel(
    application: Application
) : AndroidViewModel(application) {

    private val repository = ContactRepository()
    private val photoRepository = ContactPhotoRepository(application)
    private val auth = FirebaseAuth.getInstance()

    // Estado do formulário
    private val _uiState = MutableStateFlow(ContactUiState())
    val uiState: StateFlow<ContactUiState> = _uiState.asStateFlow()

    // Lista de contatos cadastrados
    private val _contacts = MutableStateFlow<List<Contact>>(emptyList())
    val contacts: StateFlow<List<Contact>> = _contacts.asStateFlow()

    // Estado de carregamento da lista
    private val _isLoadingContacts = MutableStateFlow(false)
    val isLoadingContacts: StateFlow<Boolean> =
        _isLoadingContacts.asStateFlow()

    // Mensagem de erro da consulta
    private val _contactsError = MutableStateFlow<String?>(null)
    val contactsError: StateFlow<String?> =
        _contactsError.asStateFlow()

    fun onNameChange(value: String) {
        _uiState.update {
            it.copy(name = value, errorMessage = null)
        }
    }

    fun onPhoneChange(value: String) {
        _uiState.update {
            it.copy(phone = value, errorMessage = null)
        }
    }

    fun onRelationshipChange(value: String) {
        _uiState.update {
            it.copy(relationship = value, errorMessage = null)
        }
    }

    fun prepareNewContact() {
        _uiState.value = ContactUiState()
    }

    fun loadContact(contactId: String) {
        _uiState.value = ContactUiState(
            contactId = contactId,
            isLoadingContact = true
        )

        viewModelScope.launch {
            val result = repository.getContact(contactId)

            result.onSuccess { contact ->
                _uiState.value = ContactUiState(
                    contactId = contact.id,
                    name = contact.name,
                    phone = contact.phone,
                    relationship = contact.relationship,
                    photoUrl = contact.photoUrl
                )
            }

            result.onFailure {
                _uiState.update {
                    it.copy(
                        isLoadingContact = false,
                        errorMessage =
                            "Não foi possível carregar o contato."
                    )
                }
            }
        }
    }

    fun saveContact(
        photoUri: Uri?,
        removePhoto: Boolean = false,
        onSuccess: () -> Unit
    ) {
        val state = _uiState.value

        if (
            !state.isFormValid ||
            state.isLoading ||
            state.isLoadingContact ||
            state.isDeleting
        ) return

        val normalizedPhone = PhoneNumberUtils.normalize(state.phone)
            ?: return

        val userId = auth.currentUser?.uid

        if (userId == null) {
            _uiState.update {
                it.copy(
                    errorMessage = "Usuário não autenticado."
                )
            }
            return
        }

        _uiState.update {
            it.copy(
                isLoading = true,
                errorMessage = null
            )
        }

        viewModelScope.launch {
            val previousPhoto = state.photoUrl
            var newPhotoPath: String? = null

            try {
                val photoPath = when {
                    photoUri != null -> {
                        photoRepository.savePhoto(photoUri).also {
                            newPhotoPath = it
                        }
                    }

                    removePhoto -> ""

                    else -> previousPhoto
                }

                val contact = Contact(
                    id = state.contactId,
                    userId = userId,
                    name = state.name.trim(),
                    phone = normalizedPhone,
                    relationship = state.relationship.trim(),
                    photoUrl = photoPath
                )

                if (state.isEditing) {
                    repository.updateContact(contact).getOrThrow()
                } else {
                    repository.addContact(contact).getOrThrow()
                }

            } catch (exception: CancellationException) {
                throw exception

            } catch (exception: Exception) {
                newPhotoPath?.let {
                    deletePhotoSafely(it)
                }

                _uiState.update {
                    it.copy(
                        isLoading = false,
                        errorMessage =
                            "Não foi possível salvar o contato. Tente novamente."
                    )
                }

                return@launch
            }

            if (
                previousPhoto.isNotBlank() &&
                (newPhotoPath != null || removePhoto)
            ) {
                deletePhotoSafely(previousPhoto)
            }

            prepareNewContact()
            onSuccess()
        }
    }

    fun deleteContact(onSuccess: () -> Unit) {
        val state = _uiState.value

        if (
            !state.isEditing ||
            state.isDeleting ||
            state.isLoading ||
            state.isLoadingContact
        ) return

        _uiState.update {
            it.copy(
                isDeleting = true,
                errorMessage = null
            )
        }

        viewModelScope.launch {
            val result = repository.deleteContact(
                state.contactId
            )

            result.onSuccess {
                deletePhotoSafely(state.photoUrl)

                prepareNewContact()
                onSuccess()
            }

            result.onFailure {
                _uiState.update {
                    it.copy(
                        isDeleting = false,
                        errorMessage =
                            "Não foi possível excluir o contato. Tente novamente."
                    )
                }
            }
        }
    }

    private suspend fun deletePhotoSafely(photoPath: String) {
        try {
            photoRepository.deletePhoto(photoPath)
        } catch (exception: CancellationException) {
            throw exception
        } catch (exception: Exception) {
            android.util.Log.w(
                "ContactsViewModel",
                "Unable to delete local contact photo.",
                exception
            )
        }
    }

    fun loadContacts() {
        val userId = auth.currentUser?.uid

        if (userId == null) {
            _contactsError.value = "Usuário não autenticado."
            return
        }

        viewModelScope.launch {
            _isLoadingContacts.value = true
            _contactsError.value = null

            val result = repository.getContacts(userId)

            result.onSuccess { contactList ->
                _contacts.value = contactList.sortedBy {
                    it.name.lowercase()
                }
            }

            result.onFailure {
                _contactsError.value =
                    "Não foi possível carregar os contatos."
            }

            _isLoadingContacts.value = false
        }
    }
}
