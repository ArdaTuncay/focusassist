package com.ardatuncay.focusassist.service

import android.app.usage.UsageEvents
import android.app.usage.UsageStatsManager
import android.util.Log

data class DistractionEvent(
    val packageName: String,
    /** UsageEvents'in bildirdiği, uygulamanın öne geçtiği gerçek zaman damgası. */
    val eventTimestampMillis: Long,
    /** Bu servisin olayı fark ettiği an (polling nedeniyle eventTimestampMillis'ten sonra). */
    val detectedAtMillis: Long
) {
    /** Faz 0 spike ölçümü: "TikTok açıldı -> kaç saniyede tepki" sorusunun cevabı. */
    val latencyMillis: Long get() = detectedAtMillis - eventTimestampMillis
}

/**
 * UsageStatsManager, gerçek zamanlı bir callback API'si SUNMAZ (AccessibilityService'in aksine,
 * bkz. CLAUDE.md Kritik Kısıtlar). Bu yüzden dikkat dağınıklığı algılama, periyodik polling ile
 * yapılır: her [FocusMonitorService.DEFAULT_POLLING_INTERVAL_MS] içinde bir queryEvents() çağrılır.
 * Bu, algılama gecikmesinin teorik üst sınırının polling aralığına eşit olduğu anlamına gelir
 * (ortalama gecikme ~ aralık/2). Ölçülen gerçek gecikmeler [DistractionEvent.latencyMillis] ile
 * loglanır — gerçek cihazda ölçüm için TESTING.md'ye bakın.
 *
 * Faz 3: dağıtıcı uygulama listesi artık sabit değil, [distractingPackagesProvider] her poll'da
 * çağrılıyor (Room'dan okunuyor) — kullanıcı listeyi düzenlediğinde servisi yeniden başlatmasına
 * gerek kalmıyor.
 */
class DistractionDetector(
    private val usageStatsManager: UsageStatsManager,
    private val distractingPackagesProvider: suspend () -> Set<String>
) {
    private var lastQueriedUntilMillis: Long = System.currentTimeMillis()

    /**
     * [lastQueriedUntilMillis] ile şimdi arasındaki foreground geçişlerini tarar.
     * Aralıkta birden fazla dağıtıcı uygulama açılmışsa en sonuncusunu döndürür.
     */
    suspend fun pollForDistraction(): DistractionEvent? {
        val distractingPackages = distractingPackagesProvider()
        if (distractingPackages.isEmpty()) return null

        val now = System.currentTimeMillis()
        val queryFrom = lastQueriedUntilMillis
        lastQueriedUntilMillis = now

        val events = usageStatsManager.queryEvents(queryFrom, now)
        val event = UsageEvents.Event()
        var latestMatch: DistractionEvent? = null

        while (events.hasNextEvent()) {
            events.getNextEvent(event)
            @Suppress("DEPRECATION") // MOVE_TO_FOREGROUND, ACTIVITY_RESUMED ile aynı değere sahip; minSdk 26 uyumluluğu için kullanılıyor.
            val isForegroundEvent = event.eventType == UsageEvents.Event.MOVE_TO_FOREGROUND
            if (isForegroundEvent && event.packageName in distractingPackages) {
                latestMatch = DistractionEvent(
                    packageName = event.packageName,
                    eventTimestampMillis = event.timeStamp,
                    detectedAtMillis = now
                )
            }
        }

        latestMatch?.let {
            Log.d(
                TAG,
                "Dağıtıcı uygulama algılandı: ${it.packageName}, " +
                    "gecikme=${it.latencyMillis}ms (event=${it.eventTimestampMillis}, detected=${it.detectedAtMillis})"
            )
        }
        return latestMatch
    }

    companion object {
        private const val TAG = "FocusAssist/DistractionDetector"
    }
}
