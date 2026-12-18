package br.com.denisecastro.safebus.feature.contacts.components.form

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Call
import androidx.compose.material.icons.outlined.PeopleOutline
import androidx.compose.material.icons.outlined.PersonOutline
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import br.com.denisecastro.safebus.R
import br.com.denisecastro.safebus.feature.utils.PhoneNumberUtils
import br.com.denisecastro.safebus.feature.utils.PhoneVisualTransformation
import br.com.denisecastro.safebus.feature.welcome.components.fields.StandardTextField
import br.com.denisecastro.safebus.ui.theme.SafeBusTheme

@Composable
fun ContactForm(
    name: String,
    onNameChange: (String) -> Unit,
    phone: String,
    onPhoneChange: (String) -> Unit,
    relationship: String,
    onRelationshipChange: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val isPhoneError = phone.isNotBlank() &&
            !PhoneNumberUtils.isValid(phone)

    val phoneDigits = phone.filter { it in '0'..'9' }

    val nationalPhone = if (
        phoneDigits.length == 13 &&
        phoneDigits.startsWith("55")
    ) {
        phoneDigits.drop(2)
    } else {
        phoneDigits
    }

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        StandardTextField(
            value = name,
            onValueChange = onNameChange,
            label = stringResource(R.string.contact_name),
            modifier = Modifier.heightIn(min = 64.dp),
            leadingIcon = {
                Icon(
                    imageVector = Icons.Outlined.PersonOutline,
                    contentDescription = null
                )
            }
        )


        StandardTextField(
            value = nationalPhone,
            onValueChange = { value ->
                val digits = value.filter { it in '0'..'9' }

                if (digits.length <= 11) {
                    onPhoneChange(digits)
                }
            },
            label = stringResource(R.string.contact_phone),
            modifier = Modifier.heightIn(min = 64.dp),
            keyboardType = KeyboardType.Phone,
            isError = isPhoneError,
            errorMessage = stringResource(
                R.string.contact_phone_invalid
            ),
            helperText = stringResource(
                R.string.contact_phone_hint
            ),
            visualTransformation = PhoneVisualTransformation(),
            leadingIcon = {
                Icon(
                    imageVector = Icons.Outlined.Call,
                    contentDescription = null
                )
            }
        )

        StandardTextField(
            value = relationship,
            onValueChange = onRelationshipChange,
            label = stringResource(R.string.contact_relationship),
            modifier = Modifier.heightIn(min = 64.dp),
            leadingIcon = {
                Icon(
                    imageVector = Icons.Outlined.PeopleOutline,
                    contentDescription = null
                )
            }
        )
    }
}

@Preview(name = "Formulário - Claro", showBackground = true)
@Composable
private fun ContactFormLightPreview() {
    SafeBusTheme(darkTheme = false) {
        Surface(color = MaterialTheme.colorScheme.background) {
            ContactForm(
                name = "",
                onNameChange = {},
                phone = "",
                onPhoneChange = {},
                relationship = "",
                onRelationshipChange = {},
                modifier = Modifier.padding(16.dp)
            )
        }
    }
}

@Preview(name = "Formulário - Escuro", showBackground = true)
@Composable
private fun ContactFormDarkPreview() {
    SafeBusTheme(darkTheme = true) {
        Surface(color = MaterialTheme.colorScheme.background) {
            ContactForm(
                name = "Maria Silva",
                onNameChange = {},
                phone = "(84) 99999-9999",
                onPhoneChange = {},
                relationship = "Mãe",
                onRelationshipChange = {},
                modifier = Modifier.padding(16.dp)
            )
        }
    }
}
