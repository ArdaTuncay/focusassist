package com.ardatuncay.focusassist.domain.theme

/**
 * design-reference/'teki Claude Design mockup'ında Ayarlar > "Görünüm" bölümü sadece Açık/Koyu
 * gösteriyordu ama bu her zaman uygulamada eksik bir özellikti (bkz. CLAUDE.md) — sistemin kendi
 * tema tercihini takip etmeyi hâlâ desteklemek için üçüncü bir SYSTEM seçeneği eklendi (varsayılan).
 * InterventionTone ile aynı desen: saf Kotlin enum, Entity'de .name olarak String saklanıyor.
 */
enum class ThemePreference(val displayLabel: String) {
    SYSTEM("Sistem"),
    LIGHT("Açık"),
    DARK("Koyu");

    companion object {
        val DEFAULT = SYSTEM

        fun fromStorageValue(value: String?): ThemePreference =
            entries.firstOrNull { it.name == value } ?: DEFAULT
    }
}

/**
 * Saf Kotlin karar mantığı: `isSystemInDarkTheme()` gibi Compose'a bağımlı bir çağrı olmadan unit
 * test edilebilsin diye Theme.kt'deki @Composable'dan ayrıştırıldı (bkz. ThemePreferenceTest).
 */
fun resolveDarkTheme(preference: ThemePreference, systemInDarkTheme: Boolean): Boolean =
    when (preference) {
        ThemePreference.SYSTEM -> systemInDarkTheme
        ThemePreference.LIGHT -> false
        ThemePreference.DARK -> true
    }
