package br.com.denisecastro.safebus.feature.contacts.components.photo

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CameraAlt
import androidx.compose.material.icons.outlined.PersonOutline
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import br.com.denisecastro.safebus.R
import br.com.denisecastro.safebus.ui.theme.SafeBusTheme
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File

@Composable
fun ContactPhotoPicker(
    photoUri: Uri?,
    onPhotoSelected: (Uri) -> Unit,
    modifier: Modifier = Modifier,
    photoPath: String = "",
    onRemovePhoto: () -> Unit = {},
    enabled: Boolean = true
) {
    val context = LocalContext.current

    val launcher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        uri?.let(onPhotoSelected)
    }

    val bitmap by produceState<Bitmap?>(
        initialValue = null,
        key1 = photoUri,
        key2 = photoPath
    ) {
        value = null

        value = withContext(Dispatchers.IO) {
            runCatching {
                when {
                    photoUri != null -> {
                        context.contentResolver
                            .openInputStream(photoUri)
                            ?.use {
                                BitmapFactory.decodeStream(it)
                            }
                    }

                    photoPath.isNotBlank() -> {
                        val directory = File(
                            context.filesDir,
                            "contact_photos"
                        ).canonicalFile

                        val file = File(photoPath).canonicalFile

                        if (
                            file.parentFile == directory &&
                            file.isFile
                        ) {
                            BitmapFactory.decodeFile(
                                file.absolutePath
                            )
                        } else {
                            null
                        }
                    }

                    else -> null
                }
            }.getOrNull()
        }
    }

    val hasPhoto = photoUri != null || bitmap != null

    val photoActionText = stringResource(
        if (hasPhoto) {
            R.string.contact_change_photo
        } else {
            R.string.contact_add_photo
        }
    )

    val openGallery = {
        launcher.launch(
            PickVisualMediaRequest(
                ActivityResultContracts.PickVisualMedia.ImageOnly
            )
        )
    }

    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .padding(end = 12.dp, bottom = 8.dp)
                .clickable(
                    enabled = enabled,
                    onClick = openGallery
                ),
            contentAlignment = Alignment.Center
        ) {
            Box(
                modifier = Modifier
                    .size(132.dp)
                    .clip(CircleShape)
                    .background(
                        MaterialTheme.colorScheme.primaryContainer
                    )
                    .border(
                        width = 3.dp,
                        color = MaterialTheme.colorScheme.surface,
                        shape = CircleShape
                    ),
                contentAlignment = Alignment.Center
            ) {
                val image = bitmap

                if (image != null) {
                    Image(
                        bitmap = image.asImageBitmap(),
                        contentDescription = stringResource(
                            R.string.contact_photo
                        ),
                        modifier = Modifier
                            .size(132.dp)
                            .clip(CircleShape),
                        contentScale = ContentScale.Crop
                    )
                } else {
                    Icon(
                        imageVector = Icons.Outlined.PersonOutline,
                        contentDescription = null,
                        modifier = Modifier.size(64.dp),
                        tint = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                }
            }

            Box(
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .offset(x = 8.dp, y = 4.dp)
                    .size(44.dp)
                    .clip(CircleShape)
                    .background(
                        MaterialTheme.colorScheme.primary
                    )
                    .border(
                        width = 3.dp,
                        color = MaterialTheme.colorScheme.surface,
                        shape = CircleShape
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Outlined.CameraAlt,
                    contentDescription = photoActionText,
                    tint = MaterialTheme.colorScheme.onPrimary,
                    modifier = Modifier.size(22.dp)
                )
            }
        }

        Row(
            verticalAlignment = Alignment.CenterVertically
        ) {
            TextButton(
                onClick = openGallery,
                enabled = enabled
            ) {
                Text(
                    text = photoActionText,
                    style = MaterialTheme.typography.labelLarge
                )
            }

            if (hasPhoto || photoPath.isNotBlank()) {
                TextButton(
                    onClick = onRemovePhoto,
                    enabled = enabled
                ) {
                    Text(
                        text = stringResource(
                            R.string.contact_remove_photo
                        ),
                        style = MaterialTheme.typography.labelLarge,
                        color = if (enabled) {
                            MaterialTheme.colorScheme.error
                        } else {
                            MaterialTheme.colorScheme.onSurface.copy(
                                alpha = 0.38f
                            )
                        }
                    )
                }
            }
        }
    }
}

@Preview(name = "Foto - Claro", showBackground = true)
@Composable
private fun ContactPhotoPickerLightPreview() {
    SafeBusTheme(darkTheme = false) {
        ContactPhotoPicker(
            photoUri = null,
            onPhotoSelected = {}
        )
    }
}

@Preview(name = "Foto - Escuro", showBackground = true)
@Composable
private fun ContactPhotoPickerDarkPreview() {
    SafeBusTheme(darkTheme = true) {
        ContactPhotoPicker(
            photoUri = null,
            onPhotoSelected = {}
        )
    }
}
