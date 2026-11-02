package com.safepath.kolkata.feature.route

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.safepath.kolkata.core.designsystem.*
import com.safepath.kolkata.core.maps.SafePathMap
import com.safepath.kolkata.domain.model.RoutePreference

@Composable
fun RouteSelectionScreen(
    sourceLat: Double,
    sourceLng: Double,
    destLat: Double,
    destLng: Double,
    onNavigateBack: () -> Unit,
    onStartNavigation: (routeId: String) -> Unit,
    viewModel: RouteViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsState()

    LaunchedEffect(sourceLat, sourceLng, destLat, destLng) {
        viewModel.loadRoutes(sourceLat, sourceLng, destLat, destLng)
    }

    Scaffold(
        containerColor = PrimaryBackground,
        topBar = {
            SafePathTopAppBar(
                title = "Select Route",
                onBackClick = onNavigateBack
            )
        },
        bottomBar = {
            state.selectedRoute?.let { route ->
                Surface(
                    color = PrimaryBackground,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp)
                ) {
                    SafePathButton(
                        text = "Start Navigation (${route.durationMinutesString})",
                        onClick = {
                            viewModel.saveSelectedRouteToHistory()
                            onStartNavigation(route.id)
                        },
                        icon = Icons.Default.Navigation
                    )
                }
            }
        }
    ) { padding ->
        if (state.isLoading) {
            SafePathLoadingView("Calculating routes in Kolkata...")
        } else if (state.errorMessage != null) {
            SafePathErrorView(
                message = state.errorMessage!!,
                onRetry = { viewModel.loadRoutes(sourceLat, sourceLng, destLat, destLng) }
            )
        } else {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
            ) {
                // Map Preview Container
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(240.dp)
                ) {
                    SafePathMap(
                        sourceLocation = com.safepath.kolkata.domain.model.LatLng(sourceLat, sourceLng),
                        destinationLocation = com.safepath.kolkata.domain.model.LatLng(destLat, destLng),
                        routePolyline = state.selectedRoute?.polyline
                    )
                }

                // Route Preferences Selector Tabs
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    listOf(
                        Triple(RoutePreference.FASTEST, "Fastest", Icons.Default.Speed),
                        Triple(RoutePreference.SAFEST, "Safest", Icons.Default.Shield),
                        Triple(RoutePreference.BALANCED, "Balanced", Icons.Default.Balance)
                    ).forEach { (pref, title, icon) ->
                        val isSelected = state.selectedPreference == pref
                        val route = state.routes[pref]

                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(SafePathShapes.medium)
                                .background(if (isSelected) DarkBurgundy else CardBackground)
                                .border(
                                    1.dp,
                                    if (isSelected) PrimaryRed else BorderColor,
                                    SafePathShapes.medium
                                )
                                .clickable { viewModel.selectPreference(pref) }
                                .padding(vertical = 12.dp, horizontal = 8.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Icon(
                                    imageVector = icon,
                                    contentDescription = null,
                                    tint = if (isSelected) PrimaryRed else SecondaryText,
                                    modifier = Modifier.size(20.dp)
                                )
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = title,
                                    style = MaterialTheme.typography.labelMedium.copy(
                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                                    ),
                                    color = if (isSelected) PrimaryText else SecondaryText
                                )
                                if (route != null) {
                                    Text(
                                        text = route.durationMinutesString,
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                                        color = if (isSelected) SoftPink else MutedText
                                    )
                                }
                            }
                        }
                    }
                }

                // Selected Route Summary Card & Steps
                state.selectedRoute?.let { route ->
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        item {
                            SafePathCard(
                                backgroundColor = CardBackground,
                                borderColor = BorderColor
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column {
                                        Text(
                                            text = route.name,
                                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                            color = PrimaryText
                                        )
                                        Spacer(modifier = Modifier.height(2.dp))
                                        Text(
                                            text = "${route.distanceKmString} • ${route.durationMinutesString}",
                                            style = MaterialTheme.typography.bodyMedium.copy(color = SoftPink)
                                        )
                                    }

                                    SafePathBadge(
                                        text = route.preference.name,
                                        containerColor = when (route.preference) {
                                            RoutePreference.FASTEST -> InfoBlue
                                            RoutePreference.SAFEST -> SuccessGreen
                                            RoutePreference.BALANCED -> DarkBurgundy
                                        }
                                    )
                                }

                                Spacer(modifier = Modifier.height(12.dp))

                                // Honest Safety Availability Notice
                                Surface(
                                    shape = SafePathShapes.small,
                                    color = SurfaceVariant,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Row(
                                        modifier = Modifier.padding(10.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Info,
                                            contentDescription = null,
                                            tint = WarningAmber,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text(
                                            text = if (route.preference == RoutePreference.SAFEST) {
                                                "Route prioritized along Kolkata Police monitored & lit streets. ML safety score integration pending backend model."
                                            } else {
                                                "Standard Kolkata transit duration based on live road routing."
                                            },
                                            style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp),
                                            color = SecondaryText
                                        )
                                    }
                                }
                            }
                        }

                        item {
                            Text(
                                text = "Route Steps (${route.steps.size})",
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                                color = SecondaryText,
                                modifier = Modifier.padding(top = 8.dp)
                            )
                        }

                        items(route.steps) { step ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(SafePathShapes.small)
                                    .background(CardBackground)
                                    .border(1.dp, BorderColor, SafePathShapes.small)
                                    .padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Default.TurnRight,
                                    contentDescription = null,
                                    tint = PrimaryRed,
                                    modifier = Modifier.size(20.dp)
                                )
                                Spacer(modifier = Modifier.width(12.dp))
                                Column {
                                    Text(
                                        text = step.instruction,
                                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                                        color = PrimaryText
                                    )
                                    Text(
                                        text = "${step.distanceMeters.toInt()}m • ${step.streetName}",
                                        style = MaterialTheme.typography.bodySmall.copy(color = MutedText)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
