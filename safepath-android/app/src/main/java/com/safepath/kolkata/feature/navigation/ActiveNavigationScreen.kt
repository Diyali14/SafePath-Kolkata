package com.safepath.kolkata.feature.navigation

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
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

@Composable
fun ActiveNavigationScreen(
    routeId: String,
    onExitNavigation: () -> Unit,
    onTriggerSos: () -> Unit,
    viewModel: NavigationViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsState()

    LaunchedEffect(routeId) {
        viewModel.startNavigation(routeId)
    }

    LaunchedEffect(state.isNavigating) {
        if (!state.isNavigating) {
            onExitNavigation()
        }
    }

    Scaffold(
        containerColor = PrimaryBackground
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            // Full Screen Map with live location marker & remaining polyline
            SafePathMap(
                currentLocation = state.currentLocation,
                destinationLocation = state.route?.let {
                    com.safepath.kolkata.domain.model.LatLng(it.destination.latitude, it.destination.longitude)
                },
                routePolyline = state.route?.polyline
            )

            // Top Turn-by-Turn Instruction Banner
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
                    .align(Alignment.TopCenter),
                shape = SafePathShapes.large,
                color = CardBackground,
                border = androidx.compose.foundation.BorderStroke(1.dp, BorderColor)
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .clip(CircleShape)
                            .background(PrimaryRed),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.TurnRight,
                            contentDescription = null,
                            tint = PrimaryText,
                            modifier = Modifier.size(28.dp)
                        )
                    }

                    Spacer(modifier = Modifier.width(16.dp))

                    val step = state.route?.steps?.getOrNull(state.currentStepIndex)
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = step?.instruction ?: "Proceed along route",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = PrimaryText
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = "${step?.streetName ?: "Kolkata Arterial"} • In ${step?.distanceMeters?.toInt() ?: 100}m",
                            style = MaterialTheme.typography.bodySmall.copy(color = SoftPink)
                        )
                    }
                }
            }

            // Bottom Navigation Stats Card & Controls
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .align(Alignment.BottomCenter),
                shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
                color = CardBackground,
                border = androidx.compose.foundation.BorderStroke(1.dp, BorderColor)
            ) {
                Column(
                    modifier = Modifier.padding(20.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            val mins = (state.remainingDurationSeconds / 60).toInt()
                            Text(
                                text = "$mins min",
                                style = MaterialTheme.typography.headlineLarge.copy(
                                    fontWeight = FontWeight.Bold,
                                    letterSpacing = (-0.5).sp
                                ),
                                color = SuccessGreen
                            )
                            val distKm = String.format("%.1f km", state.remainingDistanceMeters / 1000.0)
                            Text(
                                text = "$distKm remaining • Destination: ${state.route?.destination?.displayName ?: "Kolkata"}",
                                style = MaterialTheme.typography.bodySmall.copy(color = SecondaryText)
                            )
                        }

                        // One-Touch SOS Access during live travel
                        FloatingActionButton(
                            onClick = onTriggerSos,
                            containerColor = PrimaryRed,
                            contentColor = PrimaryText,
                            shape = CircleShape,
                            modifier = Modifier.size(52.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Sos,
                                contentDescription = "Emergency SOS",
                                modifier = Modifier.size(26.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Button(
                            onClick = viewModel::recalculate,
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = PrimaryText),
                            border = androidx.compose.foundation.BorderStroke(1.dp, BorderColor),
                            shape = SafePathShapes.medium,
                            modifier = Modifier.weight(1f)
                        ) {
                            if (state.isRecalculating) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(18.dp),
                                    color = PrimaryText,
                                    strokeWidth = 2.dp
                                )
                            } else {
                                Icon(imageVector = Icons.Default.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Reroute")
                            }
                        }

                        Button(
                            onClick = viewModel::exitNavigation,
                            colors = ButtonDefaults.buttonColors(containerColor = SurfaceVariant, contentColor = ErrorRed),
                            shape = SafePathShapes.medium,
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(imageVector = Icons.Default.Close, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Exit")
                        }
                    }
                }
            }
        }
    }
}
