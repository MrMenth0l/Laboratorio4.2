package com.example.healthyliving

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.material3.MaterialTheme
import com.example.healthyliving.ui.HealthyLivingScreen

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            // si tienes tu propio Theme, úsalo aquí en lugar de MaterialTheme
            MaterialTheme {
                HealthyLivingScreen()
            }
        }
    }
}