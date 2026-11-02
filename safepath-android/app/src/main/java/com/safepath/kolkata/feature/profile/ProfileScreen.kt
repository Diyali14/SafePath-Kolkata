package com.safepath.kolkata.feature.profile

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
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
import androidx.hilt.navigation.compose.hiltViewModel
import com.safepath.kolkata.core.designsystem.*

@Composable
fun ProfileScreen(
    onNavigateToEditProfile: () -> Unit,
    onNavigateToSettings: () -> Unit,
    onNavigateToSavedPlaces: () -> Unit,
    onNavigateToContacts: () -> Unit,
    onLoggedOut: () -> Unit,
    viewModel: ProfileViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsState()

    LaunchedEffect(state.isLoggedOut) {
        if (state.isLoggedOut) {
            onLoggedOut()
        }
    }

    Scaffold(
        containerColor = PrimaryBackground,
        topBar = {
            SafePathTopAppBar(
                title = "Profile & Account",
                actions = {
                    IconButton(onClick = onNavigateToSettings) {
                        Icon(
                            imageVector = Icons.Default.Settings,
                            contentDescription = "Settings",
                            tint = SoftPink
                        )
                    }
                }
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
            // User Avatar & Name
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                Box(
                    modifier = Modifier
                        .size(64.dp)
                        .clip(CircleShape)
                        .background(DarkBurgundy)
                        .border(2.dp, PrimaryRed, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = state.user?.fullName?.take(1)?.uppercase() ?: "U",
                        style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold),
                        color = PrimaryText
                    )
                }

                Spacer(modifier = Modifier.width(16.dp))

                Column {
                    Text(
                        text = state.user?.fullName ?: "SafePath User",
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                        color = PrimaryText
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = state.user?.email ?: "user@kolkata.safepath.org",
                        style = MaterialTheme.typography.bodyMedium.copy(color = SecondaryText)
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "Kolkata, West Bengal",
                        style = MaterialTheme.typography.bodySmall.copy(color = MutedText)
                    )
                }
            }

            Spacer(modifier = Modifier.height(28.dp))

            // Action List
            SafePathCard(
                backgroundColor = CardBackground,
                borderColor = BorderColor,
                onClick = onNavigateToEditProfile
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(imageVector = Icons.Default.Edit, contentDescription = null, tint = SoftPink)
                        Spacer(modifier = Modifier.width(12.dp))
                        Text("Edit Personal Details", style = MaterialTheme.typography.bodyLarge, color = PrimaryText)
                    }
                    Icon(imageVector = Icons.Default.ChevronRight, contentDescription = null, tint = MutedText)
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            SafePathCard(
                backgroundColor = CardBackground,
                borderColor = BorderColor,
                onClick = onNavigateToContacts
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(imageVector = Icons.Default.ContactPhone, contentDescription = null, tint = SoftPink)
                        Spacer(modifier = Modifier.width(12.dp))
                        Text("Emergency Contacts", style = MaterialTheme.typography.bodyLarge, color = PrimaryText)
                    }
                    Icon(imageVector = Icons.Default.ChevronRight, contentDescription = null, tint = MutedText)
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            SafePathCard(
                backgroundColor = CardBackground,
                borderColor = BorderColor,
                onClick = onNavigateToSavedPlaces
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(imageVector = Icons.Default.Bookmark, contentDescription = null, tint = SoftPink)
                        Spacer(modifier = Modifier.width(12.dp))
                        Text("Saved Places", style = MaterialTheme.typography.bodyLarge, color = PrimaryText)
                    }
                    Icon(imageVector = Icons.Default.ChevronRight, contentDescription = null, tint = MutedText)
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            SafePathCard(
                backgroundColor = CardBackground,
                borderColor = BorderColor,
                onClick = onNavigateToSettings
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(imageVector = Icons.Default.Security, contentDescription = null, tint = SoftPink)
                        Spacer(modifier = Modifier.width(12.dp))
                        Text("Security, PIN & Backend Settings", style = MaterialTheme.typography.bodyLarge, color = PrimaryText)
                    }
                    Icon(imageVector = Icons.Default.ChevronRight, contentDescription = null, tint = MutedText)
                }
            }

            Spacer(modifier = Modifier.height(32.dp))

            SafePathButton(
                text = "Sign Out",
                onClick = viewModel::logout,
                isSecondary = true
            )
        }
    }
}
