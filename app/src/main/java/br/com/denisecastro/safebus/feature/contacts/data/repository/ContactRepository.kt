package br.com.denisecastro.safebus.feature.contacts.data.repository

import br.com.denisecastro.safebus.feature.contacts.data.model.Contact
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.tasks.await
import com.google.firebase.firestore.Source

class ContactRepository(
    private val firestore: FirebaseFirestore = FirebaseFirestore.getInstance()
) {

    suspend fun addContact(
        contact: Contact
    ): Result<String> {
        return try {
            val document = firestore
                .collection("contacts")
                .document()

            val data = mapOf(
                "userId" to contact.userId,
                "name" to contact.name,
                "phone" to contact.phone,
                "relationship" to contact.relationship,
                "photoUrl" to contact.photoUrl
            )

            document.set(data).await()

            Result.success(document.id)
        } catch (exception: CancellationException) {
            throw exception
        } catch (exception: Exception) {
            Result.failure(exception)
        }
    }

    suspend fun getContacts(
        userId: String,
        source: Source = Source.DEFAULT
    ): Result<List<Contact>> {
        return try {
            val snapshot = firestore
                .collection("contacts")
                .whereEqualTo("userId", userId)
                .get(source)
                .await()

            val contacts = snapshot.documents.map { document ->
                Contact(
                    id = document.id,
                    userId = document.getString("userId").orEmpty(),
                    name = document.getString("name").orEmpty(),
                    phone = document.getString("phone").orEmpty(),
                    relationship = document.getString("relationship").orEmpty(),
                    photoUrl = document.getString("photoUrl").orEmpty()
                )
            }

            Result.success(contacts)
        } catch (exception: CancellationException) {
            throw exception
        } catch (exception: Exception) {
            Result.failure(exception)
        }
    }

    suspend fun getContact(
        contactId: String
    ): Result<Contact> {
        return try {
            val document = firestore
                .collection("contacts")
                .document(contactId)
                .get()
                .await()

            if (!document.exists()) {
                return Result.failure(
                    NoSuchElementException("Contact not found.")
                )
            }

            val contact = Contact(
                id = document.id,
                userId = document.getString("userId").orEmpty(),
                name = document.getString("name").orEmpty(),
                phone = document.getString("phone").orEmpty(),
                relationship = document.getString("relationship").orEmpty(),
                photoUrl = document.getString("photoUrl").orEmpty()
            )

            Result.success(contact)
        } catch (exception: CancellationException) {
            throw exception
        } catch (exception: Exception) {
            Result.failure(exception)
        }
    }

    suspend fun updateContact(
        contact: Contact
    ): Result<Unit> {
        return try {
            val data = mapOf(
                "name" to contact.name,
                "phone" to contact.phone,
                "relationship" to contact.relationship,
                "photoUrl" to contact.photoUrl
            )

            firestore
                .collection("contacts")
                .document(contact.id)
                .update(data)
                .await()

            Result.success(Unit)
        } catch (exception: CancellationException) {
            throw exception
        } catch (exception: Exception) {
            Result.failure(exception)
        }
    }

    suspend fun deleteContact(
        contactId: String
    ): Result<Unit> {
        return try {
            firestore
                .collection("contacts")
                .document(contactId)
                .delete()
                .await()

            Result.success(Unit)
        } catch (exception: CancellationException) {
            throw exception
        } catch (exception: Exception) {
            Result.failure(exception)
        }
    }
}
