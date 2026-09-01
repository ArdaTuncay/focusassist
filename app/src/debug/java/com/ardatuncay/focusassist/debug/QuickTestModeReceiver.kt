package com.ardatuncay.focusassist.debug

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.ardatuncay.focusassist.domain.timer.QuickTestMode

/**
 * Sadece debug build'de var olan bir bileşen (app/src/debug kaynak seti) — release APK'sinin
 * manifest'inde bu receiver hiç yer almaz, derlenmez bile. adb ile fiziksel cihaz testlerinde
 * odak/mola sürelerini saniyelere zorlamak için kullanılır (bkz. TESTING.md "Otomatik Test
 * Sonuçları" ve `QuickTestMode.kt`).
 *
 * Kullanım:
 *   adb shell am broadcast -a com.ardatuncay.focusassist.debug.ENABLE_QUICK_TEST \
 *     --es focus_seconds 30 --es break_seconds 30 -p com.ardatuncay.focusassist
 *   adb shell am broadcast -a com.ardatuncay.focusassist.debug.DISABLE_QUICK_TEST \
 *     -p com.ardatuncay.focusassist
 */
class QuickTestModeReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        when (intent.action) {
            ACTION_ENABLE -> {
                val focusSeconds = intent.getStringExtra(EXTRA_FOCUS_SECONDS)?.toLongOrNull() ?: 30L
                val breakSeconds = intent.getStringExtra(EXTRA_BREAK_SECONDS)?.toLongOrNull() ?: 30L
                QuickTestMode.enable(focusSeconds * 1_000L, breakSeconds * 1_000L)
            }
            ACTION_DISABLE -> QuickTestMode.disable()
        }
    }

    companion object {
        const val ACTION_ENABLE = "com.ardatuncay.focusassist.debug.ENABLE_QUICK_TEST"
        const val ACTION_DISABLE = "com.ardatuncay.focusassist.debug.DISABLE_QUICK_TEST"
        const val EXTRA_FOCUS_SECONDS = "focus_seconds"
        const val EXTRA_BREAK_SECONDS = "break_seconds"
    }
}
