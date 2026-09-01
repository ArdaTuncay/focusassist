package com.ardatuncay.focusassist

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.Modifier
import com.ardatuncay.focusassist.ui.navigation.FocusAssistNavHost
import com.ardatuncay.focusassist.ui.theme.FocusAssistTheme

class MainActivity : ComponentActivity() {

    // Bildirimdeki "Göreve dön" aksiyonu bu intent extra'sıyla Odak sekmesini açtırıyor.
    // MutableState kullanılıyor ki uygulama zaten açıkken (onNewIntent) de Compose tarafı tepki versin.
    private val openFocusRequested = mutableStateOf(false)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        openFocusRequested.value = intent?.getBooleanExtra(EXTRA_OPEN_FOCUS, false) == true
        setContent {
            FocusAssistTheme {
                Surface(modifier = Modifier.fillMaxSize()) {
                    FocusAssistNavHost(
                        app = application as FocusAssistApplication,
                        openFocusRequested = openFocusRequested
                    )
                }
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        if (intent.getBooleanExtra(EXTRA_OPEN_FOCUS, false)) {
            openFocusRequested.value = true
        }
    }

    companion object {
        const val EXTRA_OPEN_FOCUS = "open_focus"
    }
}
