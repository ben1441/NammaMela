package com.example.nammamela

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.example.nammamela.ui.NammaMelaApp
import com.example.nammamela.ui.theme.NammaMelaTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            NammaMelaTheme {
                NammaMelaApp()
            }
        }
    }
}