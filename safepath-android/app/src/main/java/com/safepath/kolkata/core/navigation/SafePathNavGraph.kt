package com.safepath.kolkata.core.navigation

import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.*
import androidx.navigation.navArgument
import com.safepath.kolkata.core.designsystem.*
import com.safepath.kolkata.feature.auth.*
import com.safepath.kolkata.feature.contacts.AddContactScreen
import com.safepath.kolkata.feature.contacts.EmergencyContactsScreen
import com.safepath.kolkata.feature.emergency.*
import com.safepath.kolkata.feature.history.HistoryScreen
import com.safepath.kolkata.feature.home.HomeScreen
import com.safepath.kolkata.feature.map.MapScreen
import com.safepath.kolkata.feature.navigation.ActiveNavigationScreen
import com.safepath.kolkata.feature.onboarding.OnboardingScreen
import com.safepath.kolkata.feature.profile.EditProfileScreen
import com.safepath.kolkata.feature.profile.ProfileScreen
import com.safepath.kolkata.feature.profile.ProfileViewModel
import com.safepath.kolkata.feature.reports.*
import com.safepath.kolkata.feature.route.RouteSelectionScreen
import com.safepath.kolkata.feature.safety.SafetyDashboardScreen
import com.safepath.kolkata.feature.savedplaces.SavedPlacesScreen
import com.safepath.kolkata.feature.search.SearchRouteScreen
import com.safepath.kolkata.feature.settings.SettingsScreen

data class BottomNavItem(
    val route: String,
    val title: String,
    val icon: ImageVector
)

val bottomNavItems = listOf(
    BottomNavItem(Screen.Home.route, "Home", Icons.Default.Home),
    BottomNavItem(Screen.Explore.route, "Explore", Icons.Default.Explore),
    BottomNavItem(Screen.Reports.route, "Reports", Icons.Default.Campaign),
    BottomNavItem(Screen.History.route, "History", Icons.Default.History),
    BottomNavItem(Screen.Profile.route, "Profile", Icons.Default.Person)
)

@Composable
fun SafePathMainApp(
    navController: NavHostController = rememberNavController()
) {
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    val showBottomBar = currentRoute in bottomNavItems.map { it.route }

    Scaffold(
        containerColor = PrimaryBackground,
        bottomBar = {
            if (showBottomBar) {
                NavigationBar(
                    containerColor = SecondaryBackground,
                    contentColor = PrimaryText,
                    tonalElevation = 8.dp,
                    modifier = Modifier.border(androidx.compose.foundation.BorderStroke(1.dp, BorderColor))
                ) {
                    bottomNavItems.forEach { item ->
                        val isSelected = currentRoute == item.route
                        NavigationBarItem(
                            selected = isSelected,
                            onClick = {
                                navController.navigate(item.route) {
                                    popUpTo(navController.graph.findStartDestination().id) {
                                        saveState = true
                                    }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            },
                            icon = {
                                Icon(
                                    imageVector = item.icon,
                                    contentDescription = item.title,
                                    tint = if (isSelected) PrimaryRed else SecondaryText
                                )
                            },
                            label = {
                                Text(
                                    text = item.title,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (isSelected) PrimaryRed else SecondaryText
                                )
                            },
                            colors = NavigationBarItemDefaults.colors(
                                indicatorColor = DarkBurgundy
                            )
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = Screen.Splash.route,
            modifier = Modifier.padding(innerPadding)
        ) {
            // AUTH FLOW
            composable(Screen.Splash.route) {
                SplashScreen(
                    onNavigateNext = { route ->
                        navController.navigate(route) {
                            popUpTo(Screen.Splash.route) { inclusive = true }
                        }
                    }
                )
            }

            composable(Screen.Onboarding.route) {
                val authViewModel: AuthViewModel = hiltViewModel()
                OnboardingScreen(
                    onFinishOnboarding = {
                        authViewModel.completeOnboarding()
                        navController.navigate(Screen.Welcome.route) {
                            popUpTo(Screen.Onboarding.route) { inclusive = true }
                        }
                    }
                )
            }

            composable(Screen.Welcome.route) {
                WelcomeScreen(
                    onNavigateToLogin = { navController.navigate(Screen.Login.route) },
                    onNavigateToRegister = { navController.navigate(Screen.Register.route) }
                )
            }

            composable(Screen.Register.route) {
                val authViewModel: AuthViewModel = hiltViewModel()
                RegisterScreen(
                    onNavigateBack = { navController.popBackStack() },
                    onRegisterSuccess = { navController.navigate(Screen.PinCreate.route) },
                    onNavigateToLogin = { navController.navigate(Screen.Login.route) },
                    viewModel = authViewModel
                )
            }

            composable(Screen.Login.route) {
                val authViewModel: AuthViewModel = hiltViewModel()
                LoginScreen(
                    onNavigateBack = { navController.popBackStack() },
                    onLoginSuccess = {
                        navController.navigate(Screen.Home.route) {
                            popUpTo(Screen.Welcome.route) { inclusive = true }
                        }
                    },
                    onNavigateToRegister = { navController.navigate(Screen.Register.route) },
                    onNavigateToForgotPin = { navController.navigate(Screen.ForgotPin.route) },
                    viewModel = authViewModel
                )
            }

            composable(Screen.PinCreate.route) {
                val authViewModel: AuthViewModel = hiltViewModel()
                PinCreateScreen(
                    onPinCreated = { pin ->
                        navController.navigate(Screen.PinConfirm.createRoute(pin))
                    },
                    viewModel = authViewModel
                )
            }

            composable(
                route = Screen.PinConfirm.route,
                arguments = listOf(navArgument("pin") { type = NavType.StringType })
            ) { backStackEntry ->
                val authViewModel: AuthViewModel = hiltViewModel()
                val firstPin = backStackEntry.arguments?.getString("pin") ?: ""
                PinConfirmScreen(
                    firstPin = firstPin,
                    onPinConfirmedSuccess = {
                        navController.navigate(Screen.Home.route) {
                            popUpTo(Screen.Welcome.route) { inclusive = true }
                        }
                    },
                    onNavigateBack = { navController.popBackStack() },
                    viewModel = authViewModel
                )
            }

            composable(Screen.PinUnlock.route) {
                val authViewModel: AuthViewModel = hiltViewModel()
                PinUnlockScreen(
                    onUnlockSuccess = {
                        navController.navigate(Screen.Home.route) {
                            popUpTo(Screen.PinUnlock.route) { inclusive = true }
                        }
                    },
                    onNavigateToForgotPin = { navController.navigate(Screen.ForgotPin.route) },
                    viewModel = authViewModel
                )
            }

            composable(Screen.ForgotPin.route) {
                val authViewModel: AuthViewModel = hiltViewModel()
                ForgotPinScreen(
                    onNavigateBack = { navController.popBackStack() },
                    onRecoverySuccess = {
                        navController.navigate(Screen.PinUnlock.route) {
                            popUpTo(Screen.ForgotPin.route) { inclusive = true }
                        }
                    },
                    viewModel = authViewModel
                )
            }

            // MAIN TABS
            composable(Screen.Home.route) {
                HomeScreen(
                    onNavigateToSearch = { navController.navigate(Screen.SearchRoute.route) },
                    onNavigateToSos = { navController.navigate(Screen.SosMain.route) },
                    onNavigateToContacts = { navController.navigate(Screen.EmergencyContacts.route) },
                    onNavigateToReports = { navController.navigate(Screen.Reports.route) },
                    onNavigateToSafetyDashboard = { navController.navigate(Screen.SafetyDashboard.route) },
                    onNavigateToEmergencyServices = { navController.navigate(Screen.EmergencyServices.route) },
                    onNavigateToProfile = { navController.navigate(Screen.Profile.route) }
                )
            }

            composable(Screen.Explore.route) {
                MapScreen(
                    onNavigateToSearch = { navController.navigate(Screen.SearchRoute.route) },
                    onNavigateToCreateReport = { navController.navigate(Screen.CreateReport.route) }
                )
            }

            composable(Screen.Reports.route) {
                val reportsViewModel: ReportsViewModel = hiltViewModel()
                ReportsScreen(
                    onNavigateToCreateReport = { navController.navigate(Screen.CreateReport.route) },
                    onNavigateToReportDetails = { reportId ->
                        navController.navigate(Screen.ReportDetails.createRoute(reportId))
                    },
                    viewModel = reportsViewModel
                )
            }

            composable(Screen.History.route) {
                HistoryScreen(
                    onSelectRecentRoute = { sLat, sLng, dLat, dLng ->
                        navController.navigate("route_selection_args?sLat=$sLat&sLng=$sLng&dLat=$dLat&dLng=$dLng")
                    }
                )
            }

            composable(Screen.Profile.route) {
                ProfileScreen(
                    onNavigateToEditProfile = { navController.navigate(Screen.EditProfile.route) },
                    onNavigateToSettings = { navController.navigate(Screen.Settings.route) },
                    onNavigateToSavedPlaces = { navController.navigate(Screen.SavedPlaces.route) },
                    onNavigateToContacts = { navController.navigate(Screen.EmergencyContacts.route) },
                    onLoggedOut = {
                        navController.navigate(Screen.Welcome.route) {
                            popUpTo(0) { inclusive = true }
                        }
                    }
                )
            }

            // SEARCH & ROUTE SELECTION
            composable(Screen.SearchRoute.route) {
                SearchRouteScreen(
                    onNavigateBack = { navController.popBackStack() },
                    onNavigateToRouteSelection = { sLat, sLng, dLat, dLng ->
                        navController.navigate("route_selection_args?sLat=$sLat&sLng=$sLng&dLat=$dLat&dLng=$dLng")
                    }
                )
            }

            composable(
                route = "route_selection_args?sLat={sLat}&sLng={sLng}&dLat={dLat}&dLng={dLng}",
                arguments = listOf(
                    navArgument("sLat") { type = NavType.StringType; defaultValue = "22.5726" },
                    navArgument("sLng") { type = NavType.StringType; defaultValue = "88.3639" },
                    navArgument("dLat") { type = NavType.StringType; defaultValue = "22.5804" },
                    navArgument("dLng") { type = NavType.StringType; defaultValue = "88.4378" }
                )
            ) { entry ->
                val sLat = entry.arguments?.getString("sLat")?.toDoubleOrNull() ?: 22.5726
                val sLng = entry.arguments?.getString("sLng")?.toDoubleOrNull() ?: 88.3639
                val dLat = entry.arguments?.getString("dLat")?.toDoubleOrNull() ?: 22.5804
                val dLng = entry.arguments?.getString("dLng")?.toDoubleOrNull() ?: 88.4378

                RouteSelectionScreen(
                    sourceLat = sLat,
                    sourceLng = sLng,
                    destLat = dLat,
                    destLng = dLng,
                    onNavigateBack = { navController.popBackStack() },
                    onStartNavigation = { routeId ->
                        navController.navigate(Screen.ActiveNavigation.createRoute(routeId))
                    }
                )
            }

            composable(
                route = Screen.ActiveNavigation.route,
                arguments = listOf(navArgument("routeId") { type = NavType.StringType })
            ) { entry ->
                val routeId = entry.arguments?.getString("routeId") ?: ""
                ActiveNavigationScreen(
                    routeId = routeId,
                    onExitNavigation = { navController.popBackStack() },
                    onTriggerSos = { navController.navigate(Screen.SosMain.route) }
                )
            }

            // SOS & EMERGENCY
            composable(Screen.SosMain.route) {
                val emergencyViewModel: EmergencyViewModel = hiltViewModel()
                SosMainScreen(
                    onNavigateBack = { navController.popBackStack() },
                    onStartCountdown = { navController.navigate(Screen.SosCountdown.route) },
                    onNavigateToContacts = { navController.navigate(Screen.EmergencyContacts.route) },
                    onNavigateToServices = { navController.navigate(Screen.EmergencyServices.route) },
                    onNavigateToLiveShare = { navController.navigate(Screen.LiveSharing.route) },
                    viewModel = emergencyViewModel
                )
            }

            composable(Screen.SosCountdown.route) {
                val emergencyViewModel: EmergencyViewModel = hiltViewModel()
                SosCountdownScreen(
                    onCountdownFinished = {
                        val eventId = emergencyViewModel.uiState.value.sosEvent?.id ?: "sos_active"
                        navController.navigate(Screen.SosStatus.createRoute(eventId)) {
                            popUpTo(Screen.SosCountdown.route) { inclusive = true }
                        }
                    },
                    onCancelCountdown = { navController.popBackStack() },
                    viewModel = emergencyViewModel
                )
            }

            composable(
                route = Screen.SosStatus.route,
                arguments = listOf(navArgument("sosId") { type = NavType.StringType })
            ) {
                val emergencyViewModel: EmergencyViewModel = hiltViewModel()
                SosStatusScreen(
                    onNavigateBack = { navController.popBackStack() },
                    viewModel = emergencyViewModel
                )
            }

            composable(Screen.EmergencyServices.route) {
                val emergencyViewModel: EmergencyViewModel = hiltViewModel()
                EmergencyServicesScreen(
                    onNavigateBack = { navController.popBackStack() },
                    viewModel = emergencyViewModel
                )
            }

            composable(Screen.LiveSharing.route) {
                val emergencyViewModel: EmergencyViewModel = hiltViewModel()
                LiveSharingScreen(
                    onNavigateBack = { navController.popBackStack() },
                    viewModel = emergencyViewModel
                )
            }

            composable(Screen.EmergencyContacts.route) {
                val emergencyViewModel: EmergencyViewModel = hiltViewModel()
                EmergencyContactsScreen(
                    onNavigateBack = { navController.popBackStack() },
                    onNavigateToAddContact = { navController.navigate(Screen.AddContact.route) },
                    onNavigateToEditContact = { navController.navigate(Screen.AddContact.route) },
                    viewModel = emergencyViewModel
                )
            }

            composable(Screen.AddContact.route) {
                val emergencyViewModel: EmergencyViewModel = hiltViewModel()
                AddContactScreen(
                    onNavigateBack = { navController.popBackStack() },
                    onContactSaved = { navController.popBackStack() },
                    viewModel = emergencyViewModel
                )
            }

            // REPORTS & SAFETY
            composable(Screen.CreateReport.route) {
                val reportsViewModel: ReportsViewModel = hiltViewModel()
                CreateReportScreen(
                    onNavigateBack = { navController.popBackStack() },
                    onReportSubmitted = { navController.popBackStack() },
                    viewModel = reportsViewModel
                )
            }

            composable(
                route = Screen.ReportDetails.route,
                arguments = listOf(navArgument("reportId") { type = NavType.StringType })
            ) { entry ->
                val reportsViewModel: ReportsViewModel = hiltViewModel()
                val reportId = entry.arguments?.getString("reportId") ?: ""
                ReportDetailsScreen(
                    reportId = reportId,
                    onNavigateBack = { navController.popBackStack() },
                    viewModel = reportsViewModel
                )
            }

            composable(Screen.SafetyDashboard.route) {
                SafetyDashboardScreen(
                    onNavigateBack = { navController.popBackStack() },
                    onNavigateToReports = { navController.navigate(Screen.Reports.route) }
                )
            }

            composable(Screen.SavedPlaces.route) {
                SavedPlacesScreen(
                    onNavigateBack = { navController.popBackStack() },
                    onSelectPlace = { place ->
                        navController.navigate("route_selection_args?sLat=22.5726&sLng=88.3639&dLat=${place.latitude}&dLng=${place.longitude}")
                    }
                )
            }

            composable(Screen.EditProfile.route) {
                val profileViewModel: ProfileViewModel = hiltViewModel()
                EditProfileScreen(
                    onNavigateBack = { navController.popBackStack() },
                    viewModel = profileViewModel
                )
            }

            composable(Screen.Settings.route) {
                val profileViewModel: ProfileViewModel = hiltViewModel()
                SettingsScreen(
                    onNavigateBack = { navController.popBackStack() },
                    onChangePin = { navController.navigate(Screen.PinCreate.route) },
                    viewModel = profileViewModel
                )
            }
        }
    }
}
