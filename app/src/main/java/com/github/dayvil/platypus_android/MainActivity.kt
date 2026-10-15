package com.github.dayvil.platypus_android

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.github.dayvil.platypus_android.ui.PlatypusApp
import com.github.dayvil.platypus_android.ui.theme.PlatypusTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            PlatypusTheme {
                PlatypusApp()
            }
        }
    }
}
