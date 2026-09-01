package com.ardatuncay.focusassist

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import com.ardatuncay.focusassist.ui.navigation.FocusAssistNavHost
import com.ardatuncay.focusassist.ui.theme.FocusAssistTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            FocusAssistTheme {
                Surface(modifier = Modifier.fillMaxSize()) {
                    FocusAssistNavHost(app = application as FocusAssistApplication)
                }
            }
        }
    }
}
