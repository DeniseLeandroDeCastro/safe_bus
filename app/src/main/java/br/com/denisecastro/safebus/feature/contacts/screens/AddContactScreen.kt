package br.com.denisecastro.safebus.feature.contacts.screens

import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import br.com.denisecastro.safebus.R
import br.com.denisecastro.safebus.feature.contacts.components.dialog.ContactDeleteConfirmationDialog
import br.com.denisecastro.safebus.feature.contacts.components.form.ContactForm
import br.com.denisecastro.safebus.feature.contacts.components.photo.ContactPhotoPicker
import br.com.denisecastro.safebus.feature.contacts.data.model.ContactUiState
import br.com.denisecastro.safebus.feature.contacts.viewmodel.ContactsViewModel
import br.com.denisecastro.safebus.ui.components.buttons.primary.PrimaryButton
import br.com.denisecastro.safebus.ui.theme.SafeBusTheme

@Composable
fun AddContactScreen(
    onBackClick: () -> Unit,
    onSaveSuccess: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: ContactsViewModel = viewModel(),
    contactId: String? = null
) {
    val uiState by viewModel.uiState.collectAsState()

    var photoUriString by rememberSaveable(contactId) {
        mutableStateOf<String?>(null)
    }

    var removePhoto by rememberSaveable(contactId) {
        mutableStateOf(false)
    }

    var showDeleteDialog by rememberSaveable(contactId) {
        mutableStateOf(false)
    }

    var initialized by rememberSaveable(contactId) {
        mutableStateOf(false)
    }

    val isEditing = contactId != null

    val isBusy = uiState.isLoading ||
            uiState.isLoadingContact ||
            uiState.isDeleting

    LaunchedEffect(contactId) {
        if (!initialized || (isEditing && uiState.contactId != contactId)) {
            if (contactId == null) {
                viewModel.prepareNewContact()
            } else {
                viewModel.loadContact(contactId)
            }

            initialized = true
        }
    }

    BackHandler(
        enabled = uiState.isLoading || uiState.isDeleting
    ) {}

    Surface(
        modifier = modifier
            .fillMaxSize()
            .windowInsetsPadding(WindowInsets.navigationBars),
        color = MaterialTheme.colorScheme.background
    ) {
        when {
            !initialized || uiState.isLoadingContact -> {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator()
                }
            }

            isEditing &&
                    !uiState.isFormValid &&
                    uiState.errorMessage != null -> {

                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Text(
                        text = uiState.errorMessage.orEmpty(),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.error,
                        textAlign = TextAlign.Center
                    )

                    TextButton(
                        onClick = {
                            contactId?.let(viewModel::loadContact)
                        }
                    ) {
                        Text(
                            text = stringResource(
                                R.string.contact_retry
                            )
                        )
                    }

                    TextButton(onClick = onBackClick) {
                        Text(
                            text = stringResource(R.string.back)
                        )
                    }
                }
            }

            else -> {
                AddContactContent(
                    uiState = uiState,
                    isEditing = isEditing,
                    photoUri = photoUriString?.let(Uri::parse),
                    photoPath = if (removePhoto) {
                        ""
                    } else {
                        uiState.photoUrl
                    },
                    onPhotoSelected = { uri ->
                        photoUriString = uri.toString()
                        removePhoto = false
                    },
                    onRemovePhoto = {
                        photoUriString = null
                        removePhoto = true
                    },
                    onNameChange = viewModel::onNameChange,
                    onPhoneChange = viewModel::onPhoneChange,
                    onRelationshipChange = viewModel::onRelationshipChange,
                    onBackClick = onBackClick,
                    onSaveClick = {
                        viewModel.saveContact(
                            photoUri = photoUriString?.let(Uri::parse),
                            removePhoto = removePhoto,
                            onSuccess = onSaveSuccess
                        )
                    },
                    onDeleteClick = {
                        showDeleteDialog = true
                    }
                )
            }
        }
    }

    if (showDeleteDialog && !isBusy) {
        ContactDeleteConfirmationDialog(
            contactName = uiState.name,
            onConfirm = {
                showDeleteDialog = false

                viewModel.deleteContact(
                    onSuccess = onSaveSuccess
                )
            },
            onDismiss = {
                showDeleteDialog = false
            }
        )
    }
}

@Composable
private fun AddContactContent(
    uiState: ContactUiState,
    isEditing: Boolean,
    photoUri: Uri?,
    photoPath: String,
    onPhotoSelected: (Uri) -> Unit,
    onRemovePhoto: () -> Unit,
    onNameChange: (String) -> Unit,
    onPhoneChange: (String) -> Unit,
    onRelationshipChange: (String) -> Unit,
    onBackClick: () -> Unit,
    onSaveClick: () -> Unit,
    onDeleteClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isBusy = uiState.isLoading || uiState.isDeleting

    Column(
        modifier = modifier
            .fillMaxSize()
            .imePadding()
    ) {
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(24.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                IconButton(
                    onClick = onBackClick,
                    enabled = !isBusy
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = stringResource(R.string.back)
                    )
                }

                Text(
                    text = stringResource(
                        if (isEditing) {
                            R.string.contact_edit_title
                        } else {
                            R.string.contact_add_title
                        }
                    ),
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.onBackground
                )
            }

            Text(
                text = stringResource(
                    if (isEditing) {
                        R.string.contact_edit_description
                    } else {
                        R.string.contact_add_description
                    }
                ),
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            ContactPhotoPicker(
                photoUri = photoUri,
                photoPath = photoPath,
                onPhotoSelected = onPhotoSelected,
                onRemovePhoto = onRemovePhoto,
                enabled = !isBusy,
                modifier = Modifier.align(Alignment.CenterHorizontally)
            )

            ContactForm(
                name = uiState.name,
                onNameChange = {
                    if (!isBusy) onNameChange(it)
                },
                phone = uiState.phone,
                onPhoneChange = {
                    if (!isBusy) onPhoneChange(it)
                },
                relationship = uiState.relationship,
                onRelationshipChange = {
                    if (!isBusy) onRelationshipChange(it)
                }
            )

            uiState.errorMessage?.let { message ->
                Text(
                    text = message,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.error
                )
            }
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(
                    start = 20.dp,
                    end = 20.dp,
                    top = 16.dp,
                    bottom = 20.dp
                ),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            PrimaryButton(
                text = stringResource(
                    if (isEditing) {
                        R.string.contact_save_changes
                    } else {
                        R.string.contact_save
                    }
                ),
                onClick = onSaveClick,
                enabled = uiState.isFormValid && !isBusy,
                isLoading = uiState.isLoading,
                modifier = Modifier.fillMaxWidth()
            )

            if (isEditing) {
                TextButton(
                    onClick = onDeleteClick,
                    enabled = !isBusy,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Delete,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.error
                        )

                        Text(
                            text = stringResource(
                                if (uiState.isDeleting) {
                                    R.string.contact_deleting
                                } else {
                                    R.string.contact_delete
                                }
                            ),
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.error
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun AddContactPreviewContent(
    isEditing: Boolean
) {
    Surface(
        modifier = Modifier
            .fillMaxSize()
            .windowInsetsPadding(WindowInsets.navigationBars),
        color = MaterialTheme.colorScheme.background
    ) {
        AddContactContent(
            uiState = ContactUiState(
                contactId = if (isEditing) "1" else "",
                name = if (isEditing) "Maria Silva" else "",
                phone = if (isEditing) "(84) 99999-9999" else "",
                relationship = if (isEditing) "Mãe" else ""
            ),
            isEditing = isEditing,
            photoUri = null,
            photoPath = "",
            onPhotoSelected = {},
            onRemovePhoto = {},
            onNameChange = {},
            onPhoneChange = {},
            onRelationshipChange = {},
            onBackClick = {},
            onSaveClick = {},
            onDeleteClick = {}
        )
    }
}

@Preview(
    name = "Adicionar contato - Claro",
    showSystemUi = true
)
@Composable
private fun AddContactScreenLightPreview() {
    SafeBusTheme(darkTheme = false) {
        AddContactPreviewContent(isEditing = false)
    }
}

@Preview(
    name = "Adicionar contato - Escuro",
    showSystemUi = true
)
@Composable
private fun AddContactScreenDarkPreview() {
    SafeBusTheme(darkTheme = true) {
        AddContactPreviewContent(isEditing = false)
    }
}

@Preview(
    name = "Editar contato - Claro",
    showSystemUi = true
)
@Composable
private fun EditContactScreenLightPreview() {
    SafeBusTheme(darkTheme = false) {
        AddContactPreviewContent(isEditing = true)
    }
}

@Preview(
    name = "Editar contato - Escuro",
    showSystemUi = true
)
@Composable
private fun EditContactScreenDarkPreview() {
    SafeBusTheme(darkTheme = true) {
        AddContactPreviewContent(isEditing = true)
    }
}
