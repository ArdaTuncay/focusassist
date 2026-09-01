package com.ardatuncay.focusassist.data.remote

import com.ardatuncay.focusassist.data.remote.claude.ClaudeTaskBreakdownProvider
import com.ardatuncay.focusassist.data.remote.gemini.GeminiTaskBreakdownProvider
import com.ardatuncay.focusassist.domain.breakdown.TaskBreakdownProvider

/**
 * Hangi bulut LLM sağlayıcısının aktif olduğunu kontrol eden TEK yer. Claude'a geri dönmek veya
 * ileride ikisi arasında seçim sunmak istersen sadece [ACTIVE_CLOUD_PROVIDER] değerini değiştirmen
 * yeterli — [FocusAssistApplication] ve testler bu tek satırdan besleniyor.
 *
 * Şu an GEMINI seçili: ücretsiz, kredi kartı gerektirmiyor, tüm görev parçalama akışını (network ->
 * JSON parse -> cache -> UI -> fallback) maliyetsiz uçtan uca doğrulamak için — bkz. CLAUDE.md
 * "Yeni Kararlar" (gizlilik notu dahil). ClaudeTaskBreakdownProvider'a DOKUNULMADI, hâlâ tam
 * çalışır durumda; sadece şu an varsayılan olarak seçilen o değil.
 */
enum class CloudProviderType { CLAUDE, GEMINI }

val ACTIVE_CLOUD_PROVIDER: CloudProviderType = CloudProviderType.GEMINI

/**
 * Saf Kotlin, Android'e bağımsız fabrika — [FocusAssistApplication] içindeki tek satırlık binding'i
 * unit test edilebilir kılmak için ayrıldı (bkz. `CloudProviderConfigTest`).
 */
object CloudProviderFactory {
    fun create(
        type: CloudProviderType,
        anthropicApiKey: String,
        geminiApiKey: String
    ): TaskBreakdownProvider? = when (type) {
        CloudProviderType.CLAUDE -> anthropicApiKey.takeIf { it.isNotBlank() }
            ?.let { key -> ClaudeTaskBreakdownProvider(apiKey = key) }
        CloudProviderType.GEMINI -> geminiApiKey.takeIf { it.isNotBlank() }
            ?.let { key -> GeminiTaskBreakdownProvider(apiKey = key) }
    }
}
