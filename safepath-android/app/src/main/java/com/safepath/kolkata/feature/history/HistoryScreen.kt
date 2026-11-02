package com.safepath.kolkata.feature.history

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DeleteSweep
import androidx.compose.material.icons.filled.Directions
import androidx.compose.material.icons.filled.History
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.safepath.kolkata.core.designsystem.*

@Composable
fun HistoryScreen(
    onSelectRecentRoute: (Double, Double, Double, Double) -> Unit,
    viewModel: HistoryViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsState()

    Scaffold(
        containerColor = PrimaryBackground,
        topBar = {
            SafePathTopAppBar(
                title = "Route History",
                actions = {
                    if (state.routes.isNotEmpty()) {
                        IconButton(onClick = viewModel::clearHistory) {
                            Icon(
                                imageVector = Icons.Default.DeleteSweep,
                                contentDescription = "Clear History",
                                tint = SoftPink
                            )
                        }
                    }
                }
            )
        }
    ) { padding ->
        if (state.routes.isEmpty()) {
            SafePathEmptyView(
                title = "No Route History",
                message = "Your completed trips and navigated routes in Kolkata will appear here.",
                icon = Icons.Default.History,
                modifier = Modifier.padding(padding)
            )
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .padding(horizontal = 20.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(state.routes) { route ->
                    SafePathCard(
                        backgroundColor = CardBackground,
                        borderColor = BorderColor,
                        onClick = {
                            onSelectRecentRoute(
                                route.source.latitude, route.source.longitude,
                                route.destination.latitude, route.destination.longitude
                            )
                        }
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "${route.source.name} → ${route.destination.name}",
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                    color = PrimaryText
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = "${route.distanceKmString} • ${route.durationMinutesString} • ${route.preference.name}",
                                    style = MaterialTheme.typography.bodySmall.copy(color = SoftPink)
                                )
                            }

                            Icon(
                                imageVector = Icons.Default.Directions,
                                contentDescription = "Re-route",
                                tint = PrimaryRed
                            )
                        }
                    }
                }
            }
        }
    }
}
