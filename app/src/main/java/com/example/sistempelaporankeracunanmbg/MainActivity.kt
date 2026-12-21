package com.example.sistempelaporankeracunanmbg

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.example.sistempelaporankeracunanmbg.ui.navigation.MbgNavHost
import com.example.sistempelaporankeracunanmbg.ui.theme.SistemPelaporanKeracunanMBGTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val appContainer = (application as MbgApplication).container
        setContent {
            SistemPelaporanKeracunanMBGTheme {
                MbgNavHost(appContainer = appContainer)
            }
        }
    }
}
