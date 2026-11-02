package com.safepath.kolkata.feature.safety

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.safepath.kolkata.core.designsystem.*
import com.safepath.kolkata.feature.home.HomeViewModel

@Composable
fun SafetyDashboardScreen(
    onNavigateBack: () -> Unit,
    onNavigateToReports: () -> Unit,
    viewModel: HomeViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsState()

    Scaffold(
        containerColor = PrimaryBackground,
        topBar = {
            SafePathTopAppBar(
                title = "Kolkata Safety Intelligence",
                onBackClick = onNavigateBack
            )
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 20.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Data Transparency Header
            item {
                SafePathCard(
                    backgroundColor = CardBackground,
                    borderColor = BorderColor
                ) {
                    Row(verticalAlignment = Alignment.Top) {
                        Icon(
                            imageVector = Icons.Default.Info,
                            contentDescription = null,
                            tint = WarningAmber,
                            modifier = Modifier.size(24.dp)
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(
                                text = "Safety Prediction Data Status",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = PrimaryText
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "In compliance with safety ethics, SafePath Kolkata does not fabricate artificial safety scores. The machine learning risk evaluation engine will be activated once backend ML validation is complete.",
                                style = MaterialTheme.typography.bodySmall.copy(lineHeight = 18.sp),
                                color = SecondaryText
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            SafePathBadge(
                                text = "MODEL INTEGRATION READY",
                                containerColor = SurfaceVariant,
                                contentColor = WarningAmber
                            )
                        }
                    }
                }
            }

            item {
                Text(
                    text = "Monitored Kolkata Surveillance Zones",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = PrimaryText
                )
            }

            // Monitored Zone Cards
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
                        Text(
                            text = "Salt Lake Sector V Commercial Hub",
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                            color = PrimaryText
                        )
                        SafePathBadge(text = "HIGH CCTV", containerColor = DarkBurgundy, contentColor = SoftPink)
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "Continuous 24x7 security personnel, frequent IT shuttles, and Kolkata Police emergency assistance kiosk at College More.",
                        style = MaterialTheme.typography.bodySmall.copy(color = SecondaryText)
                    )
                }
            }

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
                        Text(
                            text = "Park Street & Camac Street Corridor",
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                            color = PrimaryText
                        )
                        SafePathBadge(text = "DENSE LIGHTING", containerColor = DarkBurgundy, contentColor = SoftPink)
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "High pedestrian volume and active police patrolling from Park Street Police Station through midnight.",
                        style = MaterialTheme.typography.bodySmall.copy(color = SecondaryText)
                    )
                }
            }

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
                        Text(
                            text = "Maidan & Victoria Green Belt",
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                            color = PrimaryText
                        )
                        SafePathBadge(text = "DAYLIGHT PREFERRED", containerColor = SurfaceVariant, contentColor = WarningAmber)
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "Wide open green space. Well-trafficked in daylight; inner paths lack continuous street illumination past 8 PM.",
                        style = MaterialTheme.typography.bodySmall.copy(color = SecondaryText)
                    )
                }
            }

            item {
                SafePathButton(
                    text = "View Community Hazard Reports (${state.nearbyReports.size})",
                    onClick = onNavigateToReports,
                    icon = Icons.Default.Campaign,
                    isSecondary = true
                )
            }
        }
    }
}
