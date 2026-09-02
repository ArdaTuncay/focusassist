package com.ardatuncay.focusassist.data.remote.gemini

import androidx.room.Room
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.ardatuncay.focusassist.BuildConfig
import com.ardatuncay.focusassist.RealApiTest
import com.ardatuncay.focusassist.data.local.AppDatabase
import com.ardatuncay.focusassist.data.repository.TaskBreakdownRepository
import com.ardatuncay.focusassist.domain.breakdown.BreakdownSource
import com.ardatuncay.focusassist.domain.breakdown.TaskBreakdownProvider
import com.ardatuncay.focusassist.domain.breakdown.TaskBreakdownResult
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Assume.assumeTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

/**
 * GERÇEK Google Gemini API'sine karşı çalışan enstrümantasyon testleri — mock/sahte YOK. Bağlı bir
 * fiziksel cihaz/emulator ve `local.properties`'te geçerli bir `gemini.api.key` gerektirir; ikisi de
 * bu oturumda mevcut değildi, bu yüzden bu dosya sadece YAZILDI ve DERLEME doğrulandı — gerçek
 * sonuç bu oturumda alınamadı (bkz. CLAUDE.md "Bekleyen Kararlar", TESTING.md).
 *
 * ⚠️ MALİYET/KOTA UYARISI: her test çalıştırması Gemini ücretsiz katmanından gerçek istek kotası
 * kullanır (bu sınıf toplam 3 gerçek ağ çağrısı yapar — bkz. her @Test'in üstündeki yorum). CI'a
 * sıradan bir test gibi EKLENMEMELİ — bkz. TESTING.md "Gemini Gerçek API Testleri (maliyetli,
 * elle çalıştırılmalı)".
 *
 * Çalıştırma:
 * ```
 * ./gradlew connectedDebugAndroidTest --tests "*GeminiTaskBreakdownProviderRealApiTest*"
 * ```
 */
@RealApiTest
@RunWith(AndroidJUnit4::class)
class GeminiTaskBreakdownProviderRealApiTest {

    private lateinit var db: AppDatabase

    // Aynı görev metni birden fazla test çalıştırmasında (veya cihazda birikmiş eski cache
    // satırlarında) çakışmasın diye her test çalıştırmasına özel benzersiz görev metinleri.
    private val uniqueSuffix = System.currentTimeMillis()

    @Before
    fun setUp() {
        assumeTrue(
            "Gemini API anahtarı yapılandırılmamış (local.properties -> gemini.api.key) — bu test atlandı.",
            BuildConfig.GEMINI_API_KEY.isNotBlank()
        )
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        // Gerçek cihazın kalıcı veritabanını KİRLETMEMEK için her testte taze bir bellek-içi DB.
        db = Room.inMemoryDatabaseBuilder(context, AppDatabase::class.java).build()
    }

    @After
    fun tearDown() {
        db.close()
    }

    // --- (a): gerçekçi bir görevle kalite kontrolü — 1 GERÇEK API çağrısı ---

    @Test
    fun breakDown_returnsQualityMicroSteps_forRealisticTask() = runBlocking {
        val provider: TaskBreakdownProvider = GeminiTaskBreakdownProvider(apiKey = BuildConfig.GEMINI_API_KEY)

        val result = provider.breakDown("mutfağı temizle")

        assertEquals(BreakdownSource.CLOUD, result.source)
        assertTrue(
            "Adım sayısı 3-8 aralığında olmalı ama ${result.steps.size} geldi",
            result.steps.size in 3..8
        )
        result.steps.forEach { step ->
            val trimmed = step.text.trim()
            assertTrue("Adım metni boş olamaz: '${step.text}'", trimmed.isNotEmpty())
            // Kalite kontrolü — sadece format değil: tek kelimelik/anlamsız bir "adım" değil,
            // gerçekten bir cümle uzunluğunda bir metin olmalı (ör. "Tamam" gibi bir kırıntı değil).
            assertTrue(
                "Adım metni fazla kısa/anlamsız görünüyor (${trimmed.length} karakter): '$trimmed'",
                trimmed.length >= 10
            )
        }
        // Sıralama tutarlı olmalı: 1..N, atlama/tekrar yok.
        assertEquals((1..result.steps.size).toList(), result.steps.map { it.order })
    }

    // --- (b): cache doğrulaması — bu senaryonun İLK çağrısı GERÇEK bir API çağrısı, ikincisi DEĞİL ---

    private class CallCountingProvider(private val delegate: TaskBreakdownProvider) : TaskBreakdownProvider {
        var callCount = 0
            private set

        override suspend fun breakDown(taskTitle: String): TaskBreakdownResult {
            callCount++
            return delegate.breakDown(taskTitle)
        }
    }

    @Test
    fun repository_doesNotCallGeminiAgain_forSameTaskOnSecondRequest() = runBlocking {
        val realProvider = GeminiTaskBreakdownProvider(apiKey = BuildConfig.GEMINI_API_KEY)
        val countingProvider = CallCountingProvider(realProvider)
        val repository = TaskBreakdownRepository(
            cacheDao = db.taskBreakdownCacheDao(),
            cloudProvider = countingProvider
        )
        val taskTitle = "hocaya e-posta yaz $uniqueSuffix"

        val first = repository.getBreakdown(taskTitle) // <- GERÇEK API çağrısı (1)
        val second = repository.getBreakdown(taskTitle.uppercase()) // normalize edilince aynı anahtar, cache'ten gelmeli

        assertEquals(1, countingProvider.callCount) // ikinci çağrı API'ye GİTMEDİ
        assertEquals(BreakdownSource.CLOUD, first.source)
        assertEquals(first.steps.map { it.text }, second.steps.map { it.text })
    }

    // --- (c): geçersiz anahtar -> sessizce yerel kural motoruna düşme — 1 GERÇEK (başarısız) API çağrısı ---

    @Test
    fun breakDown_withInvalidApiKey_fallsBackSilentlyToLocalProvider() = runBlocking {
        val invalidProvider = GeminiTaskBreakdownProvider(apiKey = "INVALID_TEST_KEY_$uniqueSuffix")
        val repository = TaskBreakdownRepository(
            cacheDao = db.taskBreakdownCacheDao(),
            cloudProvider = invalidProvider
        )

        // Hata GÖRÜNMEMELİ (exception fırlatılmamalı) — sessizce yerel kural motoruna düşülmeli,
        // guilt-free tasarım ilkesi (bkz. TaskBreakdownRepository, CLAUDE.md).
        val result = repository.getBreakdown("doktoru ara $uniqueSuffix") // <- GERÇEK (401/400 ile başarısız) API çağrısı

        assertEquals(BreakdownSource.LOCAL, result.source)
        assertTrue(result.steps.isNotEmpty())
    }
}
