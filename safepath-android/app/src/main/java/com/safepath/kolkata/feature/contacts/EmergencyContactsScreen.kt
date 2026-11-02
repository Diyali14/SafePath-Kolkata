package com.safepath.kolkata.feature.contacts

import androidx.compose.foundation.background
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
import androidx.compose.ui.unit.dp
import com.safepath.kolkata.core.designsystem.*
import com.safepath.kolkata.domain.model.EmergencyContact
import com.safepath.kolkata.feature.emergency.EmergencyViewModel

@Composable
fun EmergencyContactsScreen(
    onNavigateBack: () -> Unit,
    onNavigateToAddContact: () -> Unit,
    onNavigateToEditContact: (EmergencyContact) -> Unit,
    viewModel: EmergencyViewModel
) {
    val state by viewModel.uiState.collectAsState()

    Scaffold(
        containerColor = PrimaryBackground,
        topBar = {
            SafePathTopAppBar(
                title = "Emergency Contacts",
                onBackClick = onNavigateBack
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = {
                    viewModel.resetContactForm()
                    onNavigateToAddContact()
                },
                containerColor = PrimaryRed,
                contentColor = PrimaryText,
                shape = CircleShape
            ) {
                Icon(imageVector = Icons.Default.Add, contentDescription = "Add Contact")
            }
        }
    ) { padding ->
        if (state.contacts.isEmpty()) {
            SafePathEmptyView(
                title = "No Emergency Contacts",
                message = "Add trusted family or friends who should be immediately alerted when SOS is triggered in Kolkata.",
                actionButtonText = "Add Contact",
                onActionClick = {
                    viewModel.resetContactForm()
                    onNavigateToAddContact()
                },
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
                item {
                    Text(
                        text = "Alerts will dispatch your live coordinates to these trusted people during an SOS trigger.",
                        style = MaterialTheme.typography.bodySmall.copy(color = SecondaryText)
                    )
                }

                items(state.contacts) { contact ->
                    SafePathCard(
                        backgroundColor = CardBackground,
                        borderColor = if (contact.isPrimary) PrimaryRed else BorderColor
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
                                Box(
                                    modifier = Modifier
                                        .size(44.dp)
                                        .clip(CircleShape)
                                        .background(if (contact.isPrimary) DarkBurgundy else SurfaceVariant),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = contact.name.take(1).uppercase(),
                                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                        color = PrimaryText
                                    )
                                }

                                Spacer(modifier = Modifier.width(12.dp))

                                Column {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Text(
                                            text = contact.name,
                                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                                            color = PrimaryText
                                        )
                                        if (contact.isPrimary) {
                                            Spacer(modifier = Modifier.width(8.dp))
                                            SafePathBadge(
                                                text = "PRIMARY",
                                                containerColor = DarkBurgundy,
                                                contentColor = SoftPink
                                            )
                                        }
                                    }
                                    Spacer(modifier = Modifier.height(2.dp))
                                    Text(
                                        text = "${contact.formattedPhone} • ${contact.relationship}",
                                        style = MaterialTheme.typography.bodySmall.copy(color = SecondaryText)
                                    )
                                }
                            }

                            Row {
                                if (!contact.isPrimary) {
                                    IconButton(onClick = { viewModel.setPrimaryContact(contact.id) }) {
                                        Icon(
                                            imageVector = Icons.Default.StarBorder,
                                            contentDescription = "Set Primary",
                                            tint = SecondaryText
                                        )
                                    }
                                }

                                IconButton(onClick = {
                                    viewModel.prepareEditContact(contact)
                                    onNavigateToEditContact(contact)
                                }) {
                                    Icon(
                                        imageVector = Icons.Default.Edit,
                                        contentDescription = "Edit",
                                        tint = SoftPink
                                    )
                                }

                                IconButton(onClick = { viewModel.deleteContact(contact.id) }) {
                                    Icon(
                                        imageVector = Icons.Default.DeleteOutline,
                                        contentDescription = "Delete",
                                        tint = ErrorRed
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
