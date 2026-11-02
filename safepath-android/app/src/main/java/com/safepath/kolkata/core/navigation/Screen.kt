package com.safepath.kolkata.core.navigation

sealed class Screen(val route: String) {
    // Module 1: Authentication
    data object Splash : Screen("splash")
    data object Onboarding : Screen("onboarding")
    data object Welcome : Screen("welcome")
    data object Register : Screen("register")
    data object Login : Screen("login")
    data object PinCreate : Screen("pin_create")
    data object PinConfirm : Screen("pin_confirm/{pin}") {
        fun createRoute(pin: String) = "pin_confirm/$pin"
    }
    data object PinUnlock : Screen("pin_unlock")
    data object ForgotPin : Screen("forgot_pin")
    data object BiometricUnlock : Screen("biometric_unlock")
    data object ProfileSetup : Screen("profile_setup")

    // Module 2: Main Bottom Nav Tabs
    data object Home : Screen("home")
    data object Explore : Screen("explore")
    data object Reports : Screen("reports")
    data object History : Screen("history")
    data object Profile : Screen("profile")

    // Module 3 & 4: Location & Route Search
    data object SearchRoute : Screen("search_route")
    data object MapPicker : Screen("map_picker/{target}") {
        fun createRoute(target: String) = "map_picker/$target"
    }

    // Module 5 & 6: Route Selection & Active Navigation
    data object RouteSelection : Screen("route_selection")
    data object ActiveNavigation : Screen("active_navigation/{routeId}") {
        fun createRoute(routeId: String) = "active_navigation/$routeId"
    }

    // Module 7: SOS & Emergency Services
    data object SosMain : Screen("sos_main")
    data object SosCountdown : Screen("sos_countdown")
    data object SosStatus : Screen("sos_status/{sosId}") {
        fun createRoute(sosId: String) = "sos_status/$sosId"
    }
    data object EmergencyServices : Screen("emergency_services")
    data object LiveSharing : Screen("live_sharing")

    // Module 8: Emergency Contacts
    data object EmergencyContacts : Screen("emergency_contacts")
    data object AddContact : Screen("add_contact")

    // Module 9: Community Reporting
    data object CreateReport : Screen("create_report")
    data object ReportDetails : Screen("report_details/{reportId}") {
        fun createRoute(reportId: String) = "report_details/$reportId"
    }

    // Module 10: Saved Places & History
    data object SavedPlaces : Screen("saved_places")
    data object AddSavedPlace : Screen("add_saved_place")
    data object TripDetails : Screen("trip_details/{tripId}") {
        fun createRoute(tripId: String) = "trip_details/$tripId"
    }

    // Module 11: Safety Dashboard
    data object SafetyDashboard : Screen("safety_dashboard")

    // Module 12: Settings & Profile
    data object EditProfile : Screen("edit_profile")
    data object Settings : Screen("settings")
    data object ChangePin : Screen("change_pin")
}
