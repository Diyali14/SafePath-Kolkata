package com.safepath.kolkata.feature.settings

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
import com.safepath.kolkata.feature.profile.ProfileViewModel

@Composable
fun SettingsScreen(
    onNavigateBack: () -> Unit,
    onChangePin: () -> Unit,
    viewModel: ProfileViewModel
) {
    val state by viewModel.uiState.collectAsState()
    var baseUrlInput by remember(state.baseUrl) { mutableStateOf(state.baseUrl) }
    var showDeleteDialog by remember { mutableStateOf(false) }

    if (showDeleteDialog) {
        AlertDialog(
            onDismissRequest = { showDeleteDialog = false },
            title = { Text("Delete Account?", color = PrimaryText) },
            text = {
                Text(
                    "This will remove your account credentials, security PIN, and saved contacts from SafePath Kolkata.",
                    color = SecondaryText
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    showDeleteDialog = false
                    viewModel.deleteAccount()
                }) {
                    Text("Delete", color = ErrorRed)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteDialog = false }) {
                    Text("Cancel", color = PrimaryText)
                }
            },
            containerColor = CardBackground
        )
    }

    Scaffold(
        containerColor = PrimaryBackground,
        topBar = {
            SafePathTopAppBar(
                title = "Settings & Security",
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
            // 1. SECURITY SECTION
            Text(
                text = "Security & Access",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = PrimaryText
            )

            Spacer(modifier = Modifier.height(12.dp))

            SafePathCard(
                backgroundColor = CardBackground,
                borderColor = BorderColor,
                onClick = onChangePin
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text("Change Security PIN", style = MaterialTheme.typography.bodyLarge, color = PrimaryText)
                        Text("Update your 4-digit unlocking code", style = MaterialTheme.typography.bodySmall, color = MutedText)
                    }
                    Icon(imageVector = Icons.Default.ChevronRight, contentDescription = null, tint = MutedText)
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            SafePathCard(
                backgroundColor = CardBackground,
                borderColor = BorderColor
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Biometric Authentication", style = MaterialTheme.typography.bodyLarge, color = PrimaryText)
                        Text("Unlock quickly using fingerprint or face scan", style = MaterialTheme.typography.bodySmall, color = MutedText)
                    }
                    Switch(
                        checked = state.isBiometricEnabled,
                        onCheckedChange = viewModel::toggleBiometrics,
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = PrimaryText,
                            checkedTrackColor = PrimaryRed
                        )
                    )
                }
            }

            Spacer(modifier = Modifier.height(28.dp))

            // 2. BACKEND & INTEGRATION
            Text(
                text = "Backend Integration",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = PrimaryText
            )

            Spacer(modifier = Modifier.height(12.dp))

            SafePathCard(
                backgroundColor = CardBackground,
                borderColor = BorderColor
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Demonstration / Offline Mode", style = MaterialTheme.typography.bodyLarge, color = PrimaryText)
                        Text("Uses local Room database & Kolkata safety models when Spring Boot server is unreachable", style = MaterialTheme.typography.bodySmall, color = MutedText)
                    }
                    Switch(
                        checked = state.isDemoMode,
                        onCheckedChange = viewModel::toggleDemoMode,
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = PrimaryText,
                            checkedTrackColor = PrimaryRed
                        )
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            SafePathCard(
                backgroundColor = CardBackground,
                borderColor = BorderColor
            ) {
                Text(
                    text = "Spring Boot API Base URL",
                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                    color = PrimaryText
                )
                Text(
                    text = "Configure LAN IP for testing on physical phone (e.g. http://192.168.1.5:8080/api/v1/)",
                    style = MaterialTheme.typography.bodySmall,
                    color = MutedText
                )
                Spacer(modifier = Modifier.height(8.dp))
                SafePathTextField(
                    value = baseUrlInput,
                    onValueChange = { baseUrlInput = it },
                    label = "Server Endpoint",
                    placeholder = "http://10.0.2.2:8080/api/v1/"
                )
                Spacer(modifier = Modifier.height(8.dp))
                SafePathButton(
                    text = "Apply URL",
                    onClick = { viewModel.updateBaseUrl(baseUrlInput) },
                    isSecondary = true
                )
            }

            Spacer(modifier = Modifier.height(32.dp))

            // 3. DANGER ZONE
            SafePathButton(
                text = "Delete Account & Data",
                onClick = { showDeleteDialog = true },
                containerColor = SurfaceVariant,
                contentColor = ErrorRed
            )
        }
    }
}
