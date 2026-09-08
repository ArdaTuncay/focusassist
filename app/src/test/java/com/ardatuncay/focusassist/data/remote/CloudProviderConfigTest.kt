package com.ardatuncay.focusassist.data.remote

import com.ardatuncay.focusassist.data.remote.claude.ClaudeTaskBreakdownProvider
import com.ardatuncay.focusassist.data.remote.gemini.GeminiTaskBreakdownProvider
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/** [CloudProviderFactory] — hangi sağlayıcının, hangi koşullarda oluşturulduğunu doğrular. */
// Not: bu dosyadaki "sk-ant-something" / "gemini-key" gibi string'ler GERÇEK API anahtarı DEĞİL —
// sadece "boş mu, değil mi" mantığını test etmek için kullanılan sahte/placeholder değerlerdir.
class CloudProviderConfigTest {

    @Test
    fun `GEMINI type with a key returns a GeminiTaskBreakdownProvider`() {
        val provider = CloudProviderFactory.create(
            type = CloudProviderType.GEMINI,
            anthropicApiKey = "sk-ant-something",
            geminiApiKey = "gemini-key"
        )

        assertTrue(provider is GeminiTaskBreakdownProvider)
    }

    @Test
    fun `CLAUDE type with a key returns a ClaudeTaskBreakdownProvider`() {
        val provider = CloudProviderFactory.create(
            type = CloudProviderType.CLAUDE,
            anthropicApiKey = "sk-ant-something",
            geminiApiKey = "gemini-key"
        )

        assertTrue(provider is ClaudeTaskBreakdownProvider)
    }

    @Test
    fun `GEMINI type with a blank key returns null even if anthropic key is present`() {
        val provider = CloudProviderFactory.create(
            type = CloudProviderType.GEMINI,
            anthropicApiKey = "sk-ant-something",
            geminiApiKey = ""
        )

        assertNull(provider)
    }

    @Test
    fun `CLAUDE type with a blank key returns null even if gemini key is present`() {
        val provider = CloudProviderFactory.create(
            type = CloudProviderType.CLAUDE,
            anthropicApiKey = "",
            geminiApiKey = "gemini-key"
        )

        assertNull(provider)
    }

    @Test
    fun `active provider is currently GEMINI (verification-only choice, see CLAUDE_md)`() {
        assertTrue(ACTIVE_CLOUD_PROVIDER == CloudProviderType.GEMINI)
    }
}
