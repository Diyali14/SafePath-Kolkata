package com.safepath.kolkata.feature.auth

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Backspace
import androidx.compose.material.icons.filled.Fingerprint
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.LockReset
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.safepath.kolkata.core.designsystem.*

@Composable
fun PinKeypad(
    onDigitClick: (String) -> Unit,
    onDeleteClick: () -> Unit,
    showBiometric: Boolean = false,
    onBiometricClick: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        val rows = listOf(
            listOf("1", "2", "3"),
            listOf("4", "5", "6"),
            listOf("7", "8", "9")
        )

        rows.forEach { row ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                row.forEach { digit ->
                    KeypadButton(text = digit, onClick = { onDigitClick(digit) })
                }
            }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 8.dp),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            // Left action (biometrics or blank)
            if (showBiometric && onBiometricClick != null) {
                Box(
                    modifier = Modifier
                        .size(72.dp)
                        .clip(CircleShape)
                        .clickable(onClick = onBiometricClick),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Fingerprint,
                        contentDescription = "Biometric Unlock",
                        tint = SoftPink,
                        modifier = Modifier.size(36.dp)
                    )
                }
            } else {
                Spacer(modifier = Modifier.size(72.dp))
            }

            KeypadButton(text = "0", onClick = { onDigitClick("0") })

            // Right action (Backspace)
            Box(
                modifier = Modifier
                    .size(72.dp)
                    .clip(CircleShape)
                    .clickable(onClick = onDeleteClick),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Backspace,
                    contentDescription = "Delete",
                    tint = SecondaryText,
                    modifier = Modifier.size(28.dp)
                )
            }
        }
    }
}

@Composable
fun KeypadButton(
    text: String,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .size(72.dp)
            .clip(CircleShape)
            .background(CardBackground)
            .border(1.dp, BorderColor, CircleShape)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.SemiBold),
            color = PrimaryText
        )
    }
}

@Composable
fun PinDots(
    pinLength: Int,
    maxDigits: Int = 4,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.padding(vertical = 24.dp),
        horizontalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        repeat(maxDigits) { index ->
            val isFilled = index < pinLength
            Box(
                modifier = Modifier
                    .size(16.dp)
                    .clip(CircleShape)
                    .background(if (isFilled) PrimaryRed else SurfaceVariant)
                    .border(1.dp, if (isFilled) PrimaryRed else BorderColor, CircleShape)
            )
        }
    }
}

// 1. PIN CREATE SCREEN
@Composable
fun PinCreateScreen(
    onPinCreated: (String) -> Unit,
    viewModel: AuthViewModel
) {
    val state by viewModel.pinState.collectAsState()

    LaunchedEffect(state.enteredPin) {
        if (state.enteredPin.length == 4) {
            val pin = state.enteredPin
            viewModel.clearPinInput()
            onPinCreated(pin)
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
                modifier = Modifier.padding(top = 32.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Lock,
                    contentDescription = null,
                    tint = PrimaryRed,
                    modifier = Modifier.size(48.dp)
                )

                Spacer(modifier = Modifier.height(16.dp))

                Text(
                    text = "Create Security PIN",
                    style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold),
                    color = PrimaryText
                )

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = "Set a 4-digit PIN for quick & safe app unlocking in Kolkata.",
                    style = MaterialTheme.typography.bodyMedium.copy(color = SecondaryText),
                    textAlign = TextAlign.Center
                )

                PinDots(pinLength = state.enteredPin.length)

                if (state.errorMessage != null) {
                    Text(
                        text = state.errorMessage!!,
                        style = MaterialTheme.typography.bodySmall.copy(color = ErrorRed),
                        textAlign = TextAlign.Center
                    )
                }
            }

            PinKeypad(
                onDigitClick = viewModel::onPinDigitEntered,
                onDeleteClick = viewModel::onPinDelete,
                modifier = Modifier.padding(bottom = 16.dp)
            )
        }
    }
}

// 2. PIN CONFIRM SCREEN
@Composable
fun PinConfirmScreen(
    firstPin: String,
    onPinConfirmedSuccess: () -> Unit,
    onNavigateBack: () -> Unit,
    viewModel: AuthViewModel
) {
    val state by viewModel.pinState.collectAsState()

    LaunchedEffect(state.enteredPin) {
        if (state.enteredPin.length == 4) {
            val confirmed = state.enteredPin
            val success = viewModel.saveCreatedPin(firstPin, confirmed)
            if (success) {
                viewModel.clearPinInput()
                onPinConfirmedSuccess()
            } else {
                viewModel.clearPinInput()
            }
        }
    }

    Scaffold(
        containerColor = PrimaryBackground,
        topBar = {
            SafePathTopAppBar(
                title = "Confirm PIN",
                onBackClick = onNavigateBack
            )
        }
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
                modifier = Modifier.padding(top = 16.dp)
            ) {
                Text(
                    text = "Confirm Your PIN",
                    style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold),
                    color = PrimaryText
                )

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = "Re-enter the 4-digit PIN to ensure accurate setup.",
                    style = MaterialTheme.typography.bodyMedium.copy(color = SecondaryText),
                    textAlign = TextAlign.Center
                )

                PinDots(pinLength = state.enteredPin.length)

                if (state.errorMessage != null) {
                    Text(
                        text = state.errorMessage!!,
                        style = MaterialTheme.typography.bodySmall.copy(color = ErrorRed),
                        textAlign = TextAlign.Center
                    )
                }
            }

            PinKeypad(
                onDigitClick = viewModel::onPinDigitEntered,
                onDeleteClick = viewModel::onPinDelete,
                modifier = Modifier.padding(bottom = 16.dp)
            )
        }
    }
}

// 3. PIN UNLOCK SCREEN (Returning User)
@Composable
fun PinUnlockScreen(
    onUnlockSuccess: () -> Unit,
    onNavigateToForgotPin: () -> Unit,
    viewModel: AuthViewModel
) {
    val state by viewModel.pinState.collectAsState()

    LaunchedEffect(state.enteredPin) {
        if (state.enteredPin.length == 4) {
            viewModel.unlockWithPin()
        }
    }

    LaunchedEffect(state.isSuccess) {
        if (state.isSuccess) {
            onUnlockSuccess()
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
                modifier = Modifier.padding(top = 32.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Lock,
                    contentDescription = null,
                    tint = PrimaryRed,
                    modifier = Modifier.size(48.dp)
                )

                Spacer(modifier = Modifier.height(16.dp))

                Text(
                    text = "SafePath Kolkata",
                    style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold),
                    color = PrimaryText
                )

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = "Enter your 4-digit security PIN to unlock",
                    style = MaterialTheme.typography.bodyMedium.copy(color = SecondaryText)
                )

                PinDots(pinLength = state.enteredPin.length)

                if (state.isLockedOut) {
                    SafePathCard(
                        backgroundColor = DarkBurgundy,
                        borderColor = ErrorRed,
                        modifier = Modifier.padding(horizontal = 16.dp)
                    ) {
                        Text(
                            text = "Security Lockout Active",
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                            color = PrimaryText
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Too many failed attempts. Try again in ${state.remainingLockoutSeconds}s or use account recovery below.",
                            style = MaterialTheme.typography.bodySmall.copy(color = PrimaryText)
                        )
                    }
                } else if (state.errorMessage != null) {
                    Text(
                        text = state.errorMessage!!,
                        style = MaterialTheme.typography.bodySmall.copy(color = ErrorRed),
                        textAlign = TextAlign.Center
                    )
                }
            }

            Column(
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                PinKeypad(
                    onDigitClick = { if (!state.isLockedOut) viewModel.onPinDigitEntered(it) },
                    onDeleteClick = { if (!state.isLockedOut) viewModel.onPinDelete() },
                    showBiometric = true,
                    onBiometricClick = viewModel::unlockWithBiometrics,
                    modifier = Modifier.padding(bottom = 8.dp)
                )

                TextButton(
                    onClick = onNavigateToForgotPin,
                    modifier = Modifier.padding(bottom = 8.dp)
                ) {
                    Text(
                        text = "Forgot PIN? Recover Account",
                        style = MaterialTheme.typography.bodySmall.copy(color = SoftPink)
                    )
                }
            }
        }
    }
}

// 4. FORGOT PIN / RECOVERY SCREEN
@Composable
fun ForgotPinScreen(
    onNavigateBack: () -> Unit,
    onRecoverySuccess: () -> Unit,
    viewModel: AuthViewModel
) {
    val state by viewModel.recoveryState.collectAsState()

    LaunchedEffect(state.isSuccess) {
        if (state.isSuccess) {
            onRecoverySuccess()
        }
    }

    Scaffold(
        containerColor = PrimaryBackground,
        topBar = {
            SafePathTopAppBar(
                title = "Account & PIN Recovery",
                onBackClick = onNavigateBack
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(24.dp)
        ) {
            Icon(
                imageVector = Icons.Default.LockReset,
                contentDescription = null,
                tint = PrimaryRed,
                modifier = Modifier.size(44.dp)
            )

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = "Secure PIN Recovery",
                style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold),
                color = PrimaryText
            )

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = "Verify your authenticated account to reset your PIN. Guessing attempts are restricted by security policy.",
                style = MaterialTheme.typography.bodyMedium.copy(color = SecondaryText)
            )

            Spacer(modifier = Modifier.height(24.dp))

            SafePathTextField(
                value = state.email,
                onValueChange = viewModel::onRecoveryEmailChange,
                label = "Registered Email Address",
                placeholder = "e.g. ananya.sen@example.com"
            )

            Spacer(modifier = Modifier.height(16.dp))

            SafePathTextField(
                value = state.resetCode,
                onValueChange = viewModel::onRecoveryCodeChange,
                label = "6-Digit Verification Code",
                placeholder = "Enter 6-digit code (e.g. 123456)"
            )

            Spacer(modifier = Modifier.height(16.dp))

            SafePathTextField(
                value = state.newPin,
                onValueChange = viewModel::onRecoveryNewPinChange,
                label = "New 4-Digit Security PIN",
                placeholder = "4 digits"
            )

            Spacer(modifier = Modifier.height(16.dp))

            SafePathTextField(
                value = state.confirmNewPin,
                onValueChange = viewModel::onRecoveryConfirmNewPinChange,
                label = "Confirm New PIN",
                placeholder = "Re-enter 4 digits"
            )

            if (state.errorMessage != null) {
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = state.errorMessage!!,
                    style = MaterialTheme.typography.bodySmall.copy(color = ErrorRed)
                )
            }

            Spacer(modifier = Modifier.height(28.dp))

            SafePathButton(
                text = "Reset Security PIN",
                onClick = viewModel::submitPinRecovery,
                isLoading = state.isLoading
            )
        }
    }
}
