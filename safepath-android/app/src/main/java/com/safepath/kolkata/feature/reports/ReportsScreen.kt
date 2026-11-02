package com.safepath.kolkata.feature.reports

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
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
import com.safepath.kolkata.core.designsystem.*
import com.safepath.kolkata.core.maps.SafePathMap
import com.safepath.kolkata.domain.model.ReportCategory
import com.safepath.kolkata.domain.model.ReportStatus

@Composable
fun ReportsScreen(
    onNavigateToCreateReport: () -> Unit,
    onNavigateToReportDetails: (String) -> Unit,
    viewModel: ReportsViewModel
) {
    val state by viewModel.uiState.collectAsState()

    Scaffold(
        containerColor = PrimaryBackground,
        topBar = {
            SafePathTopAppBar(
                title = "Community Safety Reports",
                actions = {
                    IconButton(onClick = { viewModel.toggleMapView(!state.isMapView) }) {
                        Icon(
                            imageVector = if (state.isMapView) Icons.Default.List else Icons.Default.Map,
                            contentDescription = "Toggle View",
                            tint = SoftPink
                        )
                    }
                }
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = {
                    viewModel.resetCreateState()
                    onNavigateToCreateReport()
                },
                containerColor = PrimaryRed,
                contentColor = PrimaryText,
                shape = CircleShape
            ) {
                Icon(imageVector = Icons.Default.AddComment, contentDescription = "New Report")
            }
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            // Category Filter Chips
            LazyRow(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                item {
                    FilterChip(
                        selected = state.selectedCategory == null,
                        onClick = { viewModel.selectCategoryFilter(null) },
                        label = { Text("All Alerts") },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = DarkBurgundy,
                            selectedLabelColor = PrimaryText,
                            containerColor = CardBackground,
                            labelColor = SecondaryText
                        )
                    )
                }

                items(ReportCategory.entries.toTypedArray()) { cat ->
                    FilterChip(
                        selected = state.selectedCategory == cat,
                        onClick = { viewModel.selectCategoryFilter(cat) },
                        label = { Text(cat.displayName) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = DarkBurgundy,
                            selectedLabelColor = PrimaryText,
                            containerColor = CardBackground,
                            labelColor = SecondaryText
                        )
                    )
                }
            }

            if (state.isMapView) {
                // Interactive Map View of Community Incidents
                Box(modifier = Modifier.fillMaxSize()) {
                    SafePathMap(
                        reports = state.filteredReports,
                        currentLocation = com.safepath.kolkata.domain.model.LatLng(
                            state.currentLocation.latitude,
                            state.currentLocation.longitude
                        )
                    )
                }
            } else {
                // List View
                if (state.filteredReports.isEmpty()) {
                    SafePathEmptyView(
                        title = "No Reports in this Category",
                        message = "No community incidents recorded here. Tap below to submit a verified safety report in Kolkata.",
                        actionButtonText = "Report Incident",
                        onActionClick = {
                            viewModel.resetCreateState()
                            onNavigateToCreateReport()
                        }
                    )
                } else {
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 16.dp, vertical = 8.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        items(state.filteredReports) { report ->
                            SafePathCard(
                                backgroundColor = CardBackground,
                                borderColor = BorderColor,
                                onClick = { onNavigateToReportDetails(report.id) }
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    SafePathBadge(
                                        text = report.category.displayName.uppercase(),
                                        containerColor = DarkBurgundy,
                                        contentColor = SoftPink
                                    )

                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(
                                            imageVector = Icons.Default.Verified,
                                            contentDescription = null,
                                            tint = if (report.status == ReportStatus.VERIFIED) SuccessGreen else SecondaryText,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text(
                                            text = "${report.verificationCount} verified",
                                            style = MaterialTheme.typography.labelSmall.copy(color = PrimaryText)
                                        )
                                    }
                                }

                                Spacer(modifier = Modifier.height(8.dp))

                                Text(
                                    text = report.description,
                                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                                    color = PrimaryText,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )

                                Spacer(modifier = Modifier.height(6.dp))

                                Row(
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.LocationOn,
                                        contentDescription = null,
                                        tint = PrimaryRed,
                                        modifier = Modifier.size(14.dp)
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = report.address,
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
}
