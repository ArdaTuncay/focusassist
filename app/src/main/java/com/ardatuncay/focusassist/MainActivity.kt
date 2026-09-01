package com.ardatuncay.focusassist

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.Modifier
import androidx.core.content.ContextCompat
import com.ardatuncay.focusassist.ui.navigation.FocusAssistNavHost
import com.ardatuncay.focusassist.ui.theme.FocusAssistTheme

class MainActivity : ComponentActivity() {

    // Bildirimdeki "Göreve dön" aksiyonu bu intent extra'sıyla Odak sekmesini açtırıyor.
    // MutableState kullanılıyor ki uygulama zaten açıkken (onNewIntent) de Compose tarafı tepki versin.
    private val openFocusRequested = mutableStateOf(false)

    // Android 13+ (API 33) POST_NOTIFICATIONS runtime izni istemeden hiçbir bildirim (dikkat
    // dağınıklığı hatırlatması, "Odak modu aktif", "Mola bitti") kullanıcıya gösterilmez — sessizce
    // engellenir. Bu, fiziksel cihaz testinde (bkz. TESTING.md "Otomatik Test Sonuçları")
    // keşfedildi: izin hiç istenmiyordu. Basit bir launch-time istek yeterli, karmaşık bir
    // "neden gerekli" açıklama ekranı v1 kapsamı dışı.
    private val notificationPermissionLauncher =
        registerForActivityResult(ActivityResultContracts.RequestPermission()) { /* sonuç UI'da ayrıca kontrol edilmiyor */ }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        openFocusRequested.value = intent?.getBooleanExtra(EXTRA_OPEN_FOCUS, false) == true
        requestNotificationPermissionIfNeeded()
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

    private fun requestNotificationPermissionIfNeeded() {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) return
        val alreadyGranted = ContextCompat.checkSelfPermission(
            this,
            Manifest.permission.POST_NOTIFICATIONS
        ) == PackageManager.PERMISSION_GRANTED
        if (!alreadyGranted) {
            notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
    }

    companion object {
        const val EXTRA_OPEN_FOCUS = "open_focus"
    }
}
