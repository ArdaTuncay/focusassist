package com.ardatuncay.focusassist.domain.breakdown

import java.util.Locale

private val taskTitleLocale = Locale.forLanguageTag("tr")

// Önbellek ve Türkçe kurallar, cihaz dilinden bağımsız olarak I/ı ve İ/i eşleşmelerini korur.
internal fun normalizeTaskTitle(title: String): String = title.trim().lowercase(taskTitleLocale)

/**
 * Bir görevi somut mikro adımlara bölen kaynak soyutlaması. Bulut LLM (ClaudeTaskBreakdownProvider)
 * ve yerel kural motoru (LocalRuleBreakdownProvider) aynı arayüzü uygular; ileride farklı bir LLM
 * sağlayıcıya geçmek sadece yeni bir implementasyon eklemeyi gerektirir.
 */
interface TaskBreakdownProvider {
    /** Başarısız olursa exception fırlatır (ör. ağ hatası, geçersiz anahtar) — çağıran taraf yakalayıp fallback uygulamalı. */
    suspend fun breakDown(taskTitle: String): TaskBreakdownResult
}

enum class BreakdownSource { CLOUD, LOCAL }

data class MicroStep(val order: Int, val text: String)

data class TaskBreakdownResult(
    val steps: List<MicroStep>,
    val source: BreakdownSource
)
