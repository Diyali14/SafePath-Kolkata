package com.safepath.kolkata.feature.profile

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.LocationCity
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.safepath.kolkata.core.designsystem.*

@Composable
fun EditProfileScreen(
    onNavigateBack: () -> Unit,
    viewModel: ProfileViewModel
) {
    val state by viewModel.editFormState.collectAsState()

    LaunchedEffect(state.isSuccess) {
        if (state.isSuccess) {
            onNavigateBack()
        }
    }

    Scaffold(
        containerColor = PrimaryBackground,
        topBar = {
            SafePathTopAppBar(
                title = "Edit Profile",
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
                value = state.fullName,
                onValueChange = viewModel::onEditNameChange,
                label = "Full Name",
                leadingIcon = Icons.Default.Person
            )

            Spacer(modifier = Modifier.height(16.dp))

            SafePathTextField(
                value = state.phone,
                onValueChange = viewModel::onEditPhoneChange,
                label = "Phone Number",
                leadingIcon = Icons.Default.Phone
            )

            Spacer(modifier = Modifier.height(16.dp))

            SafePathTextField(
                value = state.city,
                onValueChange = { },
                label = "Primary City (Initial Configuration: Kolkata)",
                leadingIcon = Icons.Default.LocationCity,
                readOnly = true
            )

            if (state.errorMessage != null) {
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = state.errorMessage!!,
                    style = MaterialTheme.typography.bodySmall.copy(color = ErrorRed)
                )
            }

            Spacer(modifier = Modifier.height(32.dp))

            SafePathButton(
                text = "Save Profile",
                onClick = viewModel::saveProfile,
                isLoading = state.isLoading
            )
        }
    }
}
