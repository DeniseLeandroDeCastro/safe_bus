package br.com.denisecastro.safebus.feature.contacts.components.avatar

import android.graphics.BitmapFactory
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.PersonOutline
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.produceState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import br.com.denisecastro.safebus.ui.theme.SafeBusTheme
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File

@Composable
fun ContactAvatar(
    photoPath: String,
    modifier: Modifier = Modifier
) {
    val bitmap = produceState<ImageBitmap?>(
        initialValue = null,
        key1 = photoPath
    ) {
        value = null

        value = withContext(Dispatchers.IO) {
            if (photoPath.isBlank()) {
                null
            } else {
                runCatching {
                    val file = File(photoPath)

                    if (file.isFile) {
                        BitmapFactory
                            .decodeFile(file.absolutePath)
                            ?.asImageBitmap()
                    } else {
                        null
                    }
                }.getOrNull()
            }
        }
    }

    Box(
        modifier = modifier
            .size(64.dp)
            .clip(CircleShape)
            .background(
                MaterialTheme.colorScheme.primaryContainer
            ),
        contentAlignment = Alignment.Center
    ) {
        val image = bitmap.value

        if (image != null) {
            Image(
                bitmap = image,
                contentDescription = null,
                modifier = Modifier.matchParentSize(),
                contentScale = ContentScale.Crop
            )
        } else {
            Icon(
                imageVector = Icons.Outlined.PersonOutline,
                contentDescription = null,
                modifier = Modifier.size(36.dp),
                tint = MaterialTheme.colorScheme.onPrimaryContainer
            )
        }
    }
}

@Preview(name = "Avatar - Claro", showBackground = true)
@Composable
private fun ContactAvatarLightPreview() {
    SafeBusTheme(darkTheme = false) {
        ContactAvatar(photoPath = "")
    }
}

@Preview(name = "Avatar - Escuro", showBackground = true)
@Composable
private fun ContactAvatarDarkPreview() {
    SafeBusTheme(darkTheme = true) {
        ContactAvatar(photoPath = "")
    }
}


