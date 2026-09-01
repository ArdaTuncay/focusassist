package com.ardatuncay.focusassist

import android.app.Application
import com.ardatuncay.focusassist.billing.RevenueCatInitializer
import com.ardatuncay.focusassist.data.local.AppDatabase
import com.ardatuncay.focusassist.data.remote.claude.ClaudeTaskBreakdownProvider
import com.ardatuncay.focusassist.data.repository.DistractorAppRepository
import com.ardatuncay.focusassist.data.repository.FocusSessionRepository
import com.ardatuncay.focusassist.data.repository.TaskBreakdownRepository
import com.ardatuncay.focusassist.data.repository.TaskRepository
import com.ardatuncay.focusassist.data.repository.TimerStateRepository
import com.ardatuncay.focusassist.data.repository.UserPreferencesRepository
import com.ardatuncay.focusassist.domain.breakdown.TaskBreakdownProvider
import com.ardatuncay.focusassist.service.NotificationHelper

class FocusAssistApplication : Application() {

    // v1 spike/iskelet: DI framework (Hilt/Koin) eklemeden basit manuel singleton sağlanıyor.
    // Görev listesi Faz 1 kapsamı büyürse (birden fazla repository) bu yeniden değerlendirilmeli.
    val database: AppDatabase by lazy { AppDatabase.getInstance(this) }
    val taskRepository: TaskRepository by lazy { TaskRepository(database.taskDao()) }
    val focusSessionRepository: FocusSessionRepository by lazy { FocusSessionRepository(database.focusSessionDao()) }
    val userPreferencesRepository: UserPreferencesRepository by lazy { UserPreferencesRepository(database.userPreferencesDao()) }
    val distractorAppRepository: DistractorAppRepository by lazy { DistractorAppRepository(database.distractorAppDao()) }
    val timerStateRepository: TimerStateRepository by lazy { TimerStateRepository(database.timerStateDao()) }

    // BuildConfig.ANTHROPIC_API_KEY boşsa (gerçek anahtar girilmediyse) bulut sağlayıcı hiç
    // oluşturulmaz; TaskBreakdownRepository bunu null görüp doğrudan yerel kural motorunu kullanır
    // (RevenueCatInitializer'daki placeholder yaklaşımıyla aynı desen).
    private val cloudBreakdownProvider: TaskBreakdownProvider? by lazy {
        BuildConfig.ANTHROPIC_API_KEY.takeIf { it.isNotBlank() }
            ?.let { key -> ClaudeTaskBreakdownProvider(apiKey = key) }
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
