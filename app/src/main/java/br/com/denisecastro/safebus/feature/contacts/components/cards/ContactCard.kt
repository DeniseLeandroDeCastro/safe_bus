
package br.com.denisecastro.safebus.feature.contacts.components.cards

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Call
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.Email
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import br.com.denisecastro.safebus.R
import br.com.denisecastro.safebus.feature.contacts.components.avatar.ContactAvatar
import br.com.denisecastro.safebus.feature.contacts.components.buttons.ContactActionButton
import br.com.denisecastro.safebus.feature.contacts.data.model.Contact
import br.com.denisecastro.safebus.feature.utils.PhoneNumberUtils
import br.com.denisecastro.safebus.ui.theme.SafeBusTheme

@Composable
fun ContactCard(
    contact: Contact,
    onCallClick: () -> Unit,
    onMessageClick: () -> Unit,
    onEditClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        border = BorderStroke(
            width = 1.dp,
            color = MaterialTheme.colorScheme.outlineVariant
        ),
        elevation = CardDefaults.cardElevation(
            defaultElevation = 2.dp
        )
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                ContactAvatar(
                    photoPath = contact.photoUrl
                )

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = contact.name,
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onSurface
                    )

                    if (contact.relationship.isNotBlank()) {
                        Text(
                            text = contact.relationship,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }

                    Text(
                        text = PhoneNumberUtils.format(contact.phone),
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            HorizontalDivider(
                color = MaterialTheme.colorScheme.outlineVariant
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                ContactActionButton(
                    icon = Icons.Outlined.Call,
                    text = stringResource(R.string.contact_call),
                    onClick = onCallClick,
                    modifier = Modifier.weight(1f)
                )

                ContactActionButton(
                    icon = Icons.Outlined.Email,
                    text = stringResource(R.string.contact_message),
                    onClick = onMessageClick,
                    modifier = Modifier.weight(1f)
                )

                ContactActionButton(
                    icon = Icons.Outlined.Edit,
                    text = stringResource(R.string.contact_edit),
                    onClick = onEditClick,
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Preview(name = "Contato - Claro", showBackground = true)
@Composable
private fun ContactCardLightPreview() {
    SafeBusTheme(darkTheme = false) {
        ContactCard(
            contact = Contact(
                name = "Maria Silva",
                phone = "+5584999999999",
                relationship = "Mãe"
            ),
            onCallClick = {},
            onMessageClick = {},
            onEditClick = {},
            modifier = Modifier.padding(16.dp)
        )
    }
}

@Preview(name = "Contato - Escuro", showBackground = true)
@Composable
private fun ContactCardDarkPreview() {
    SafeBusTheme(darkTheme = true) {
        ContactCard(
            contact = Contact(
                name = "João Souza",
                phone = "+5584999999999",
                relationship = "Amigo"
            ),
            onCallClick = {},
            onMessageClick = {},
            onEditClick = {},
            modifier = Modifier.padding(16.dp)
        )
    }
}
