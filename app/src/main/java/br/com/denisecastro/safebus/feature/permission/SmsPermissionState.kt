package br.com.denisecastro.safebus.feature.permission

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.telephony.TelephonyManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.ContextCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner

data class SmsPermissionState(
    val isGranted: Boolean,
    val isSupported: Boolean,
    val requestPermission: () -> Unit
)

fun hasSmsPermission(context: Context): Boolean {
    return ContextCompat.checkSelfPermission(
        context,
        Manifest.permission.SEND_SMS
    ) == PackageManager.PERMISSION_GRANTED
}

fun isSmsSupported(context: Context): Boolean {
    val telephonyManager = context.getSystemService(
        TelephonyManager::class.java
    )

    return telephonyManager?.isSmsCapable == true
}

@Composable
fun rememberSmsPermissionState(): SmsPermissionState {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current

    val isSupported = remember(context) {
        isSmsSupported(context)
    }

    var isGranted by remember(context) {
        mutableStateOf(hasSmsPermission(context))
    }

    val launcher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        isGranted = granted
    }

    DisposableEffect(lifecycleOwner, context) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                isGranted = hasSmsPermission(context)
            }
        }

        lifecycleOwner.lifecycle.addObserver(observer)

        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
        }
    }

    return SmsPermissionState(
        isGranted = isGranted,
        isSupported = isSupported,
        requestPermission = {
            if (isSupported && !hasSmsPermission(context)) {
                launcher.launch(Manifest.permission.SEND_SMS)
            }
        }
    )
}


