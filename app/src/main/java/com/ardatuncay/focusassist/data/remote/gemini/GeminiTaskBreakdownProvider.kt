package com.ardatuncay.focusassist.data.remote.gemini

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
 * Google Gemini API (Google AI Studio, generativelanguage.googleapis.com) üzerinden görev
 * parçalama. `ClaudeTaskBreakdownProvider`'a PARALEL, ona dokunmayan ayrı bir implementasyon —
 * hangisinin aktif olduğu `data/remote/CloudProviderConfig.kt`'de tek bir yerden kontrol ediliyor.
 *
 * Anthropic Messages API'sinden FARKLI bir yanıt şekli kullanır — doğrudan kopyalanmadı:
 * `candidates[0].content.parts[0].text` içine gömülü serbest metin, JSON burada aranıyor.
 *
 * Ücretsiz katman notu (CLAUDE.md "Yeni Kararlar"): bu sağlayıcı şu an sadece maliyetsiz
 * doğrulama/test amaçlı seçildi, kalıcı bir production kararı DEĞİL.
 */
class GeminiTaskBreakdownProvider(
    private val apiKey: String,
    private val client: OkHttpClient = OkHttpClient.Builder()
        .connectTimeout(10, TimeUnit.SECONDS)
        .readTimeout(20, TimeUnit.SECONDS)
        .build()
) : TaskBreakdownProvider {

    override suspend fun breakDown(taskTitle: String): TaskBreakdownResult = withContext(Dispatchers.IO) {
        val requestBody = JSONObject().apply {
            put(
                "contents",
                JSONArray().put(
                    JSONObject().apply {
                        put(
                            "parts",
                            JSONArray().put(JSONObject().apply { put("text", buildPrompt(taskTitle)) })
                        )
                    }
                )
            )
            // responseMimeType: Gemini'nin serbest metin yerine doğrudan JSON döndürmesini istiyoruz —
            // ama yine de aşağıdaki parseSteps '{'/'}' aramasıyla savunmacı kalıyor (Claude'daki gibi),
            // ücretsiz katmandaki modelin bunu her zaman tam uygulayacağı garanti değil.
            put(
                "generationConfig",
                JSONObject().apply {
                    put("maxOutputTokens", 512)
                    put("responseMimeType", "application/json")
                }
            )
        }

        val request = Request.Builder()
            .url("$ENDPOINT_BASE/$MODEL_ID:generateContent")
            .addHeader("x-goog-api-key", apiKey)
            .addHeader("content-type", "application/json")
            .post(requestBody.toString().toRequestBody("application/json".toMediaType()))
            .build()

        client.newCall(request).execute().use { response ->
            if (!response.isSuccessful) {
                throw IOException("Gemini API hatası: HTTP ${response.code}")
            }
            val bodyString = response.body?.string()
                ?: throw IOException("Gemini API boş yanıt döndürdü")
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

    // internal: GeminiTaskBreakdownProviderTest bunu gerçek bir ağ çağrısı yapmadan, sahte Gemini
    // yanıt gövdeleriyle doğrudan çağırıyor.
    internal fun parseSteps(responseBody: String): TaskBreakdownResult {
        val root = JSONObject(responseBody)
        val candidates = root.optJSONArray("candidates")
        if (candidates == null || candidates.length() == 0) {
            throw IOException("Gemini yanıtında candidates bulunamadı")
        }

        val parts = candidates.getJSONObject(0)
            .optJSONObject("content")
            ?.optJSONArray("parts")
        if (parts == null || parts.length() == 0) {
            throw IOException("Gemini yanıtında content.parts bulunamadı")
        }

        val text = parts.getJSONObject(0).getString("text")

        val jsonStart = text.indexOf('{')
        val jsonEnd = text.lastIndexOf('}')
        if (jsonStart == -1 || jsonEnd == -1 || jsonEnd < jsonStart) {
            throw IOException("Gemini yanıtında JSON bulunamadı")
        }

        val stepsArray = JSONObject(text.substring(jsonStart, jsonEnd + 1)).getJSONArray("steps")
        val steps = (0 until stepsArray.length()).map { index ->
            MicroStep(order = index + 1, text = stepsArray.getString(index))
        }
        if (steps.isEmpty()) throw IOException("Gemini boş adım listesi döndürdü")

        return TaskBreakdownResult(steps = steps, source = BreakdownSource.CLOUD)
    }

    companion object {
        private const val ENDPOINT_BASE = "https://generativelanguage.googleapis.com/v1beta/models"

        // Görev parçalama kısa/ucuz bir çağrı; flash-lite ücretsiz katmanda en yüksek dakika başı
        // istek limitine sahip modellerden biri, bu iş için fazlasıyla yeterli (Claude Haiku'nun
        // buradaki rolüyle aynı gerekçe).
        //
        // 2026-09-02 DÜZELTME: "gemini-2.5-flash-lite" gerçek cihaz testinde HTTP 404 ile
        // başarısız oldu. `models` list endpoint'i bu modeli hâlâ katalogda gösteriyor ama gerçek
        // bir generateContent çağrısı şu hatayı döndürüyor: "This model
        // models/gemini-2.5-flash-lite is no longer available to new users. Please update your
        // code to use models/gemini-3.5-flash-lite..." — yani model KATALOGDA görünse bile YENİ
        // API anahtarları için generateContent'te kullanılamıyor (kademeli sunum kısıtlaması).
        // gemini-3.5-flash-lite gerçek anahtarla doğrudan curl ile doğrulandı (HTTP 200, kaliteli
        // Türkçe JSON yanıt) — bkz. CLAUDE.md "Yeni Kararlar".
        private const val MODEL_ID = "gemini-3.5-flash-lite"
    }
}
