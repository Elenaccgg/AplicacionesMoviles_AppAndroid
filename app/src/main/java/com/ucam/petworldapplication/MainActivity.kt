package com.ucam.petworldapplication

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.ucam.petworldapplication.ui.navegacion.NavegacionApp
import com.ucam.petworldapplication.ui.theme.PetWorldApplicationTheme
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            PetWorldApplicationTheme {
                NavegacionApp()
            }
        }
    }
}