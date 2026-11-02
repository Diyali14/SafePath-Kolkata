package com.safepath.kolkata.feature.map

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Campaign
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material.icons.filled.Route
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.safepath.kolkata.core.designsystem.*
import com.safepath.kolkata.core.maps.SafePathMap
import com.safepath.kolkata.domain.model.LatLng
import com.safepath.kolkata.feature.home.HomeViewModel

@Composable
fun MapScreen(
    onNavigateToSearch: () -> Unit,
    onNavigateToCreateReport: () -> Unit,
    viewModel: HomeViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsState()
    var selectedPoint by remember { mutableStateOf<LatLng?>(null) }

    Scaffold(
        containerColor = PrimaryBackground,
        floatingActionButton = {
            Column(
                horizontalAlignment = Alignment.End,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Report Hazard / Unsafe Location FAB
                FloatingActionButton(
                    onClick = onNavigateToCreateReport,
                    containerColor = DarkBurgundy,
                    contentColor = SoftPink,
                    shape = CircleShape
                ) {
                    Icon(
                        imageVector = Icons.Default.Campaign,
                        contentDescription = "Report Incident"
                    )
                }

                // Route Search FAB
                FloatingActionButton(
                    onClick = onNavigateToSearch,
                    containerColor = PrimaryRed,
                    contentColor = PrimaryText,
                    shape = CircleShape
                ) {
                    Icon(
                        imageVector = Icons.Default.Route,
                        contentDescription = "Find Route"
                    )
                }
            }
        }
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            SafePathMap(
                currentLocation = LatLng(state.currentLocation.latitude, state.currentLocation.longitude),
                reports = state.nearbyReports,
                onMapClick = { clicked ->
                    selectedPoint = clicked
                }
            )

            // Top Status Overlay
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
                    .align(Alignment.TopCenter),
                shape = SafePathShapes.medium,
                color = CardBackground.copy(alpha = 0.95f),
                border = androidx.compose.foundation.BorderStroke(1.dp, BorderColor)
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.weight(1f)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(10.dp)
                                .clip(CircleShape)
                                .background(SuccessGreen)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Column {
                            Text(
                                text = "Kolkata City Map",
                                style = MaterialTheme.typography.titleSmall,
                                color = PrimaryText
                            )
                            Text(
                                text = "${state.nearbyReports.size} active community safety reports",
                                style = MaterialTheme.typography.bodySmall.copy(color = SecondaryText)
                            )
                        }
                    }

                    SafePathBadge(
                        text = "LIVE",
                        containerColor = DarkBurgundy,
                        contentColor = SoftPink
                    )
                }
            }
        }
    }
}
