package com.safepath.kolkata.feature.search

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.safepath.kolkata.core.designsystem.*

@Composable
fun SearchRouteScreen(
    onNavigateBack: () -> Unit,
    onNavigateToRouteSelection: (sourceLat: Double, sourceLng: Double, destLat: Double, destLng: Double) -> Unit,
    viewModel: SearchViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsState()

    Scaffold(
        containerColor = PrimaryBackground,
        topBar = {
            SafePathTopAppBar(
                title = "Choose Destination",
                onBackClick = onNavigateBack
            )
        },
        bottomBar = {
            if (state.canGenerateRoute && state.selectedDestination != null) {
                Surface(
                    color = PrimaryBackground,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp)
                ) {
                    SafePathButton(
                        text = "Find Best Routes",
                        onClick = {
                            val src = state.selectedSource
                            val dst = state.selectedDestination!!
                            onNavigateToRouteSelection(
                                src.latitude, src.longitude,
                                dst.latitude, dst.longitude
                            )
                        },
                        icon = Icons.Default.Directions
                    )
                }
            }
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 20.dp)
        ) {
            // Source & Destination Input Container
            SafePathCard(
                backgroundColor = CardBackground,
                borderColor = BorderColor
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Left Route Dots
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.padding(end = 12.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(10.dp)
                                .clip(CircleShape)
                                .background(SuccessGreen)
                        )
                        Box(
                            modifier = Modifier
                                .width(2.dp)
                                .height(36.dp)
                                .background(BorderColor)
                        )
                        Box(
                            modifier = Modifier
                                .size(10.dp)
                                .clip(CircleShape)
                                .background(PrimaryRed)
                        )
                    }

                    // Fields
                    Column(
                        modifier = Modifier.weight(1f)
                    ) {
                        OutlinedTextField(
                            value = state.sourceQuery,
                            onValueChange = viewModel::onSourceQueryChange,
                            placeholder = { Text("Starting point in Kolkata", color = MutedText) },
                            singleLine = true,
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedContainerColor = SecondaryBackground,
                                unfocusedContainerColor = SecondaryBackground,
                                focusedBorderColor = PrimaryRed,
                                unfocusedBorderColor = BorderColor,
                                focusedTextColor = PrimaryText,
                                unfocusedTextColor = PrimaryText
                            ),
                            shape = SafePathShapes.small,
                            modifier = Modifier.fillMaxWidth()
                        )

                        Spacer(modifier = Modifier.height(8.dp))

                        OutlinedTextField(
                            value = state.destinationQuery,
                            onValueChange = viewModel::onDestinationQueryChange,
                            placeholder = { Text("Search Kolkata destination", color = MutedText) },
                            singleLine = true,
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedContainerColor = SecondaryBackground,
                                unfocusedContainerColor = SecondaryBackground,
                                focusedBorderColor = PrimaryRed,
                                unfocusedBorderColor = BorderColor,
                                focusedTextColor = PrimaryText,
                                unfocusedTextColor = PrimaryText
                            ),
                            shape = SafePathShapes.small,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }

                    // Swap Button
                    IconButton(
                        onClick = viewModel::swapSourceAndDestination,
                        modifier = Modifier.padding(start = 8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.SwapVert,
                            contentDescription = "Swap",
                            tint = SoftPink
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Suggestions List or Saved Places List
            if (state.suggestions.isNotEmpty()) {
                Text(
                    text = "Suggestions",
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                    color = SecondaryText,
                    modifier = Modifier.padding(vertical = 8.dp)
                )

                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    items(state.suggestions) { item ->
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(SafePathShapes.medium)
                                .background(CardBackground)
                                .border(1.dp, BorderColor, SafePathShapes.medium)
                                .clickable { viewModel.onSelectLocation(item) }
                                .padding(14.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.LocationOn,
                                contentDescription = null,
                                tint = PrimaryRed,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Text(
                                    text = item.displayName,
                                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                                    color = PrimaryText
                                )
                                Text(
                                    text = item.address,
                                    style = MaterialTheme.typography.bodySmall.copy(color = MutedText),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }
            } else {
                // Show Saved Places
                Text(
                    text = "Saved & Frequently Visited in Kolkata",
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                    color = SecondaryText,
                    modifier = Modifier.padding(vertical = 8.dp)
                )

                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    items(state.savedPlaces) { place ->
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(SafePathShapes.medium)
                                .background(CardBackground)
                                .border(1.dp, BorderColor, SafePathShapes.medium)
                                .clickable { viewModel.selectSavedPlace(place) }
                                .padding(14.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Bookmark,
                                contentDescription = null,
                                tint = SoftPink,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Text(
                                    text = place.name,
                                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                                    color = PrimaryText
                                )
                                Text(
                                    text = place.address,
                                    style = MaterialTheme.typography.bodySmall.copy(color = MutedText),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
