package com.ardatuncay.focusassist.domain.breakdown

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
