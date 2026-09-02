package com.ardatuncay.focusassist.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Tek satırlık tercih tablosu (id her zaman SINGLETON_ID). Ayrı bir key-value tablosu yerine
 * bu basit yaklaşım tercih edildi çünkü v1'de sadece birkaç sabit tercih var.
 *
 * nudgePollingIntervalSeconds KASITLI OLARAK KULLANILMIYOR ve DOKUNULMADI — FocusMonitorService hâlâ
 * sabit 3sn kullanıyor (bkz. CLAUDE.md "Bekleyen Kararlar"). Bu alan polling aralığıyla ilgili;
 * interventionCooldownMinutes ise TAMAMEN FARKLI bir kavram (aynı uygulama için art arda bildirim
 * spamlemeyi önleyen throttle) — ikisini birbirine karıştırma.
 */
@Entity(tableName = "user_preferences")
data class UserPreferencesEntity(
    @PrimaryKey val id: Int = SINGLETON_ID,
    val distractionNudgesEnabled: Boolean = true,
    val nudgePollingIntervalSeconds: Int = 3,
    // Faz 4: kullanıcı Ayarlar'dan serbestçe değiştirebiliyor (Tiimo'nun "ayarlanamayan mola"
    // şikayetinden kaçınmak için, bkz. research-report.md). Sabit 25/5 Pomodoro DEĞİL, varsayılan.
    val focusDurationMinutes: Int = 25,
    val breakDurationMinutes: Int = 5,
    // InterventionTone.name olarak saklanıyor (bkz. domain/intervention/InterventionTone.kt).
    val interventionTone: String = "GENTLE",
    // Aynı dağıtıcı uygulama için iki müdahale arasındaki minimum süre. Varsayılan 5dk:
    // agresif olmayan, düşük sıklıklı (roadmap.md Faz 3 gereksinimi).
    val interventionCooldownMinutes: Int = 5,
    // Faz 5: ilk açılış onboarding akışının gösterilip gösterilmediği. false ise MainActivity
    // onboarding'i açar; onboarding sonunda (veya "Atla" ile) true'ya çevrilir.
    val hasCompletedOnboarding: Boolean = false,
    // ThemePreference.name olarak saklanıyor (bkz. domain/theme/ThemePreference.kt). Varsayılan
    // SYSTEM: mevcut isSystemInDarkTheme() davranışını değiştirmeden korumak için.
    val themePreference: String = "SYSTEM"
) {
    companion object {
        const val SINGLETON_ID = 0
    }
}
