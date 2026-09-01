package com.ardatuncay.focusassist

import android.app.Application
import com.ardatuncay.focusassist.billing.RevenueCatInitializer
import com.ardatuncay.focusassist.data.local.AppDatabase
import com.ardatuncay.focusassist.data.repository.TaskRepository
import com.ardatuncay.focusassist.service.NotificationHelper

class FocusAssistApplication : Application() {

    // v1 spike/iskelet: DI framework (Hilt/Koin) eklemeden basit manuel singleton sağlanıyor.
    // Görev listesi Faz 1 kapsamı büyürse (birden fazla repository) bu yeniden değerlendirilmeli.
    val database: AppDatabase by lazy { AppDatabase.getInstance(this) }
    val taskRepository: TaskRepository by lazy { TaskRepository(database.taskDao()) }

    override fun onCreate() {
        super.onCreate()
        NotificationHelper.ensureChannels(this)
        RevenueCatInitializer.initializeIfConfigured(this)
    }
}
