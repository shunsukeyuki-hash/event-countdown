package com.example.eventcountdown

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.example.eventcountdown.ui.navigation.AppNavigation
import com.example.eventcountdown.ui.theme.EventCountdownTheme

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            EventCountdownTheme {
                AppNavigation()
            }
        }
    }
}
