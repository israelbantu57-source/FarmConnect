package com.example.farmconnect

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.navigation.compose.rememberNavController
import com.example.farmconnect.navigation.AppNavHost
import com.example.farmconnect.ui.theme.FarmConnectTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            FarmConnectTheme {
                val navController = rememberNavController()
                AppNavHost(navController = navController)
            }
        }
    }
}