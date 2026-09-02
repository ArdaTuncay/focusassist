package com.ardatuncay.focusassist.ui.breakdown

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.ardatuncay.focusassist.BuildConfig
import com.ardatuncay.focusassist.FocusAssistApplication
import com.ardatuncay.focusassist.RealApiTest
import com.ardatuncay.focusassist.billing.FakeSubscriptionRepository
import com.ardatuncay.focusassist.domain.billing.SubscriptionTier
import com.ardatuncay.focusassist.domain.model.Task
import com.ardatuncay.focusassist.ui.navigation.FocusAssistNavHost
import com.ardatuncay.focusassist.ui.theme.FocusAssistTheme
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assume.assumeTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/**
 * UI düzeyinde, GERÇEK Gemini API'sine karşı uçtan uca test — mock/sahte YOK: Görevler ekranında
 * bir görev eklenir, "Adımlara böl" tetiklenir, ve sonuç ekranında **gerçekten** "Bulut önerisi"
 * etiketinin göründüğü doğrulanır (sadece format değil, gerçek UI render'ı).
 *
 * Bağlı bir fiziksel cihaz/emulator ve `local.properties`'te geçerli bir `gemini.api.key` gerektirir
 * — bu oturumda ikisi de yoktu, bu yüzden bu dosya sadece YAZILDI ve DERLEME doğrulandı (bkz.
 * CLAUDE.md, TESTING.md). Gerçek MainActivity yerine `FocusAssistNavHost`'u doğrudan barındırıyoruz
 * (`createComposeRule`, MainActivity'nin runtime izin isteği gibi UI-dışı yan etkilerini devreye
 * sokmadan) — gerçek `FocusAssistApplication` singleton'ı (ve dolayısıyla gerçek
 * `GeminiTaskBreakdownProvider`) kullanılıyor, testler bu yüzden gerçek uygulama davranışını yansıtır.
 *
 * ⚠️ MALİYET/KOTA UYARISI: bu test GERÇEK bir Gemini API çağrısı yapar (ücretsiz katman kotasından
 * düşer). CI'a sıradan bir test gibi EKLENMEMELİ — bkz. TESTING.md.
 *
 * Çalıştırma:
 * ```
 * ./gradlew connectedDebugAndroidTest --tests "*TaskBreakdownFlowRealApiUiTest*"
 * ```
 */
@RealApiTest
@RunWith(AndroidJUnit4::class)
class TaskBreakdownFlowRealApiUiTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    private lateinit var app: FocusAssistApplication
    private lateinit var fakeSubscriptionRepository: FakeSubscriptionRepository
    private var originalHasCompletedOnboarding: Boolean = false
    private var createdTask: Task? = null

    private val uniqueTaskTitle = "Gemini UI testi ${System.currentTimeMillis()}"

    @Before
    fun setUp() = runBlocking {
        assumeTrue(
            "Gemini API anahtarı yapılandırılmamış (local.properties -> gemini.api.key) — bu test atlandı.",
            BuildConfig.GEMINI_API_KEY.isNotBlank()
        )
        app = ApplicationProvider.getApplicationContext()

        val subRepo = app.subscriptionRepository as? FakeSubscriptionRepository
        assumeTrue(
            "Bu test FakeSubscriptionRepository (gerçek RevenueCat anahtarı yok) varsayıyor.",
            subRepo != null
        )
        fakeSubscriptionRepository = subRepo!!
        // Faz 5 gating: bulut görev parçalama sadece premium/deneme kullanıcılar için denenir —
        // testte gerçek bir satın alma olmadan bunu simüle ediyoruz (bkz. Ayarlar > "Test modu").
        fakeSubscriptionRepository.simulatePurchase(SubscriptionTier.PREMIUM)

        // Onboarding akışı bu testin odağı DEĞİL — orijinal değeri hatırlayıp sonda geri koyuyoruz.
        originalHasCompletedOnboarding = app.userPreferencesRepository.getCurrentOrDefault().hasCompletedOnboarding
        app.userPreferencesRepository.update { it.copy(hasCompletedOnboarding = true) }
    }

    @After
    fun tearDown() = runBlocking {
        if (!::app.isInitialized) return@runBlocking // assumeTrue erken çıktıysa setUp tamamlanmamış olabilir
        createdTask?.let { app.taskRepository.deleteTask(it) }
        fakeSubscriptionRepository.simulatePurchase(SubscriptionTier.FREE)
        app.userPreferencesRepository.update { it.copy(hasCompletedOnboarding = originalHasCompletedOnboarding) }
    }

    @Test
    fun taskBreakdownFlow_showsCloudBadge_afterRealGeminiCall(): Unit = runBlocking {
        composeTestRule.setContent {
            FocusAssistTheme {
                FocusAssistNavHost(app = app)
            }
        }

        // 1) Görevler ekranında yeni, benzersiz bir görev ekle.
        composeTestRule.onNodeWithTag("add_task_fab").performClick()
        composeTestRule.onNodeWithTag("add_task_text_field").performTextInput(uniqueTaskTitle)
        composeTestRule.onNodeWithText("Ekle").performClick()

        // Eklenen görevin gerçek (Room'un ürettiği) id'sini al — listede başka görevler olsa bile
        // doğru satırı hedefleyebilmek için (bkz. TaskListScreen'deki testTag).
        val task = app.taskRepository.observeTasks()
            .first { tasks -> tasks.any { it.title == uniqueTaskTitle } }
            .first { it.title == uniqueTaskTitle }
        createdTask = task

        // 2) "Adımlara böl" akışını tetikle.
        composeTestRule.onNodeWithTag("breakdown_button_${task.id}").performClick()

        // 3) GERÇEK Gemini çağrısı bittiğinde (birkaç saniye sürebilir) "Bulut önerisi" etiketini
        // bekle — Compose'un otomatik idle mekanizması gerçek ağ IO'sunu bilmiyor, bu yüzden elle
        // bekleniyor.
        composeTestRule.waitUntil(timeoutMillis = 15_000) {
            composeTestRule.onAllNodesWithText("Bulut önerisi").fetchSemanticsNodes().isNotEmpty() ||
                composeTestRule.onAllNodesWithText("Çevrimdışı öneri").fetchSemanticsNodes().isNotEmpty()
        }

        composeTestRule.onNodeWithText("Bulut önerisi").assertIsDisplayed()
    }
}
