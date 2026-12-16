package br.com.denisecastro.safebus.feature.notifications.cards

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import br.com.denisecastro.safebus.R
import br.com.denisecastro.safebus.ui.components.buttons.primary.PrimaryButton
import br.com.denisecastro.safebus.ui.components.cards.StandardCard
import br.com.denisecastro.safebus.ui.theme.SafeBusTheme
import br.com.denisecastro.safebus.ui.theme.SmsGrantedBackgroundDark
import br.com.denisecastro.safebus.ui.theme.SmsGrantedBackgroundLight
import br.com.denisecastro.safebus.ui.theme.SmsGrantedContentDark
import br.com.denisecastro.safebus.ui.theme.SmsGrantedContentLight
import br.com.denisecastro.safebus.ui.theme.SmsGrantedStatusDark
import br.com.denisecastro.safebus.ui.theme.SmsGrantedStatusLight
import br.com.denisecastro.safebus.ui.theme.SmsPendingBackgroundDark
import br.com.denisecastro.safebus.ui.theme.SmsPendingBackgroundLight
import br.com.denisecastro.safebus.ui.theme.SmsUnsupportedBackgroundDark
import br.com.denisecastro.safebus.ui.theme.SmsUnsupportedBackgroundLight

@Composable
fun SmsPermissionCard(
    isGranted: Boolean,
    isSupported: Boolean,
    onRequestPermission: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isDarkTheme =
        MaterialTheme.colorScheme.background.luminance() < 0.5f

    val illustration = when {
        !isSupported -> R.drawable.sms_permission_unsupported
        isGranted -> R.drawable.sms_permission_granted
        else -> R.drawable.sms_permission_pending
    }

    val containerColor = when {
        !isSupported -> {
            if (isDarkTheme) SmsUnsupportedBackgroundDark
            else SmsUnsupportedBackgroundLight
        }

        isGranted -> {
            if (isDarkTheme) SmsGrantedBackgroundDark
            else SmsGrantedBackgroundLight
        }

        else -> {
            if (isDarkTheme) SmsPendingBackgroundDark
            else SmsPendingBackgroundLight
        }
    }

    StandardCard(
        modifier = modifier.fillMaxWidth(),
        contentPadding = PaddingValues(16.dp),
        containerColor = containerColor
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Image(
                painter = painterResource(illustration),
                contentDescription = null,
                modifier = Modifier.size(88.dp),
                contentScale = ContentScale.Fit
            )

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = stringResource(
                        R.string.sms_permission_title
                    ),
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onSurface
                )

                when {
                    !isSupported -> {
                        Text(
                            text = stringResource(
                                R.string.sms_not_supported
                            ),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    isGranted -> {
                        val statusColor = if (isDarkTheme) {
                            SmsGrantedStatusDark
                        } else {
                            SmsGrantedStatusLight
                        }

                        val contentColor = if (isDarkTheme) {
                            SmsGrantedContentDark
                        } else {
                            SmsGrantedContentLight
                        }

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(
                                    color = statusColor,
                                    shape = RoundedCornerShape(12.dp)
                                )
                                .padding(
                                    horizontal = 10.dp,
                                    vertical = 10.dp
                                ),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.CheckCircle,
                                contentDescription = null,
                                tint = contentColor,
                                modifier = Modifier.size(20.dp)
                            )

                            Text(
                                text = stringResource(
                                    R.string.sms_permission_enabled
                                ),
                                style = MaterialTheme.typography.labelLarge,
                                color = contentColor,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }

                    else -> {
                        Text(
                            text = stringResource(
                                R.string.sms_permission_description
                            ),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )

                        PrimaryButton(
                            text = stringResource(
                                R.string.sms_permission_enable
                            ),
                            onClick = onRequestPermission,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }
        }
    }
}

@Preview(
    name = "Permissão pendente - Claro",
    showBackground = true
)
@Composable
private fun SmsPermissionPendingLightPreview() {
    SafeBusTheme(darkTheme = false) {
        SmsPermissionCard(
            isGranted = false,
            isSupported = true,
            onRequestPermission = {},
            modifier = Modifier.padding(16.dp)
        )
    }
}

@Preview(
    name = "Permissão pendente - Escuro",
    showBackground = true
)
@Composable
private fun SmsPermissionPendingDarkPreview() {
    SafeBusTheme(darkTheme = true) {
        SmsPermissionCard(
            isGranted = false,
            isSupported = true,
            onRequestPermission = {},
            modifier = Modifier.padding(16.dp)
        )
    }
}

@Preview(
    name = "Permissão concedida - Claro",
    showBackground = true
)
@Composable
private fun SmsPermissionGrantedLightPreview() {
    SafeBusTheme(darkTheme = false) {
        SmsPermissionCard(
            isGranted = true,
            isSupported = true,
            onRequestPermission = {},
            modifier = Modifier.padding(16.dp)
        )
    }
}

@Preview(
    name = "Permissão concedida - Escuro",
    showBackground = true
)
@Composable
private fun SmsPermissionGrantedDarkPreview() {
    SafeBusTheme(darkTheme = true) {
        SmsPermissionCard(
            isGranted = true,
            isSupported = true,
            onRequestPermission = {},
            modifier = Modifier.padding(16.dp)
        )
    }
}

@Preview(
    name = "SMS indisponível - Claro",
    showBackground = true
)
@Composable
private fun SmsPermissionUnsupportedLightPreview() {
    SafeBusTheme(darkTheme = false) {
        SmsPermissionCard(
            isGranted = false,
            isSupported = false,
            onRequestPermission = {},
            modifier = Modifier.padding(16.dp)
        )
    }
}

@Preview(
    name = "SMS indisponível - Escuro",
    showBackground = true
)
@Composable
private fun SmsPermissionUnsupportedDarkPreview() {
    SafeBusTheme(darkTheme = true) {
        SmsPermissionCard(
            isGranted = false,
            isSupported = false,
            onRequestPermission = {},
            modifier = Modifier.padding(16.dp)
        )
    }
}
