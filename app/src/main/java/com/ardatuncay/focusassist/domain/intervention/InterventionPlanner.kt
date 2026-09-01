package com.ardatuncay.focusassist.domain.intervention

/** [FocusMonitorService]'in Room entity'lerinden eşlediği, planlama için gereken minimal veri. */
data class ActiveFocusSession(val id: Long, val taskTitle: String?)

data class InterventionSettings(
    val nudgesEnabled: Boolean,
    val tone: InterventionTone,
    val cooldownMillis: Long
)

data class InterventionPlan(val sessionId: Long, val content: InterventionContent)

/**
 * Bir dağıtıcı uygulama algılandığında müdahale gösterilip gösterilmeyeceğine ve nasıl bir mesajla
 * gösterileceğine karar veren, Android'e bağımlı olmayan saf mantık. Servis kodundan (FocusMonitorService)
 * ayrı tutuldu ki unit test edilebilsin.
 *
 * Kurallar (roadmap.md Faz 3):
 * - Kullanıcı bildirimleri kapatmışsa müdahale ETME.
 * - Aktif bir FocusSession yoksa müdahale ETME (kullanıcı zaten odaklanmaya çalışmıyorsa rahatsız etmenin anlamı yok).
 * - Aynı uygulama için cooldown dolmadıysa müdahale ETME (throttle).
 */
class InterventionPlanner(private val throttle: InterventionThrottle) {

    fun plan(
        distractingPackageName: String,
        distractingAppLabel: String,
        activeSession: ActiveFocusSession?,
        settings: InterventionSettings
    ): InterventionPlan? {
        if (!settings.nudgesEnabled) return null
        if (activeSession == null) return null
        if (!throttle.shouldIntervene(distractingPackageName, settings.cooldownMillis)) return null

        val content = InterventionMessages.build(settings.tone, distractingAppLabel, activeSession.taskTitle)
        return InterventionPlan(sessionId = activeSession.id, content = content)
    }
}
