package com.safepath.kolkata.feature.reports

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.safepath.kolkata.core.designsystem.*
import com.safepath.kolkata.domain.model.ReportCategory

@Composable
fun CreateReportScreen(
    onNavigateBack: () -> Unit,
    onReportSubmitted: () -> Unit,
    viewModel: ReportsViewModel
) {
    val state by viewModel.createState.collectAsState()

    LaunchedEffect(state.isSuccess) {
        if (state.isSuccess) {
            viewModel.resetCreateState()
            onReportSubmitted()
        }
    }

    Scaffold(
        containerColor = PrimaryBackground,
        topBar = {
            SafePathTopAppBar(
                title = "Report Safety Concern",
                onBackClick = onNavigateBack
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(24.dp)
        ) {
            Text(
                text = "Community Safety Alert",
                style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold),
                color = PrimaryText
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "Help make Kolkata safer. Your personal identity is never publicly revealed.",
                style = MaterialTheme.typography.bodyMedium.copy(color = SecondaryText)
            )

            Spacer(modifier = Modifier.height(24.dp))

            Text(
                text = "Select Category",
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                color = PrimaryText
            )

            Spacer(modifier = Modifier.height(8.dp))

            // Category Horizontal Selectors
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(ReportCategory.entries.toTypedArray()) { cat ->
                    val isSelected = state.category == cat
                    Box(
                        modifier = Modifier
                            .clip(SafePathShapes.medium)
                            .background(if (isSelected) DarkBurgundy else CardBackground)
                            .border(1.dp, if (isSelected) PrimaryRed else BorderColor, SafePathShapes.medium)
                            .clickable { viewModel.onCategoryChange(cat) }
                            .padding(horizontal = 14.dp, vertical = 10.dp)
                    ) {
                        Text(
                            text = cat.displayName,
                            style = MaterialTheme.typography.bodySmall.copy(
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                            ),
                            color = if (isSelected) PrimaryText else SecondaryText
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // Description TextField
            SafePathTextField(
                value = state.description,
                onValueChange = viewModel::onDescriptionChange,
                label = "Description of Incident or Hazard",
                placeholder = "Describe what makes this location unsafe (e.g. unlit lane, broken streetlights, aggressive behavior)",
                singleLine = false,
                modifier = Modifier.heightIn(min = 120.dp)
            )

            Spacer(modifier = Modifier.height(20.dp))

            // Current Location Summary Card
            SafePathCard(
                backgroundColor = CardBackground,
                borderColor = BorderColor
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.LocationOn,
                        contentDescription = null,
                        tint = PrimaryRed,
                        modifier = Modifier.size(24.dp)
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(
                            text = "Reported Location",
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                            color = PrimaryText
                        )
                        Text(
                            text = state.location.displayName,
                            style = MaterialTheme.typography.bodySmall.copy(color = SecondaryText)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // Optional Image Attachment Mock Button
            OutlinedButton(
                onClick = {
                    viewModel.onImageAttached("https://images.unsplash.com/photo-broken-light-kolkata.jpg")
                },
                modifier = Modifier.fillMaxWidth(),
                shape = SafePathShapes.medium,
                border = androidx.compose.foundation.BorderStroke(1.dp, BorderColor),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = SoftPink)
            ) {
                Icon(
                    imageVector = if (state.imageUrl != null) Icons.Default.CheckCircle else Icons.Default.AddPhotoAlternate,
                    contentDescription = null,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(if (state.imageUrl != null) "Photo Attached" else "Attach Photo (Optional)")
            }

            if (state.errorMessage != null) {
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = state.errorMessage!!,
                    style = MaterialTheme.typography.bodySmall.copy(color = ErrorRed)
                )
            }

            Spacer(modifier = Modifier.height(32.dp))

            SafePathButton(
                text = "Submit Verified Report",
                onClick = viewModel::submitReport,
                isLoading = state.isLoading
            )
        }
    }
}
