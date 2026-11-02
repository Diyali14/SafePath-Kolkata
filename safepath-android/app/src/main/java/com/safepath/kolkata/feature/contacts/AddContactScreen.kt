package com.safepath.kolkata.feature.contacts

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.safepath.kolkata.core.designsystem.*
import com.safepath.kolkata.feature.emergency.EmergencyViewModel

@Composable
fun AddContactScreen(
    onNavigateBack: () -> Unit,
    onContactSaved: () -> Unit,
    viewModel: EmergencyViewModel
) {
    val state by viewModel.contactFormState.collectAsState()

    LaunchedEffect(state.isSuccess) {
        if (state.isSuccess) {
            viewModel.resetContactForm()
            onContactSaved()
        }
    }

    Scaffold(
        containerColor = PrimaryBackground,
        topBar = {
            SafePathTopAppBar(
                title = if (state.id == null) "Add Trusted Contact" else "Edit Contact",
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
            SafePathTextField(
                value = state.name,
                onValueChange = viewModel::onContactNameChange,
                label = "Full Name",
                placeholder = "e.g. Sampa Sen",
                leadingIcon = Icons.Default.Person
            )

            Spacer(modifier = Modifier.height(16.dp))

            SafePathTextField(
                value = state.phone,
                onValueChange = viewModel::onContactPhoneChange,
                label = "Mobile Number (10 digits)",
                placeholder = "e.g. 9830012345",
                leadingIcon = Icons.Default.Phone,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone)
            )

            Spacer(modifier = Modifier.height(16.dp))

            SafePathTextField(
                value = state.relationship,
                onValueChange = viewModel::onContactRelationshipChange,
                label = "Relationship",
                placeholder = "e.g. Mother, Sister, Friend, Colleague"
            )

            Spacer(modifier = Modifier.height(20.dp))

            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                Checkbox(
                    checked = state.isPrimary,
                    onCheckedChange = viewModel::onContactPrimaryChange,
                    colors = CheckboxDefaults.colors(
                        checkedColor = PrimaryRed,
                        uncheckedColor = BorderColor
                    )
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Set as Primary Emergency Contact",
                    style = MaterialTheme.typography.bodyMedium.copy(color = PrimaryText)
                )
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
                text = "Save Contact",
                onClick = viewModel::saveContact,
                isLoading = state.isLoading
            )
        }
    }
}
