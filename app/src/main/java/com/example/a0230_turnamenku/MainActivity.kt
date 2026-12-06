package com.example.a0230_turnamenku

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.example.a0230_turnamenku.ui.navigation.AppNavHost
import com.example.a0230_turnamenku.ui.theme._0230_TurnamenKuTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            _0230_TurnamenKuTheme {
                AppNavHost()
            }
        }
    }
}
