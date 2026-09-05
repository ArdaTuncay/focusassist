package com.ardatuncay.focusassist.domain.timer

/**
 * Güvenilirlik düzeltmesi: uygulama process death sonrası (veya sadece arka plandan) yeniden
 * açıldığında, bellekteki ticker'a değil, kalıcı olarak saklanan (faz, faz başlangıç zamanı, odak/mola
 * süreleri) bilgisine bakarak "gerçek saat - başlangıç saati" hesabıyla doğru anlık durumu yeniden kurar.
 *
 * Odak fazı da mola fazı da tamamen geçmişte kalmışsa (ör. kullanıcı ertesi gün açtı) null döner —
 * UI hâlâ zamanlayıcı çalışıyormuş gibi göstermemeli, doğrudan boşta (idle) duruma dönmeli.
 */
object TimerStateReconstructor {

    fun reconstruct(
        persistedPhase: TimerPhase,
        phaseStartedAtMillis: Long,
        focusDurationMillis: Long,
        breakDurationMillis: Long,
        isPaused: Boolean = false,
        pausedRemainingMillis: Long? = null,
        nowMillis: Long = System.currentTimeMillis()
    ): TimerState? {
        val phaseDuration = if (persistedPhase == TimerPhase.FOCUS) focusDurationMillis else breakDurationMillis

        // design-mockup karşılaştırma turu: duraklatılmışken duvar saatine HİÇ bakılmıyor — aksi
        // halde duraklatılmış süre de "geçmiş" sayılır, kullanıcı geri döndüğünde zamanlayıcı
        // duraklatmadan önce olduğundan çok daha az kalan süreyle karşılaşırdı.
        if (isPaused) {
            return TimerState(
                phase = persistedPhase,
                totalDurationMillis = phaseDuration,
                remainingMillis = (pausedRemainingMillis ?: phaseDuration).coerceIn(0, phaseDuration)
            )
        }

        val elapsed = (nowMillis - phaseStartedAtMillis).coerceAtLeast(0)

        if (elapsed < phaseDuration) {
            return TimerState(
                phase = persistedPhase,
                totalDurationMillis = phaseDuration,
                remainingMillis = phaseDuration - elapsed
            )
        }

        // Bu faz bitmiş. FOCUS bittiyse mola fazına kayarak yeniden hesapla (kaskad); BREAK bittiyse idle.
        return when (persistedPhase) {
            TimerPhase.FOCUS -> reconstruct(
                persistedPhase = TimerPhase.BREAK,
                phaseStartedAtMillis = phaseStartedAtMillis + focusDurationMillis,
                focusDurationMillis = focusDurationMillis,
                breakDurationMillis = breakDurationMillis,
                nowMillis = nowMillis
            )
            TimerPhase.BREAK -> null
        }
    }
}
