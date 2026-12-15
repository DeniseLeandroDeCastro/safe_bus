package br.com.denisecastro.safebus.feature.contacts.data.repository

import android.content.Context
import android.net.Uri
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.util.UUID

class ContactPhotoRepository(
    private val context: Context
) {

    private val directory: File
        get() = File(context.filesDir, "contact_photos")

    suspend fun savePhoto(uri: Uri): String =
        withContext(Dispatchers.IO) {

            directory.mkdirs()

            val file = File(
                directory,
                UUID.randomUUID().toString()
            )

            try {
                val input = context.contentResolver
                    .openInputStream(uri)
                    ?: error("Unable to open image.")

                input.use { source ->
                    file.outputStream().use { destination ->
                        source.copyTo(destination)
                    }
                }

                file.absolutePath

            } catch (exception: Exception) {
                file.delete()
                throw exception
            }
        }

    suspend fun deletePhoto(photoPath: String): Boolean =
        withContext(Dispatchers.IO) {

            if (photoPath.isBlank()) {
                return@withContext true
            }

            val file = File(photoPath).canonicalFile

            if (file.parentFile != directory.canonicalFile) {
                return@withContext false
            }

            !file.exists() || file.delete()
        }
}
