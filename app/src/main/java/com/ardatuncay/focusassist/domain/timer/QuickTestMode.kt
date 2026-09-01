package com.ardatuncay.focusassist.domain.timer

import com.ardatuncay.focusassist.BuildConfig

/**
 * Fiziksel cihaz testlerini hızlandırmak için odak/mola sürelerini birkaç saniyeye zorlayan bir
 * geçit — SADECE debug build'de etkili olabilir. `enable()` release build'de (BuildConfig.DEBUG =
 * false) sessizce no-op'tur, bu yüzden [overrideFocusDurationMillis]/[overrideBreakDurationMillis]
 * release'de HİÇBİR ZAMAN null'dan başka bir değer alamaz. Ayrıca bunu tetikleyen tek yol
 * (`QuickTestModeReceiver`) app/src/debug kaynak setinde yaşıyor — release manifest'inde o
 * bileşen hiç yok. İki bağımsız güvenlik katmanı: kod (BuildConfig.DEBUG) + kaynak seti ayrımı.
 */
object QuickTestMode {
    @Volatile
    var overrideFocusDurationMillis: Long? = null
        private set

    @Volatile
    var overrideBreakDurationMillis: Long? = null
        private set

    fun enable(focusDurationMillis: Long, breakDurationMillis: Long) {
        if (!BuildConfig.DEBUG) return
        overrideFocusDurationMillis = focusDurationMillis
        overrideBreakDurationMillis = breakDurationMillis
    }

    fun disable() {
        overrideFocusDurationMillis = null
        overrideBreakDurationMillis = null
    }
}
