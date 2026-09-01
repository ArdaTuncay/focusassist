package com.ardatuncay.focusassist.data.remote.gemini

import com.ardatuncay.focusassist.domain.breakdown.BreakdownSource
import kotlinx.coroutines.test.runTest
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Protocol
import okhttp3.Response
import okhttp3.ResponseBody.Companion.toResponseBody
import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Test

/**
 * Gerçek ağ çağrısı yapmadan Gemini'nin gerçek REST yanıt şeklini (candidates[].content.parts[].text)
 * doğrulayan testler. Ağ katmanı, gerçek bir sunucuya hiç gitmeyen bir OkHttp Interceptor ile taklit
 * ediliyor — projeye yeni bir mock kütüphanesi eklemeden (bkz. TaskBreakdownRepositoryTest'teki elle
 * yazılmış sahte'ler ile aynı minimalist yaklaşım).
 */
class GeminiTaskBreakdownProviderTest {

    private fun fakeClient(code: Int, body: String): OkHttpClient =
        OkHttpClient.Builder()
            .addInterceptor { chain ->
                Response.Builder()
                    .request(chain.request())
                    .protocol(Protocol.HTTP_1_1)
                    .code(code)
                    .message("test")
                    .body(body.toResponseBody("application/json".toMediaType()))
                    .build()
            }
            .build()

    private val validGeminiResponse = """
        {
          "candidates": [
            {
              "content": {
                "parts": [
                  { "text": "{\"steps\": [\"adım 1\", \"adım 2\", \"adım 3\"]}" }
                ],
                "role": "model"
              },
              "finishReason": "STOP"
            }
          ]
        }
    """.trimIndent()

    // --- parseSteps: gerçek response body'ler üzerinde doğrudan test (network'e ihtiyaç yok) ---

    @Test
    fun `parseSteps extracts steps from real Gemini response shape`() {
        val provider = GeminiTaskBreakdownProvider(apiKey = "unused")

        val result = provider.parseSteps(validGeminiResponse)

        assertEquals(BreakdownSource.CLOUD, result.source)
        assertEquals(3, result.steps.size)
        assertEquals("adım 1", result.steps[0].text)
        assertEquals(1, result.steps[0].order)
        assertEquals("adım 3", result.steps[2].text)
    }

    @Test
    fun `parseSteps tolerates surrounding prose around the JSON block`() {
        // responseMimeType=application/json istense de ücretsiz katmandaki modelin markdown code
        // fence veya kısa bir giriş cümlesiyle sarmalaması ihtimaline karşı savunmacı parsing.
        val provider = GeminiTaskBreakdownProvider(apiKey = "unused")
        val wrapped = """
            {
              "candidates": [
                {
                  "content": {
                    "parts": [
                      { "text": "İşte adımlar:\n```json\n{\"steps\": [\"a\", \"b\"]}\n```" }
                    ]
                  }
                }
              ]
            }
        """.trimIndent()

        val result = provider.parseSteps(wrapped)

        assertEquals(2, result.steps.size)
        assertEquals("a", result.steps[0].text)
    }

    @Test
    fun `parseSteps throws when candidates array is missing`() {
        val provider = GeminiTaskBreakdownProvider(apiKey = "unused")

        assertThrows(Exception::class.java) {
            provider.parseSteps("""{"promptFeedback": {"blockReason": "SAFETY"}}""")
        }
    }

    @Test
    fun `parseSteps throws when candidates array is empty`() {
        val provider = GeminiTaskBreakdownProvider(apiKey = "unused")

        assertThrows(Exception::class.java) {
            provider.parseSteps("""{"candidates": []}""")
        }
    }

    @Test
    fun `parseSteps throws when content has no text part`() {
        val provider = GeminiTaskBreakdownProvider(apiKey = "unused")
        val noParts = """{"candidates": [{"content": {"parts": []}}]}"""

        assertThrows(Exception::class.java) { provider.parseSteps(noParts) }
    }

    @Test
    fun `parseSteps throws when embedded text has no JSON object`() {
        val provider = GeminiTaskBreakdownProvider(apiKey = "unused")
        val noJson = """{"candidates": [{"content": {"parts": [{"text": "üzgünüm, yardımcı olamam"}]}}]}"""

        assertThrows(Exception::class.java) { provider.parseSteps(noJson) }
    }

    @Test
    fun `parseSteps throws when steps array is empty`() {
        val provider = GeminiTaskBreakdownProvider(apiKey = "unused")
        val emptySteps = """{"candidates": [{"content": {"parts": [{"text": "{\"steps\": []}"}]}}]}"""

        assertThrows(Exception::class.java) { provider.parseSteps(emptySteps) }
    }

    @Test
    fun `parseSteps throws on completely malformed JSON`() {
        val provider = GeminiTaskBreakdownProvider(apiKey = "unused")

        assertThrows(Exception::class.java) { provider.parseSteps("not json at all { [") }
    }

    // --- breakDown: uçtan uca, sahte (network'süz) HTTP katmanıyla ---

    @Test
    fun `breakDown succeeds end-to-end against a faked 200 response`() = runTest {
        val provider = GeminiTaskBreakdownProvider(
            apiKey = "fake-key",
            client = fakeClient(200, validGeminiResponse)
        )

        val result = provider.breakDown("mutfağı temizle")

        assertEquals(BreakdownSource.CLOUD, result.source)
        assertEquals(3, result.steps.size)
    }

    @Test
    fun `breakDown throws on HTTP 429 rate limit`() = runTest {
        val provider = GeminiTaskBreakdownProvider(
            apiKey = "fake-key",
            client = fakeClient(429, """{"error": {"code": 429, "message": "rate limit exceeded"}}""")
        )

        val exception = assertThrows(Exception::class.java) {
            kotlinx.coroutines.runBlocking { provider.breakDown("mutfağı temizle") }
        }
        assertEquals(true, exception.message?.contains("429"))
    }

    @Test
    fun `breakDown throws on HTTP 401 invalid key`() = runTest {
        val provider = GeminiTaskBreakdownProvider(
            apiKey = "invalid-key",
            client = fakeClient(401, """{"error": {"code": 401, "message": "API key not valid"}}""")
        )

        assertThrows(Exception::class.java) {
            kotlinx.coroutines.runBlocking { provider.breakDown("mutfağı temizle") }
        }
    }
}
