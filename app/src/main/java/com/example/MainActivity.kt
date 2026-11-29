package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ui.navigation.MrcabaasNavGraph
import com.example.ui.theme.MrcabaasTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val container = (application as MrcabaasApplication).container
        val authRepository = container.authRepository
        val platformRepository = container.platformRepository

        setContent {
            val darkOverride by authRepository.darkModeOverride.collectAsStateWithLifecycle(
                initialValue = null
            )
            val useDarkTheme = darkOverride ?: isSystemInDarkTheme()

            MrcabaasTheme(darkTheme = useDarkTheme) {
                MrcabaasNavGraph(
                    authRepository = authRepository,
                    platformRepository = platformRepository
                )
            }
        }
    }
}
