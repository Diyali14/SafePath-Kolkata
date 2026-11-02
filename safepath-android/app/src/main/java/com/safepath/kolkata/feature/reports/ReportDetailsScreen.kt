package com.safepath.kolkata.feature.reports

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.safepath.kolkata.core.designsystem.*
import com.safepath.kolkata.core.maps.SafePathMap
import com.safepath.kolkata.domain.model.LatLng
import com.safepath.kolkata.domain.model.ReportStatus

@Composable
fun ReportDetailsScreen(
    reportId: String,
    onNavigateBack: () -> Unit,
    viewModel: ReportsViewModel
) {
    val state by viewModel.uiState.collectAsState()
    val report = state.selectedReport ?: state.reports.find { it.id == reportId }

    LaunchedEffect(reportId) {
        viewModel.loadReportDetails(reportId)
    }

    Scaffold(
        containerColor = PrimaryBackground,
        topBar = {
            SafePathTopAppBar(
                title = "Report Details",
                onBackClick = onNavigateBack
            )
        }
    ) { padding ->
        if (report == null) {
            SafePathLoadingView("Loading report details...")
        } else {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .verticalScroll(rememberScrollState())
            ) {
                // Map showing specific incident location
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(200.dp)
                ) {
                    SafePathMap(
                        centerLocation = LatLng(report.latitude, report.longitude),
                        reports = listOf(report)
                    )
                }

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp)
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

                        SafePathBadge(
                            text = if (report.status == ReportStatus.VERIFIED) "VERIFIED" else "PENDING REVIEW",
                            containerColor = if (report.status == ReportStatus.VERIFIED) SuccessGreen else SurfaceVariant,
                            contentColor = PrimaryText
                        )
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    Text(
                        text = report.description,
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Medium),
                        color = PrimaryText
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    SafePathCard(
                        backgroundColor = CardBackground,
                        borderColor = BorderColor
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.LocationOn,
                                contentDescription = null,
                                tint = PrimaryRed,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Text(
                                text = report.address,
                                style = MaterialTheme.typography.bodyMedium.copy(color = SecondaryText)
                            )
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.Lock,
                                contentDescription = null,
                                tint = SoftPink,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Text(
                                text = "Reported anonymously by ${report.reporterAlias}",
                                style = MaterialTheme.typography.bodySmall.copy(color = MutedText)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(24.dp))

                    // Verification Action
                    SafePathButton(
                        text = if (report.isUserVerified) "Verified by You (${report.verificationCount})" else "Confirm & Verify Hazard (${report.verificationCount})",
                        onClick = { viewModel.verifyReport(report.id) },
                        enabled = !report.isUserVerified,
                        icon = Icons.Default.ThumbUp
                    )
                }
            }
        }
    }
}
