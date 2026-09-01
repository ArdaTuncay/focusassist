package com.ardatuncay.focusassist.domain.intervention

/**
 * Faz 3'te sadece 3 hazır ton seçeneği var (kural-tabanlı, öğrenen/kişiselleşen algoritma YOK —
 * roadmap.md'de bu açıkça v2'ye ertelenmiş). Varsayılan GENTLE: agresif olmayan, düşük sıklıklı.
 */
enum class InterventionTone(val displayLabel: String) {
    GENTLE("Nazik"),
    DIRECT("Kısa ve net"),
    PLAYFUL("Esprili");

    companion object {
        val DEFAULT = GENTLE

        fun fromStorageValue(value: String?): InterventionTone =
            entries.firstOrNull { it.name == value } ?: DEFAULT
    }
}
