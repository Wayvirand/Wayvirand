package com.wayvirand.compteureau

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.getValue
import androidx.compose.ui.graphics.Color
import androidx.lifecycle.compose.collectAsStateWithLifecycle

private val LightColors = lightColorScheme(
    primary = Color(0xFF0277BD),
    onPrimary = Color.White,
    primaryContainer = Color(0xFFCDE9FA),
    onPrimaryContainer = Color(0xFF00344F),
)
private val DarkColors = darkColorScheme(
    primary = Color(0xFF81CFFA),
    onPrimary = Color(0xFF00344F),
    primaryContainer = Color(0xFF004C70),
    onPrimaryContainer = Color(0xFFCDE9FA),
)

class MainActivity : ComponentActivity() {
    private val viewModel: WaterViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MaterialTheme(colorScheme = if (isSystemInDarkTheme()) DarkColors else LightColors) {
                val state by viewModel.state.collectAsStateWithLifecycle()
                WaterScreen(
                    state = state,
                    onAdd = viewModel::addGlass,
                    onRemove = viewModel::removeGlass,
                    onGoalChange = viewModel::changeGoal,
                    onGlassMlChange = viewModel::changeGlassMl,
                )
            }
        }
    }

    override fun onResume() {
        super.onResume()
        viewModel.refreshDate()
    }
}
