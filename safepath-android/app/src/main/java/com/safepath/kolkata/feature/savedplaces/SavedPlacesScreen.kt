package com.safepath.kolkata.feature.savedplaces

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
import androidx.hilt.navigation.compose.hiltViewModel
import com.safepath.kolkata.core.designsystem.*
import com.safepath.kolkata.domain.model.PlaceType
import com.safepath.kolkata.domain.model.SavedPlace
import com.safepath.kolkata.feature.home.HomeViewModel

@Composable
fun SavedPlacesScreen(
    onNavigateBack: () -> Unit,
    onSelectPlace: (SavedPlace) -> Unit,
    viewModel: HomeViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsState()

    Scaffold(
        containerColor = PrimaryBackground,
        topBar = {
            SafePathTopAppBar(
                title = "Saved Locations",
                onBackClick = onNavigateBack
            )
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 20.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Text(
                    text = "Quick access to your home, workplace, university, and safe destinations in Kolkata.",
                    style = MaterialTheme.typography.bodySmall.copy(color = SecondaryText)
                )
            }

            items(state.savedPlaces) { place ->
                val icon = when (place.type) {
                    PlaceType.HOME -> Icons.Default.Home
                    PlaceType.WORK -> Icons.Default.Work
                    PlaceType.COLLEGE -> Icons.Default.School
                    else -> Icons.Default.Star
                }

                SafePathCard(
                    backgroundColor = CardBackground,
                    borderColor = BorderColor,
                    onClick = { onSelectPlace(place) }
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(
                                imageVector = icon,
                                contentDescription = null,
                                tint = PrimaryRed,
                                modifier = Modifier.size(24.dp)
                            )
                            Spacer(modifier = Modifier.width(14.dp))
                            Column {
                                Text(
                                    text = place.name,
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                                    color = PrimaryText
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = place.address,
                                    style = MaterialTheme.typography.bodySmall.copy(color = SecondaryText)
                                )
                            }
                        }

                        SafePathBadge(
                            text = place.type.name,
                            containerColor = DarkBurgundy,
                            contentColor = SoftPink
                        )
                    }
                }
            }
        }
    }
}
