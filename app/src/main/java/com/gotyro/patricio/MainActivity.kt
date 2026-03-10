package com.gotyro.patricio

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.navigation.compose.rememberNavController
import com.gotyro.patricio.presentation.navigation.NavigationWrapper
import com.gotyro.patricio.ui.theme.PatricioTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            PatricioTheme {
                val navController = rememberNavController()
                NavigationWrapper(navController)
            }
        }
    }
}



