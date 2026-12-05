package com.quadai.shield

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.quadai.shield.ui.analyze.AnalyzeRoute
import com.quadai.shield.ui.theme.QuadShieldTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            QuadShieldTheme {
                AnalyzeRoute()
            }
        }
    }
}
