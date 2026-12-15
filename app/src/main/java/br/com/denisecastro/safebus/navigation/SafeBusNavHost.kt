package br.com.denisecastro.safebus.navigation

import android.content.ActivityNotFoundException
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.compose.LifecycleResumeEffect
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import br.com.denisecastro.safebus.R
import br.com.denisecastro.safebus.feature.contacts.screens.AddContactScreen
import br.com.denisecastro.safebus.feature.contacts.screens.ContactsScreen
import br.com.denisecastro.safebus.feature.dangeralert.alertreview.route.AlertReviewRoute
import br.com.denisecastro.safebus.feature.dangeralert.alertsuccess.screens.AlertSuccessScreen
import br.com.denisecastro.safebus.feature.dangeralert.data.model.AlertHistoryItem
import br.com.denisecastro.safebus.feature.dangeralert.data.model.EmergencyAlertSendState
import br.com.denisecastro.safebus.feature.dangeralert.history.details.screens.AlertDetailsScreen
import br.com.denisecastro.safebus.feature.dangeralert.history.route.AlertHistoryRoute
import br.com.denisecastro.safebus.feature.dangeralert.location.route.AlertLocationRoute
import br.com.denisecastro.safebus.feature.dangeralert.route.DangerAlertRoute
import br.com.denisecastro.safebus.feature.dangeralert.viewmodel.EmergencyAlertViewModel
import br.com.denisecastro.safebus.feature.harassmentalert.screens.HarassmentAlertScreen
import br.com.denisecastro.safebus.feature.home.route.HomeRoute
import br.com.denisecastro.safebus.feature.login.route.LoginRoute
import br.com.denisecastro.safebus.feature.map.screens.MapScreen
import br.com.denisecastro.safebus.feature.more.screens.MoreScreen
import br.com.denisecastro.safebus.feature.profile.components.dialog.LogoutConfirmationDialog
import br.com.denisecastro.safebus.feature.profile.route.ProfileRoute
import br.com.denisecastro.safebus.feature.profile.screens.PersonalDataScreen
import br.com.denisecastro.safebus.feature.profile.viewmodel.ProfileViewModel
import br.com.denisecastro.safebus.feature.register.route.RegisterRoute
import br.com.denisecastro.safebus.feature.security.screens.SecurityScreen
import br.com.denisecastro.safebus.feature.welcome.screen.WelcomeScreen
import br.com.denisecastro.safebus.ui.components.navigation.MainScreenScaffold
import br.com.denisecastro.safebus.ui.components.navigation.SafeBusBottomDestination
import com.google.firebase.auth.FirebaseAuth
import br.com.denisecastro.safebus.feature.notifications.screens.NotificationsScreen
import androidx.navigation.NavType
import androidx.navigation.navArgument

@Composable
fun SafeBusNavHost(
    navController: NavHostController = rememberNavController()
) {
    val startDestination = remember {
        if (FirebaseAuth.getInstance().currentUser != null) {
            SafeBusDestination.Home.route
        } else {
            SafeBusDestination.Welcome.route
        }
    }

    var showLogoutDialog by remember {
        mutableStateOf(false)
    }

    val emergencyAlertViewModel: EmergencyAlertViewModel = viewModel()

    var selectedAlert by remember {
        mutableStateOf<AlertHistoryItem?>(null)
    }

    val context = LocalContext.current

    NavHost(
        navController = navController,
        startDestination = startDestination
    ) {
        composable(SafeBusDestination.Welcome.route) {
            WelcomeScreen(
                onLoginClick = {
                    navController.navigate(SafeBusDestination.Login.route)
                },
                onRegisterClick = {
                    navController.navigate(SafeBusDestination.Register.route)
                }
            )
        }

        composable(SafeBusDestination.Login.route) {
            LoginRoute(
                onBackClick = {
                    navController.popBackStack()
                },
                onLoginClick = {
                    navController.navigate(SafeBusDestination.Home.route) {
                        popUpTo(SafeBusDestination.Welcome.route) {
                            inclusive = true
                        }
                        launchSingleTop = true
                    }
                },
                onRegisterClick = {
                    navController.navigate(SafeBusDestination.Register.route) {
                        popUpTo(SafeBusDestination.Login.route) {
                            inclusive = true
                        }
                        launchSingleTop = true
                    }
                }
            )
        }

        composable(SafeBusDestination.Register.route) {
            RegisterRoute(
                onBackClick = {
                    navController.popBackStack()
                },
                onRegisterClick = {
                    navController.navigate(SafeBusDestination.Home.route) {
                        popUpTo(SafeBusDestination.Welcome.route) {
                            inclusive = true
                        }
                        launchSingleTop = true
                    }
                },
                onLoginClick = {
                    navController.navigate(SafeBusDestination.Login.route) {
                        popUpTo(SafeBusDestination.Register.route) {
                            inclusive = true
                        }
                        launchSingleTop = true
                    }
                }
            )
        }

        composable(SafeBusDestination.Home.route) {
            MainScreenScaffold(
                selectedDestination = SafeBusBottomDestination.HOME,
                onDestinationClick = { destination ->
                    when (destination) {
                        SafeBusBottomDestination.HOME -> Unit

                        SafeBusBottomDestination.MAP -> {
                            navController.navigate(SafeBusDestination.Map.route) {
                                launchSingleTop = true
                            }
                        }

                        SafeBusBottomDestination.PROFILE -> {
                            navController.navigate(
                                SafeBusDestination.Profile.route
                            ) {
                                launchSingleTop = true
                            }
                        }

                        SafeBusBottomDestination.MORE -> {
                            navController.navigate(SafeBusDestination.More.route) {
                                launchSingleTop = true
                            }
                        }
                    }
                }
            ) { innerPadding ->
                HomeRoute(
                    modifier = Modifier.padding(innerPadding),
                    onNotificationsClick = {},
                    onProfileClick = {
                        navController.navigate(
                            SafeBusDestination.Profile.route
                        ) {
                            launchSingleTop = true
                        }
                    },
                    onTransportClick = {},
                    onDangerAlertClick = {
                        emergencyAlertViewModel.setAlertType("DANGER")

                        navController.navigate(
                            SafeBusDestination.DangerAlert.route
                        ) {
                            launchSingleTop = true
                        }
                    },
                    onHarassmentAlertClick = {
                        emergencyAlertViewModel.setAlertType("HARASSMENT")

                        navController.navigate(
                            SafeBusDestination.HarassmentAlert.route
                        ) {
                            launchSingleTop = true
                        }
                    },
                    onLogoutClick = {
                        showLogoutDialog = true
                    },
                    onSafetyTipsClick = {}
                )
            }
        }

        composable(SafeBusDestination.DangerAlert.route) {
            DangerAlertRoute(
                onBackClick = {
                    navController.popBackStack()
                },
                onConfirmClick = {
                    navController.navigate(
                        SafeBusDestination.AlertLocation.route
                    ) {
                        launchSingleTop = true
                    }
                }
            )
        }

        composable(SafeBusDestination.HarassmentAlert.route) {
            HarassmentAlertScreen(
                onBackClick = {
                    navController.popBackStack()
                },
                onConfirmClick = {
                    navController.navigate(
                        SafeBusDestination.AlertLocation.route
                    ) {
                        launchSingleTop = true
                    }
                }
            )
        }

        composable(SafeBusDestination.AlertLocation.route) {
            AlertLocationRoute(
                onBackClick = {
                    navController.popBackStack()
                },
                onContinueClick = { location ->
                    emergencyAlertViewModel.setLocation(location)

                    navController.navigate(
                        SafeBusDestination.AlertReview.route
                    ) {
                        launchSingleTop = true
                    }
                }
            )
        }

        composable(SafeBusDestination.AlertReview.route) {
            AlertReviewRoute(
                viewModel = emergencyAlertViewModel,
                onBackClick = {
                    navController.popBackStack()
                },
                onSuccess = {
                    navController.navigate(
                        SafeBusDestination.AlertSuccess.route
                    ) {
                        launchSingleTop = true
                    }
                }
            )
        }

        composable(SafeBusDestination.AlertSuccess.route) {
            val sendState by emergencyAlertViewModel.sendState.collectAsState()

            val success = sendState as? EmergencyAlertSendState.Success

            if (success != null) {
                AlertSuccessScreen(
                    alertId = success.alertId,
                    onHomeClick = {
                        emergencyAlertViewModel.clearLocation()

                        navController.navigate(
                            SafeBusDestination.Home.route
                        ) {
                            popUpTo(SafeBusDestination.Home.route) {
                                inclusive = false
                            }
                            launchSingleTop = true
                        }
                    }
                )
            }
        }

        composable(SafeBusDestination.Profile.route) {
            MainScreenScaffold(
                selectedDestination = SafeBusBottomDestination.PROFILE,
                onDestinationClick = { destination ->
                    when (destination) {
                        SafeBusBottomDestination.HOME -> {
                            navController.popBackStack(
                                SafeBusDestination.Home.route,
                                false
                            )
                        }

                        SafeBusBottomDestination.MAP -> {
                            navController.navigate(SafeBusDestination.Map.route) {
                                launchSingleTop = true
                            }
                        }

                        SafeBusBottomDestination.PROFILE -> Unit

                        SafeBusBottomDestination.MORE -> {
                            navController.navigate(SafeBusDestination.More.route) {
                                launchSingleTop = true
                            }
                        }
                    }
                }
            ) { innerPadding ->
                ProfileRoute(
                    modifier = Modifier.padding(innerPadding),
                    onPersonalDataClick = {
                        navController.navigate(
                            SafeBusDestination.PersonalData.route
                        )
                    },
                    onSecurityClick = {
                        navController.navigate(
                            SafeBusDestination.Security.route
                        ) {
                            launchSingleTop = true
                        }
                    },
                    onNotificationsClick = {
                        navController.navigate(
                            SafeBusDestination.Notifications.route
                        ) {
                            launchSingleTop = true
                        }
                    }
                )
            }
        }

        composable(SafeBusDestination.PersonalData.route) {
            val profileViewModel: ProfileViewModel = viewModel()
            val uiState by profileViewModel.uiState.collectAsState()

            PersonalDataScreen(
                uiState = uiState,
                onBackClick = {
                    navController.popBackStack()
                },
                onSaveName = profileViewModel::updateName,
                onClearNameUpdateResult = profileViewModel::clearNameUpdateResult,
                onPhotoSelected = profileViewModel::updatePhoto
            )
        }

        composable(SafeBusDestination.Security.route) {
            val user = FirebaseAuth.getInstance().currentUser

            val providerIds = user?.providerData
                ?.map { it.providerId }
                .orEmpty()

            val authenticationMethod = when {
                "google.com" in providerIds -> {
                    stringResource(R.string.security_google)
                }

                "password" in providerIds -> {
                    stringResource(R.string.security_email_password)
                }

                else -> {
                    stringResource(R.string.security_unknown)
                }
            }

            var isEmailVerified by remember(user?.uid) {
                mutableStateOf(user?.isEmailVerified == true)
            }

            LifecycleResumeEffect(user?.uid) {
                user?.reload()
                    ?.addOnSuccessListener {
                        isEmailVerified = user.isEmailVerified
                    }

                onPauseOrDispose { }
            }

            SecurityScreen(
                authenticationMethod = authenticationMethod,
                canResetPassword = "password" in providerIds,
                isEmailVerified = isEmailVerified,
                onBackClick = {
                    navController.popBackStack()
                },
                onResetPasswordClick = {
                    val email = user?.email

                    if (!email.isNullOrBlank()) {
                        FirebaseAuth.getInstance()
                            .sendPasswordResetEmail(email)
                            .addOnCompleteListener { task ->
                                val messageRes = if (task.isSuccessful) {
                                    R.string.security_reset_password_success
                                } else {
                                    R.string.security_reset_password_error
                                }

                                Toast.makeText(
                                    context,
                                    messageRes,
                                    Toast.LENGTH_LONG
                                ).show()
                            }
                    }
                },
                onVerifyEmailClick = {
                    user?.sendEmailVerification()
                        ?.addOnCompleteListener { task ->
                            Toast.makeText(
                                context,
                                if (task.isSuccessful) {
                                    R.string.security_verify_email_success
                                } else {
                                    R.string.security_verify_email_error
                                },
                                Toast.LENGTH_LONG
                            ).show()
                        }
                }
            )
        }
        composable(SafeBusDestination.Notifications.route) {
            NotificationsScreen(
                onBackClick = {
                    navController.popBackStack()
                }
            )
        }

        composable(SafeBusDestination.More.route) {
            MainScreenScaffold(
                selectedDestination = SafeBusBottomDestination.MORE,
                onDestinationClick = { destination ->
                    when (destination) {
                        SafeBusBottomDestination.HOME -> {
                            navController.navigate(SafeBusDestination.Home.route) {
                                launchSingleTop = true
                            }
                        }

                        SafeBusBottomDestination.MAP -> {
                            navController.navigate(SafeBusDestination.Map.route) {
                                launchSingleTop = true
                            }
                        }

                        SafeBusBottomDestination.PROFILE -> {
                            navController.navigate(SafeBusDestination.Profile.route) {
                                launchSingleTop = true
                            }
                        }

                        SafeBusBottomDestination.MORE -> Unit
                    }
                }
            ) { innerPadding ->
                MoreScreen(
                    modifier = Modifier.padding(innerPadding),
                    onAlertHistoryClick = {
                        navController.navigate(SafeBusDestination.AlertHistory.route) {
                            launchSingleTop = true
                        }
                    },
                    onConversationsClick = {},
                    onContactsClick = {
                        navController.navigate(SafeBusDestination.Contacts.route) {
                            launchSingleTop = true
                        }
                    }
                )
            }
        }

        composable(
            route = SafeBusDestination.EditContact.route,
            arguments = listOf(
                navArgument("contactId") {
                    type = NavType.StringType
                }
            )
        ) { backStackEntry ->

            val contactId = requireNotNull(
                backStackEntry.arguments?.getString("contactId")
            )

            AddContactScreen(
                contactId = contactId,
                onBackClick = {
                    navController.popBackStack()
                },
                onSaveSuccess = {
                    navController.popBackStack()
                }
            )
        }

        composable(SafeBusDestination.Contacts.route) {
            MainScreenScaffold(
                selectedDestination = SafeBusBottomDestination.MORE,
                onDestinationClick = { destination ->
                    when (destination) {
                        SafeBusBottomDestination.HOME -> {
                            navController.navigate(
                                SafeBusDestination.Home.route
                            ) {
                                launchSingleTop = true
                            }
                        }

                        SafeBusBottomDestination.MAP -> {
                            navController.navigate(
                                SafeBusDestination.Map.route
                            ) {
                                launchSingleTop = true
                            }
                        }

                        SafeBusBottomDestination.PROFILE -> {
                            navController.navigate(
                                SafeBusDestination.Profile.route
                            ) {
                                launchSingleTop = true
                            }
                        }

                        SafeBusBottomDestination.MORE -> {
                            navController.navigate(
                                SafeBusDestination.More.route
                            ) {
                                launchSingleTop = true
                            }
                        }
                    }
                }
            ) { innerPadding ->
                ContactsScreen(
                    modifier = Modifier.padding(innerPadding),
                    onAddContactClick = {
                        navController.navigate(
                            SafeBusDestination.AddContact.route
                        ) {
                            launchSingleTop = true
                        }
                    },
                    onEditContactClick = { contact ->
                        navController.navigate(
                            SafeBusDestination.EditContact.createRoute(
                                contact.id
                            )
                        ) {
                            launchSingleTop = true
                        }
                    }
                )
            }
        }

        composable(SafeBusDestination.AddContact.route) {
            MainScreenScaffold(
                selectedDestination = SafeBusBottomDestination.MORE,
                onDestinationClick = { destination ->
                    when (destination) {
                        SafeBusBottomDestination.HOME -> {
                            navController.navigate(SafeBusDestination.Home.route) {
                                launchSingleTop = true
                            }
                        }

                        SafeBusBottomDestination.MAP -> {
                            navController.navigate(SafeBusDestination.Map.route) {
                                launchSingleTop = true
                            }
                        }

                        SafeBusBottomDestination.PROFILE -> {
                            navController.navigate(SafeBusDestination.Profile.route) {
                                launchSingleTop = true
                            }
                        }

                        SafeBusBottomDestination.MORE -> {
                            navController.navigate(SafeBusDestination.More.route) {
                                launchSingleTop = true
                            }
                        }
                    }
                }
            ) { innerPadding ->
                AddContactScreen(
                    modifier = Modifier.padding(innerPadding),
                    onBackClick = {
                        navController.popBackStack()
                    },
                    onSaveSuccess = {
                        navController.popBackStack()
                    }
                )
            }
        }

        composable(SafeBusDestination.AlertHistory.route) {
            AlertHistoryRoute(
                onBackClick = {
                    navController.popBackStack()
                },
                onAlertClick = { alert ->
                    selectedAlert = alert

                    navController.navigate(
                        SafeBusDestination.AlertDetails.route
                    ) {
                        launchSingleTop = true
                    }
                }
            )
        }

        composable(SafeBusDestination.AlertDetails.route) {
            selectedAlert?.let { alert ->
                AlertDetailsScreen(
                    alert = alert,
                    onBackClick = {
                        navController.popBackStack()
                    },
                    onMapClick = {
                        val uri = Uri.parse(
                            "geo:0,0?q=${alert.latitude},${alert.longitude}"
                        )

                        val intent = Intent(Intent.ACTION_VIEW, uri)

                        try {
                            context.startActivity(intent)
                        } catch (e: ActivityNotFoundException) {
                            Toast.makeText(
                                context,
                                R.string.map_app_not_found,
                                Toast.LENGTH_SHORT
                            ).show()
                        }
                    }
                )
            }
        }

        composable(SafeBusDestination.Map.route) {
            MainScreenScaffold(
                selectedDestination = SafeBusBottomDestination.MAP,
                onDestinationClick = { destination ->
                    when (destination) {
                        SafeBusBottomDestination.HOME -> {
                            navController.navigate(SafeBusDestination.Home.route) {
                                launchSingleTop = true
                            }
                        }

                        SafeBusBottomDestination.MAP -> Unit

                        SafeBusBottomDestination.PROFILE -> {
                            navController.navigate(SafeBusDestination.Profile.route) {
                                launchSingleTop = true
                            }
                        }

                        SafeBusBottomDestination.MORE -> {
                            navController.navigate(SafeBusDestination.More.route) {
                                launchSingleTop = true
                            }
                        }
                    }
                }
            ) { innerPadding ->
                MapScreen(
                    modifier = Modifier.padding(innerPadding)
                )
            }
        }
    }

    if (showLogoutDialog) {
        LogoutConfirmationDialog(
            onDismiss = {
                showLogoutDialog = false
            },
            onConfirm = {
                showLogoutDialog = false

                FirebaseAuth.getInstance().signOut()

                navController.navigate(
                    SafeBusDestination.Welcome.route
                ) {
                    popUpTo(navController.graph.id) {
                        inclusive = true
                    }
                    launchSingleTop = true
                }
            }
        )
    }
}
