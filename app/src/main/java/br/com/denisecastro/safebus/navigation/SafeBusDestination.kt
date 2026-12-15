package br.com.denisecastro.safebus.navigation

sealed class SafeBusDestination(
    val route: String
) {
    data object Welcome : SafeBusDestination("welcome")
    data object Login : SafeBusDestination("login")
    data object Register : SafeBusDestination("register")
    data object Home : SafeBusDestination("home")
    data object Profile : SafeBusDestination("profile")
    data object DangerAlert : SafeBusDestination("danger_alert")
    data object HarassmentAlert : SafeBusDestination("harassment_alert")
    data object AlertLocation : SafeBusDestination("alert_location")
    data object AlertReview : SafeBusDestination("alert_review")
    data object AlertSuccess : SafeBusDestination("alert_success")
    data object More : SafeBusDestination("more")
    data object AlertHistory : SafeBusDestination("alert_history")
    data object AlertDetails : SafeBusDestination("alert_details")
    data object Map : SafeBusDestination("map")
    data object PersonalData : SafeBusDestination("personal_data")
    data object Security : SafeBusDestination("security")
    data object Notifications : SafeBusDestination("notifications")
    data object Contacts : SafeBusDestination("contacts")
    data object AddContact : SafeBusDestination("add_contact")

    data object EditContact :
        SafeBusDestination("edit_contact/{contactId}") {

        fun createRoute(contactId: String): String {
            return "edit_contact/${android.net.Uri.encode(contactId)}"
        }
    }
}
