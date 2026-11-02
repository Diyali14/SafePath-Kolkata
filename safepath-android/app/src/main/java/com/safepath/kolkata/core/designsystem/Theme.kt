package com.safepath.kolkata.core.designsystem

import android.app.Activity
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

private val DarkColorScheme = darkColorScheme(
    primary = PrimaryRed,
    onPrimary = PrimaryText,
    primaryContainer = DarkBurgundy,
    onPrimaryContainer = SoftPink,
    secondary = SoftPink,
    onSecondary = PrimaryBackground,
    secondaryContainer = CardBackground,
    onSecondaryContainer = PrimaryText,
    tertiary = InfoBlue,
    onTertiary = PrimaryText,
    background = PrimaryBackground,
    onBackground = PrimaryText,
    surface = CardBackground,
    onSurface = PrimaryText,
    surfaceVariant = SurfaceVariant,
    onSurfaceVariant = SecondaryText,
    outline = BorderColor,
    outlineVariant = BorderColor,
    error = ErrorRed,
    onError = PrimaryText
)

@Composable
fun SafePathTheme(
    content: @Composable () -> Unit
) {
    val colorScheme = DarkColorScheme
    val view = LocalView.current

    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window
            if (window != null) {
                window.statusBarColor = PrimaryBackground.toArgb()
                window.navigationBarColor = PrimaryBackground.toArgb()
                val insetsController = WindowCompat.getInsetsController(window, view)
                insetsController.isAppearanceLightStatusBars = false
                insetsController.isAppearanceLightNavigationBars = false
            }
        }
    }

    CompositionLocalProvider(
        LocalSpacing provides SafePathSpacing()
    ) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = SafePathTypography,
            shapes = SafePathShapes,
            content = content
        )
    }
}
