package com.ardatuncay.focusassist

import android.app.Application
import com.ardatuncay.focusassist.billing.FakeSubscriptionRepository
import com.ardatuncay.focusassist.billing.RevenueCatInitializer
import com.ardatuncay.focusassist.billing.RevenueCatSubscriptionRepository
import com.ardatuncay.focusassist.data.local.AppDatabase
import com.ardatuncay.focusassist.data.remote.ACTIVE_CLOUD_PROVIDER
import com.ardatuncay.focusassist.data.remote.CloudProviderFactory
import com.ardatuncay.focusassist.data.repository.DistractorAppRepository
import com.ardatuncay.focusassist.data.repository.FocusSessionRepository
import com.ardatuncay.focusassist.data.repository.TaskBreakdownRepository
import com.ardatuncay.focusassist.data.repository.TaskRepository
import com.ardatuncay.focusassist.data.repository.TimerStateRepository
import com.ardatuncay.focusassist.data.repository.UserPreferencesRepository
import com.ardatuncay.focusassist.domain.billing.SubscriptionRepository
import com.ardatuncay.focusassist.domain.breakdown.TaskBreakdownProvider
import com.ardatuncay.focusassist.service.NotificationHelper
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob

class FocusAssistApplication : Application() {

    // v1 spike/iskelet: DI framework (Hilt/Koin) eklemeden basit manuel singleton sağlanıyor.
    // Görev listesi Faz 1 kapsamı büyürse (birden fazla repository) bu yeniden değerlendirilmeli.
    val database: AppDatabase by lazy { AppDatabase.getInstance(this) }
    val taskRepository: TaskRepository by lazy { TaskRepository(database.taskDao()) }
    val focusSessionRepository: FocusSessionRepository by lazy { FocusSessionRepository(database.focusSessionDao()) }
    val userPreferencesRepository: UserPreferencesRepository by lazy { UserPreferencesRepository(database.userPreferencesDao()) }
    val distractorAppRepository: DistractorAppRepository by lazy { DistractorAppRepository(database.distractorAppDao()) }
    val timerStateRepository: TimerStateRepository by lazy { TimerStateRepository(database.timerStateDao()) }

    // Uygulama ömrü boyunca yaşayan, ViewModel'lere bağlı olmayan çağrılar için (ör. RevenueCat'in
    // ilk CustomerInfo yenilemesi, bkz. RevenueCatSubscriptionRepository).
    private val applicationScope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)

    // Faz 5: BuildConfig.REVENUECAT_API_KEY boşsa (gerçek anahtar girilmediyse) gerçek SDK'ya hiç
    // dokunulmuyor — FakeSubscriptionRepository güvenli varsayılan (her zaman FREE ile başlar,
    // sunucu çağrısı yapmaz). Aynı desen: Anthropic/RevenueCat init placeholder'ları.
    val subscriptionRepository: SubscriptionRepository by lazy {
        if (RevenueCatInitializer.isConfigured()) {
            RevenueCatSubscriptionRepository(applicationScope)
        } else {
            FakeSubscriptionRepository()
        }
    }

    // Hangi bulut sağlayıcının aktif olduğu TEK bir yerden kontrol ediliyor — bkz.
    // data/remote/CloudProviderConfig.kt. Seçilen sağlayıcının anahtarı boşsa (gerçek anahtar
    // girilmediyse) bulut sağlayıcı hiç oluşturulmaz; TaskBreakdownRepository bunu null görüp
    // doğrudan yerel kural motorunu kullanır (RevenueCatInitializer'daki placeholder deseniyle aynı).
    private val cloudBreakdownProvider: TaskBreakdownProvider? by lazy {
        CloudProviderFactory.create(
            type = ACTIVE_CLOUD_PROVIDER,
            anthropicApiKey = BuildConfig.ANTHROPIC_API_KEY,
            geminiApiKey = BuildConfig.GEMINI_API_KEY
        )
    }

    val taskBreakdownRepository: TaskBreakdownRepository by lazy {
        TaskBreakdownRepository(
            cacheDao = database.taskBreakdownCacheDao(),
            cloudProvider = cloudBreakdownProvider
        )
    }

    override fun onCreate() {
        super.onCreate()
        NotificationHelper.ensureChannels(this)
        RevenueCatInitializer.initializeIfConfigured(this)
    }
}
