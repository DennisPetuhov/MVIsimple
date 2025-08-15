package com.example.mvisimple

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.example.mvisimple.ui.MainScreen
import com.example.mvisimple.ui.theme.MVIsimpleTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MVIsimpleTheme {
                MainScreen()
            }
        }
    }
}