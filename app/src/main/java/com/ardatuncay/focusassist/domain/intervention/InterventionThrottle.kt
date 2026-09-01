package com.ardatuncay.focusassist.domain.intervention

/**
 * Aynı dağıtıcı uygulama için art arda bildirim spamlemeyi önler. Servis kodundan bağımsız, saf
 * Kotlin — bellekte tutuluyor (servis her başladığında sıfırlanıyor, kalıcı olması gerekmiyor).
 * [clock] test edilebilirlik için enjekte edilebilir (varsayılan: gerçek sistem saati).
 */
class InterventionThrottle(private val clock: () -> Long = System::currentTimeMillis) {

    private val lastInterventionAtByPackage = mutableMapOf<String, Long>()

    /**
     * true dönerse çağıran taraf müdahale gösterebilir (ve bu an son müdahale zamanı olarak kaydedilir).
     * false dönerse [cooldownMillis] henüz dolmamış demektir, hiçbir yan etki oluşmaz.
     */
    fun shouldIntervene(packageName: String, cooldownMillis: Long): Boolean {
        val now = clock()
        val last = lastInterventionAtByPackage[packageName]
        if (last != null && now - last < cooldownMillis) return false
        lastInterventionAtByPackage[packageName] = now
        return true
    }
}
