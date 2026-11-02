package com.safepath.kolkata.feature.emergency

import android.content.Intent
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.safepath.kolkata.core.designsystem.*
import com.safepath.kolkata.domain.model.SosStatus

// 1. SOS MAIN SCREEN
@Composable
fun SosMainScreen(
    onNavigateBack: () -> Unit,
    onStartCountdown: () -> Unit,
    onNavigateToContacts: () -> Unit,
    onNavigateToServices: () -> Unit,
    onNavigateToLiveShare: () -> Unit,
    viewModel: EmergencyViewModel
) {
    val state by viewModel.uiState.collectAsState()

    Scaffold(
        containerColor = PrimaryBackground,
        topBar = {
            SafePathTopAppBar(
                title = "Emergency SOS",
                onBackClick = onNavigateBack
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "Emergency Response Center",
                style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold),
                color = PrimaryText,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "Press and hold or tap to begin a 5-second emergency dispatch to your contacts and Kolkata safety network.",
                style = MaterialTheme.typography.bodyMedium.copy(color = SecondaryText),
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(36.dp))

            // Large Circular SOS Button
            Box(
                modifier = Modifier
                    .size(190.dp)
                    .clip(CircleShape)
                    .background(DarkBurgundy)
                    .border(4.dp, PrimaryRed, CircleShape)
                    .clickable(onClick = onStartCountdown),
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = Modifier
                        .size(150.dp)
                        .clip(CircleShape)
                        .background(PrimaryRed),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(
                            imageVector = Icons.Default.Sos,
                            contentDescription = "Trigger SOS",
                            tint = PrimaryText,
                            modifier = Modifier.size(54.dp)
                        )
                        Text(
                            text = "TRIGGER SOS",
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = FontWeight.ExtraBold,
                                letterSpacing = 1.sp
                            ),
                            color = PrimaryText
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(36.dp))

            // Direct Emergency Phone Dialer Fallback (112)
            SafePathCard(
                onClick = { viewModel.dialEmergencyNumber() },
                backgroundColor = CardBackground,
                borderColor = PrimaryRed
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(CircleShape)
                            .background(DarkBurgundy),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Call,
                            contentDescription = null,
                            tint = PrimaryRed,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(14.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Call National Emergency Helpline (${state.emergencyNumber})",
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                            color = PrimaryText
                        )
                        Text(
                            text = "Direct Android phone dialer fallback. Works without internet.",
                            style = MaterialTheme.typography.bodySmall.copy(color = SecondaryText)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Action Quick Links
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Button(
                    onClick = onNavigateToLiveShare,
                    modifier = Modifier.weight(1f),
                    shape = SafePathShapes.medium,
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = PrimaryText),
                    border = androidx.compose.foundation.BorderStroke(1.dp, BorderColor)
                ) {
                    Icon(imageVector = Icons.Default.ShareLocation, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Share GPS")
                }

                Button(
                    onClick = onNavigateToServices,
                    modifier = Modifier.weight(1f),
                    shape = SafePathShapes.medium,
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = PrimaryText),
                    border = androidx.compose.foundation.BorderStroke(1.dp, BorderColor)
                ) {
                    Icon(imageVector = Icons.Default.LocalHospital, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Services")
                }
            }
        }
    }
}

// 2. SOS COUNTDOWN SCREEN
@Composable
fun SosCountdownScreen(
    onCountdownFinished: () -> Unit,
    onCancelCountdown: () -> Unit,
    viewModel: EmergencyViewModel
) {
    val state by viewModel.uiState.collectAsState()

    LaunchedEffect(Unit) {
        viewModel.startCountdown()
    }

    LaunchedEffect(state.isCountdownActive, state.sosEvent) {
        if (!state.isCountdownActive && state.sosEvent != null) {
            onCountdownFinished()
        }
    }

    Scaffold(
        containerColor = PrimaryBackground
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.padding(top = 40.dp)
            ) {
                SafePathBadge(
                    text = "EMERGENCY COUNTDOWN",
                    containerColor = DarkBurgundy,
                    contentColor = PrimaryRed
                )
                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    text = "Sending SOS in...",
                    style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold),
                    color = PrimaryText
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "Alerting ${state.contacts.size} trusted contacts with your live location",
                    style = MaterialTheme.typography.bodyMedium.copy(color = SecondaryText),
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(48.dp))

                Box(
                    modifier = Modifier
                        .size(180.dp)
                        .clip(CircleShape)
                        .background(DarkBurgundy)
                        .border(4.dp, PrimaryRed, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "${state.countdownSeconds}",
                        style = MaterialTheme.typography.headlineLarge.copy(
                            fontSize = 72.sp,
                            fontWeight = FontWeight.ExtraBold
                        ),
                        color = PrimaryText
                    )
                }
            }

            Column(
                modifier = Modifier.fillMaxWidth().padding(bottom = 32.dp)
            ) {
                SafePathButton(
                    text = "CANCEL ALERT",
                    onClick = {
                        viewModel.cancelCountdown()
                        onCancelCountdown()
                    },
                    containerColor = SurfaceVariant,
                    contentColor = PrimaryText
                )
            }
        }
    }
}

// 3. SOS STATUS SCREEN
@Composable
fun SosStatusScreen(
    onNavigateBack: () -> Unit,
    viewModel: EmergencyViewModel
) {
    val state by viewModel.uiState.collectAsState()
    val event = state.sosEvent

    Scaffold(
        containerColor = PrimaryBackground,
        topBar = {
            SafePathTopAppBar(
                title = "Emergency Alert Status",
                onBackClick = onNavigateBack
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            val isConfirmed = event?.backendConfirmed == true
            val statusColor = if (isConfirmed) SuccessGreen else WarningAmber
            val statusTitle = if (isConfirmed) "Alert Delivered to Server" else "Offline / Network Fallback"

            Box(
                modifier = Modifier
                    .size(72.dp)
                    .clip(CircleShape)
                    .background(if (isConfirmed) SuccessGreen.copy(alpha = 0.2f) else DarkBurgundy),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = if (isConfirmed) Icons.Default.CheckCircle else Icons.Default.Warning,
                    contentDescription = null,
                    tint = statusColor,
                    modifier = Modifier.size(40.dp)
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = statusTitle,
                style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold),
                color = PrimaryText,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(8.dp))

            // Honest Alert Delivery Guarantee
            Text(
                text = if (isConfirmed) {
                    "Your emergency signal was registered by the SafePath Kolkata backend. Alert notices dispatched to your registered contacts."
                } else {
                    event?.errorMessage ?: "Emergency server could not confirm alert delivery. Please use direct emergency calling below."
                },
                style = MaterialTheme.typography.bodyMedium.copy(color = SecondaryText),
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(24.dp))

            SafePathCard(
                backgroundColor = CardBackground,
                borderColor = BorderColor
            ) {
                Text(
                    text = "Dispatched Location",
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                    color = PrimaryText
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = state.currentLocation.displayName,
                    style = MaterialTheme.typography.bodyMedium.copy(color = SoftPink)
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "Notified Contacts: ${state.contacts.size}",
                    style = MaterialTheme.typography.bodySmall.copy(color = MutedText)
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

            SafePathButton(
                text = "Call 112 Immediately",
                onClick = { viewModel.dialEmergencyNumber() },
                icon = Icons.Default.Phone
            )
        }
    }
}

// 4. EMERGENCY SERVICES SCREEN
@Composable
fun EmergencyServicesScreen(
    onNavigateBack: () -> Unit,
    viewModel: EmergencyViewModel
) {
    val state by viewModel.uiState.collectAsState()

    Scaffold(
        containerColor = PrimaryBackground,
        topBar = {
            SafePathTopAppBar(
                title = "Kolkata Emergency Services",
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
                    text = "Verified 24x7 Kolkata Police & Medical Hubs",
                    style = MaterialTheme.typography.bodyMedium.copy(color = SecondaryText)
                )
            }

            items(state.nearbyServices) { svc ->
                SafePathCard(
                    backgroundColor = CardBackground,
                    borderColor = BorderColor,
                    onClick = { viewModel.dialEmergencyNumber(svc.phoneNumber) }
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            SafePathBadge(
                                text = svc.type.displayName.uppercase(),
                                containerColor = DarkBurgundy,
                                contentColor = SoftPink
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = svc.name,
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = PrimaryText
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = svc.address,
                                style = MaterialTheme.typography.bodySmall.copy(color = SecondaryText),
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                        }

                        IconButton(
                            onClick = { viewModel.dialEmergencyNumber(svc.phoneNumber) },
                            modifier = Modifier
                                .clip(CircleShape)
                                .background(PrimaryRed)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Call,
                                contentDescription = "Call",
                                tint = PrimaryText
                            )
                        }
                    }
                }
            }
        }
    }
}

// 5. LIVE LOCATION SHARING SCREEN
@Composable
fun LiveSharingScreen(
    onNavigateBack: () -> Unit,
    viewModel: EmergencyViewModel
) {
    val state by viewModel.uiState.collectAsState()
    val context = LocalContext.current

    val shareUrl = "https://maps.google.com/?q=${state.currentLocation.latitude},${state.currentLocation.longitude}"
    val shareText = "I am sharing my live location via SafePath Kolkata: ${state.currentLocation.displayName}. Map: $shareUrl"

    Scaffold(
        containerColor = PrimaryBackground,
        topBar = {
            SafePathTopAppBar(
                title = "Live Location Sharing",
                onBackClick = onNavigateBack
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(
                imageVector = Icons.Default.ShareLocation,
                contentDescription = null,
                tint = PrimaryRed,
                modifier = Modifier.size(56.dp)
            )

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = "Share Live GPS Location",
                style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold),
                color = PrimaryText
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "Send your real-time Kolkata coordinates to family or contacts via any messaging app.",
                style = MaterialTheme.typography.bodyMedium.copy(color = SecondaryText),
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(28.dp))

            SafePathCard(
                backgroundColor = CardBackground,
                borderColor = BorderColor
            ) {
                Text(
                    text = "Current Coordinates",
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                    color = PrimaryText
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "${state.currentLocation.latitude}, ${state.currentLocation.longitude}",
                    style = MaterialTheme.typography.bodyMedium.copy(color = SoftPink)
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = state.currentLocation.displayName,
                    style = MaterialTheme.typography.bodySmall.copy(color = SecondaryText)
                )
            }

            Spacer(modifier = Modifier.height(32.dp))

            SafePathButton(
                text = "Share Location via Apps",
                onClick = {
                    val sendIntent = Intent(Intent.ACTION_SEND).apply {
                        putExtra(Intent.EXTRA_TEXT, shareText)
                        type = "text/plain"
                    }
                    val shareIntent = Intent.createChooser(sendIntent, "Share Location via")
                    context.startActivity(shareIntent)
                },
                icon = Icons.Default.Share
            )
        }
    }
}
