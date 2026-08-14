package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.Crossfade
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import com.example.ui.screens.ActivationScreen
import com.example.ui.screens.DashboardScreen
import com.example.ui.theme.MyApplicationTheme

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            MyApplicationTheme {
                var isActivated by remember {
                    mutableStateOf(AminoApplication.instance.preferencesManager.isActivated)
                }

                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    Crossfade(
                        targetState = isActivated,
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding),
                        label = "main_content_crossfade"
                    ) { activated ->
                        if (activated) {
                            DashboardScreen()
                        } else {
                            ActivationScreen(
                                onActivated = {
                                    isActivated = true
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}
