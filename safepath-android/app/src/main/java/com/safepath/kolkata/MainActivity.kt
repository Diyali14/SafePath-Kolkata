package com.safepath.kolkata

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.safepath.kolkata.core.designsystem.SafePathTheme
import com.safepath.kolkata.core.navigation.SafePathMainApp
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            SafePathTheme {
                SafePathMainApp()
            }
        }
    }
}
