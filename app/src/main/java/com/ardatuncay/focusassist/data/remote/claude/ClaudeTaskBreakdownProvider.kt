package com.ardatuncay.focusassist.data.remote.claude

import com.ardatuncay.focusassist.domain.breakdown.BreakdownSource
import com.ardatuncay.focusassist.domain.breakdown.MicroStep
import com.ardatuncay.focusassist.domain.breakdown.TaskBreakdownProvider
import com.ardatuncay.focusassist.domain.breakdown.TaskBreakdownResult
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject
import java.io.IOException
import java.util.concurrent.TimeUnit

/**
 * Anthropic Claude Messages API üzerinden görev parçalama (roadmap.md Faz 2).
 * Gerçek API anahtarı olmadan bu sınıf hiç oluşturulmaz (bkz. FocusAssistApplication) — bu yüzden
 * bu oturumda gerçek bir uçtan uca ağ çağrısı test EDİLEMEDİ. İstek/yanıt formatı Anthropic'in genel
 * Messages API sözleşmesine göre yazıldı; gerçek anahtar eklendiğinde TESTING.md'deki adımla doğrulanmalı.
 */
class ClaudeTaskBreakdownProvider(
    private val apiKey: String,
    private val client: OkHttpClient = OkHttpClient.Builder()
        .connectTimeout(10, TimeUnit.SECONDS)
        .readTimeout(20, TimeUnit.SECONDS)
        .build()
) : TaskBreakdownProvider {

    override suspend fun breakDown(taskTitle: String): TaskBreakdownResult = withContext(Dispatchers.IO) {
        val requestBody = JSONObject().apply {
            put("model", MODEL_ID)
            put("max_tokens", 512)
            put(
                "messages",
                JSONArray().put(
                    JSONObject().apply {
                        put("role", "user")
                        put("content", buildPrompt(taskTitle))
                    }
                )
            )
        }

        val request = Request.Builder()
            .url(ENDPOINT)
            .addHeader("x-api-key", apiKey)
            .addHeader("anthropic-version", ANTHROPIC_VERSION)
            .addHeader("content-type", "application/json")
            .post(requestBody.toString().toRequestBody("application/json".toMediaType()))
            .build()

        client.newCall(request).execute().use { response ->
            if (!response.isSuccessful) {
                throw IOException("Claude API hatası: HTTP ${response.code}")
            }
            val bodyString = response.body?.string()
                ?: throw IOException("Claude API boş yanıt döndürdü")
            parseSteps(bodyString)
        }
    }

    private fun buildPrompt(taskTitle: String): String = """
        Aşağıdaki görevi, ADHD'si olan birinin kolayca başlayabileceği somut, küçük 3-8 mikro adıma böl.
        Her adım kısa bir cümle olsun, yargılayıcı veya suçlayıcı bir ton kullanma.
        Görev: "$taskTitle"

        SADECE şu JSON formatında yanıt ver, başka hiçbir açıklama, giriş veya son söz ekleme:
        {"steps": ["adım 1", "adım 2", "adım 3"]}
    """.trimIndent()

    private fun parseSteps(responseBody: String): TaskBreakdownResult {
        val root = JSONObject(responseBody)
        val contentArray = root.getJSONArray("content")
        val text = contentArray.getJSONObject(0).getString("text")

        val jsonStart = text.indexOf('{')
        val jsonEnd = text.lastIndexOf('}')
        if (jsonStart == -1 || jsonEnd == -1 || jsonEnd < jsonStart) {
            throw IOException("Claude yanıtında JSON bulunamadı")
        }

        val stepsArray = JSONObject(text.substring(jsonStart, jsonEnd + 1)).getJSONArray("steps")
        val steps = (0 until stepsArray.length()).map { index ->
            MicroStep(order = index + 1, text = stepsArray.getString(index))
        }
        if (steps.isEmpty()) throw IOException("Claude boş adım listesi döndürdü")

        return TaskBreakdownResult(steps = steps, source = BreakdownSource.CLOUD)
    }

    companion object {
        private const val ENDPOINT = "https://api.anthropic.com/v1/messages"
        private const val ANTHROPIC_VERSION = "2023-06-01"

        // Görev parçalama kısa/ucuz bir çağrı; Haiku bu iş için yeterli ve en düşük gecikme/maliyeti sunuyor.
        private const val MODEL_ID = "claude-haiku-4-5-20251001"
    }
}
