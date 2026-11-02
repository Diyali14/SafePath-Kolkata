package com.safepath.kolkata.feature.home

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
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
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.safepath.kolkata.core.designsystem.*
import com.safepath.kolkata.domain.model.PlaceType

@Composable
fun HomeScreen(
    onNavigateToSearch: () -> Unit,
    onNavigateToSos: () -> Unit,
    onNavigateToContacts: () -> Unit,
    onNavigateToReports: () -> Unit,
    onNavigateToSafetyDashboard: () -> Unit,
    onNavigateToEmergencyServices: () -> Unit,
    onNavigateToProfile: () -> Unit,
    viewModel: HomeViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsState()

    Scaffold(
        containerColor = PrimaryBackground
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 16.dp)
        ) {
            // 1. TOP HEADER & GREETING
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "${state.greeting},",
                        style = MaterialTheme.typography.bodyMedium.copy(color = SecondaryText)
                    )
                    Text(
                        text = state.userName,
                        style = MaterialTheme.typography.headlineMedium.copy(
                            fontWeight = FontWeight.Bold,
                            letterSpacing = (-0.5).sp
                        ),
                        color = PrimaryText
                    )
                }

                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(CircleShape)
                        .background(SurfaceVariant)
                        .border(1.dp, BorderColor, CircleShape)
                        .clickable(onClick = onNavigateToProfile),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Person,
                        contentDescription = "Profile",
                        tint = SoftPink,
                        modifier = Modifier.size(24.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // 2. CURRENT LOCATION PILL
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .clip(RoundedCornerShape(20.dp))
                    .background(SurfaceVariant)
                    .border(1.dp, BorderColor, RoundedCornerShape(20.dp))
                    .padding(horizontal = 12.dp, vertical = 6.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(8.dp)
                        .clip(CircleShape)
                        .background(SuccessGreen)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Icon(
                    imageVector = Icons.Default.LocationOn,
                    contentDescription = null,
                    tint = SoftPink,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = state.currentLocation.displayName,
                    style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium),
                    color = PrimaryText,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Spacer(modifier = Modifier.height(20.dp))

            // 3. DESTINATION SEARCH CARD
            SafePathCard(
                onClick = onNavigateToSearch,
                backgroundColor = CardBackground,
                borderColor = BorderColor
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(
                        imageVector = Icons.Default.Search,
                        contentDescription = null,
                        tint = PrimaryRed,
                        modifier = Modifier.size(24.dp)
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Where are you heading?",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                            color = PrimaryText
                        )
                        Text(
                            text = "Search destination in Kolkata...",
                            style = MaterialTheme.typography.bodySmall.copy(color = MutedText)
                        )
                    }
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(DarkBurgundy),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.ArrowForward,
                            contentDescription = null,
                            tint = SoftPink,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // 4. QUICK DESTINATIONS CHIPS
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(state.savedPlaces) { place ->
                    val icon = when (place.type) {
                        PlaceType.HOME -> Icons.Default.Home
                        PlaceType.WORK -> Icons.Default.Work
                        PlaceType.COLLEGE -> Icons.Default.School
                        else -> Icons.Default.Star
                    }
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .background(SecondaryBackground)
                            .border(1.dp, BorderColor, RoundedCornerShape(12.dp))
                            .clickable(onClick = onNavigateToSearch)
                            .padding(horizontal = 12.dp, vertical = 8.dp)
                    ) {
                        Icon(
                            imageVector = icon,
                            contentDescription = null,
                            tint = SoftPink,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = place.name,
                            style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium),
                            color = PrimaryText
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // 5. PROMINENT EMERGENCY SOS BUTTON BANNER
            Surface(
                onClick = onNavigateToSos,
                shape = SafePathShapes.large,
                color = PrimaryRed,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(18.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .clip(CircleShape)
                                .background(DarkBurgundy),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Sos,
                                contentDescription = "SOS",
                                tint = PrimaryText,
                                modifier = Modifier.size(28.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(14.dp))
                        Column {
                            Text(
                                text = "Emergency Assistance",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = PrimaryText
                            )
                            Text(
                                text = "One-tap alert & direct 112 dialer fallback",
                                style = MaterialTheme.typography.bodySmall.copy(color = SoftPink)
                            )
                        }
                    }
                    Icon(
                        imageVector = Icons.Default.ChevronRight,
                        contentDescription = null,
                        tint = PrimaryText,
                        modifier = Modifier.size(24.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // 6. TRUSTED EMERGENCY CONTACTS SECTION
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Trusted Contacts",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                    color = PrimaryText
                )
                TextButton(onClick = onNavigateToContacts) {
                    Text(
                        text = "Manage (${state.emergencyContacts.size})",
                        style = MaterialTheme.typography.bodySmall.copy(color = SoftPink)
                    )
                }
            }

            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(state.emergencyContacts) { contact ->
                    SafePathCard(
                        modifier = Modifier.width(150.dp),
                        backgroundColor = CardBackground
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(32.dp)
                                    .clip(CircleShape)
                                    .background(if (contact.isPrimary) DarkBurgundy else SurfaceVariant),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = contact.name.take(1).uppercase(),
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                    color = PrimaryText
                                )
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                            Column {
                                Text(
                                    text = contact.name,
                                    style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                                    color = PrimaryText,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = contact.relationship,
                                    style = MaterialTheme.typography.labelSmall.copy(color = MutedText),
                                    maxLines = 1
                                )
                            }
                        }
                        if (contact.isPrimary) {
                            Spacer(modifier = Modifier.height(8.dp))
                            SafePathBadge(
                                text = "PRIMARY",
                                containerColor = DarkBurgundy,
                                contentColor = SoftPink
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // 7. HONEST KOLKATA SAFETY DATA STATUS CARD
            SafePathCard(
                onClick = onNavigateToSafetyDashboard,
                backgroundColor = CardBackground,
                borderColor = BorderColor
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.Top
                ) {
                    Icon(
                        imageVector = Icons.Default.Shield,
                        contentDescription = null,
                        tint = WarningAmber,
                        modifier = Modifier.size(24.dp)
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Kolkata Safety Intelligence",
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                color = PrimaryText
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            SafePathBadge(
                                text = "PREVIEW",
                                containerColor = SurfaceVariant,
                                contentColor = WarningAmber
                            )
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Safety prediction features are architected for backend ML model integration. Community reports and police monitored zones are active.",
                            style = MaterialTheme.typography.bodySmall.copy(color = SecondaryText)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // 8. NEARBY EMERGENCY SERVICES
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Nearby Safety Services",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                    color = PrimaryText
                )
                TextButton(onClick = onNavigateToEmergencyServices) {
                    Text(
                        text = "View All",
                        style = MaterialTheme.typography.bodySmall.copy(color = SoftPink)
                    )
                }
            }

            Column(
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                state.nearbyServices.forEach { svc ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(SafePathShapes.medium)
                            .background(CardBackground)
                            .border(1.dp, BorderColor, SafePathShapes.medium)
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.weight(1f)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(CircleShape)
                                    .background(SurfaceVariant),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.LocalPolice,
                                    contentDescription = null,
                                    tint = PrimaryRed,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Text(
                                    text = svc.name,
                                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                                    color = PrimaryText,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = svc.address,
                                    style = MaterialTheme.typography.bodySmall.copy(color = MutedText),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                        SafePathBadge(
                            text = svc.phoneNumber,
                            containerColor = DarkBurgundy,
                            contentColor = SoftPink
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // 9. COMMUNITY INCIDENT REPORTS SNAPSHOT
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Recent Community Alerts",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                    color = PrimaryText
                )
                TextButton(onClick = onNavigateToReports) {
                    Text(
                        text = "View Map",
                        style = MaterialTheme.typography.bodySmall.copy(color = SoftPink)
                    )
                }
            }

            Column(
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                state.nearbyReports.forEach { report ->
                    SafePathCard(
                        backgroundColor = CardBackground,
                        borderColor = BorderColor,
                        onClick = onNavigateToReports
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            SafePathBadge(
                                text = report.category.displayName.uppercase(),
                                containerColor = DarkBurgundy,
                                contentColor = SoftPink
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "• ${report.verificationCount} verified",
                                style = MaterialTheme.typography.labelSmall.copy(color = SuccessGreen)
                            )
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = report.description,
                            style = MaterialTheme.typography.bodyMedium.copy(color = PrimaryText),
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = report.address,
                            style = MaterialTheme.typography.bodySmall.copy(color = MutedText),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(32.dp))
        }
    }
}
