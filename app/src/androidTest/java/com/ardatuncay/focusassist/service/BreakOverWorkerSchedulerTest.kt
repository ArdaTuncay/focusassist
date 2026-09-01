package com.ardatuncay.focusassist.service

import android.content.Context
import android.util.Log
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.work.Configuration
import androidx.work.WorkInfo
import androidx.work.WorkManager
import androidx.work.testing.SynchronousExecutor
import androidx.work.testing.WorkManagerTestInitHelper
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

/**
 * WorkManager'ın kendi test altyapısını kullanır (bkz. CLAUDE.md — WorkManager tabanlı "Mola bitti"
 * güvenilirlik düzeltmesi). TaskDaoTest gibi bu da bir enstrümantasyon testi — bağlı bir cihaz/emulator
 * olmadan `./gradlew connectedAndroidTest` ile çalıştırılamıyor, bkz. TESTING.md.
 */
@RunWith(AndroidJUnit4::class)
class BreakOverWorkerSchedulerTest {

    private lateinit var context: Context

    @Before
    fun setup() {
        context = ApplicationProvider.getApplicationContext()
        val config = Configuration.Builder()
            .setMinimumLoggingLevel(Log.DEBUG)
            .setExecutor(SynchronousExecutor())
            .build()
        WorkManagerTestInitHelper.initializeTestWorkManager(context, config)
    }

    @Test
    fun scheduleEnqueuesUniqueWorkWithEnqueuedState() {
        BreakOverWorker.schedule(context, delayMillis = 5 * 60_000L)

        val workInfos = WorkManager.getInstance(context)
            .getWorkInfosForUniqueWork(BreakOverWorker.UNIQUE_WORK_NAME)
            .get()

        assertEquals(1, workInfos.size)
        assertEquals(WorkInfo.State.ENQUEUED, workInfos.first().state)
    }

    @Test
    fun cancelRemovesScheduledWork() {
        BreakOverWorker.schedule(context, delayMillis = 5 * 60_000L)

        BreakOverWorker.cancel(context)

        val workInfos = WorkManager.getInstance(context)
            .getWorkInfosForUniqueWork(BreakOverWorker.UNIQUE_WORK_NAME)
            .get()
        assertTrue(workInfos.all { it.state == WorkInfo.State.CANCELLED })
    }

    @Test
    fun schedulingTwiceReplacesThePreviousWork() {
        BreakOverWorker.schedule(context, delayMillis = 5 * 60_000L)

        BreakOverWorker.schedule(context, delayMillis = 10 * 60_000L)

        val workInfos = WorkManager.getInstance(context)
            .getWorkInfosForUniqueWork(BreakOverWorker.UNIQUE_WORK_NAME)
            .get()
        // ExistingWorkPolicy.REPLACE: eski iş iptal edilir, sadece yeni iş kuyrukta kalır — hayalet
        // bildirim gitmesin diye (bkz. roadmap.md gereksinimi).
        assertEquals(1, workInfos.count { it.state == WorkInfo.State.ENQUEUED })
    }
}
