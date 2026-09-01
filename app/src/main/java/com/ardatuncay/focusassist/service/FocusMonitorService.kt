package com.ardatuncay.focusassist.service

import android.app.Service
import android.app.usage.UsageStatsManager
import android.content.Context
import android.content.Intent
import android.os.IBinder
import android.util.Log
import androidx.core.app.ServiceCompat
import com.ardatuncay.focusassist.FocusAssistApplication
import com.ardatuncay.focusassist.data.repository.DistractorAppRepository
import com.ardatuncay.focusassist.data.repository.FocusSessionRepository
import com.ardatuncay.focusassist.data.repository.UserPreferencesRepository
import com.ardatuncay.focusassist.domain.intervention.ActiveFocusSession
import com.ardatuncay.focusassist.domain.intervention.InterventionPlanner
import com.ardatuncay.focusassist.domain.intervention.InterventionSettings
import com.ardatuncay.focusassist.domain.intervention.InterventionThrottle
import com.ardatuncay.focusassist.domain.intervention.InterventionTone
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

/**
 * Faz 0 spike'ının üzerine Faz 3'te eklenen: kullanıcı tanımlı dağıtıcı uygulama listesi + nazik
 * müdahale bildirimi. Doze Mode / arka plan kısıtları nedeniyle "sihirli" sürekli izleme mümkün
 * değil (bkz. CLAUDE.md) — bu yüzden bir foreground service + şeffaf, düşük öncelikli bildirim
 * kullanılıyor. Servis canlı olduğu sürece [DistractionDetector] periyodik olarak UsageStatsManager'ı
 * sorgular; bir eşleşme bulunduğunda [InterventionPlanner] müdahale gösterilip gösterilmeyeceğine karar verir.
 */
class FocusMonitorService : Service() {

    private val job = SupervisorJob()
    private val scope = CoroutineScope(job)
    private var pollingJob: Job? = null

    private lateinit var detector: DistractionDetector
    private lateinit var focusSessionRepository: FocusSessionRepository
    private lateinit var userPreferencesRepository: UserPreferencesRepository
    private lateinit var distractorAppRepository: DistractorAppRepository
    private val planner = InterventionPlanner(InterventionThrottle())

    override fun onCreate() {
        super.onCreate()
        NotificationHelper.ensureChannels(this)

        val app = application as FocusAssistApplication
        focusSessionRepository = app.focusSessionRepository
        userPreferencesRepository = app.userPreferencesRepository
        distractorAppRepository = app.distractorAppRepository

        val usageStatsManager = getSystemService(Context.USAGE_STATS_SERVICE) as UsageStatsManager
        detector = DistractionDetector(usageStatsManager) { distractorAppRepository.getPackageNames() }
    }

    // FOREGROUND_SERVICE_TYPE_SPECIAL_USE API 34 sabiti derleme zamanında inline edilir (InlinedApi);
    // ServiceCompat.startForeground bu değeri API 34 altında zaten yok sayar, minSdk 26'da güvenli.
    @Suppress("InlinedApi")
    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        val notification = NotificationHelper.buildFocusStatusNotification(this)
        ServiceCompat.startForeground(
            this,
            NotificationHelper.FOCUS_STATUS_NOTIFICATION_ID,
            notification,
            android.content.pm.ServiceInfo.FOREGROUND_SERVICE_TYPE_SPECIAL_USE
        )
        startPollingLoop()
        return START_STICKY
    }

    private fun startPollingLoop() {
        if (pollingJob?.isActive == true) return
        pollingJob = scope.launch {
            Log.d(TAG, "Polling döngüsü başladı, aralık=${DEFAULT_POLLING_INTERVAL_MS}ms")
            while (isActive) {
                val loopStart = System.currentTimeMillis()
                val distraction = detector.pollForDistraction()
                if (distraction != null) {
                    handleDistraction(distraction.packageName)
                }
                // Pil tüketimi ölçümü için: her döngünün ne kadar sürdüğünü logla.
                // Gerçek cihazda pil ölçümü Battery Historian / Settings > Pil ile yapılmalı (bkz. TESTING.md).
                val loopDurationMs = System.currentTimeMillis() - loopStart
                Log.v(TAG, "Polling döngü süresi=${loopDurationMs}ms")
                delay(DEFAULT_POLLING_INTERVAL_MS)
            }
        }
    }

    private suspend fun handleDistraction(packageName: String) {
        val activeSessionEntity = focusSessionRepository.getActiveSession()
        val prefs = userPreferencesRepository.getCurrentOrDefault()
        val appLabel = distractorAppRepository.getLabel(packageName) ?: packageName

        val plan = planner.plan(
            distractingPackageName = packageName,
            distractingAppLabel = appLabel,
            activeSession = activeSessionEntity?.let { ActiveFocusSession(id = it.id, taskTitle = it.taskTitle) },
            settings = InterventionSettings(
                nudgesEnabled = prefs.distractionNudgesEnabled,
                tone = InterventionTone.fromStorageValue(prefs.interventionTone),
                cooldownMillis = prefs.interventionCooldownMinutes * 60_000L
            )
        ) ?: return

        activeSessionEntity?.let { focusSessionRepository.recordDistraction(it) }
        NotificationHelper.showNudgeNotification(this, plan.content.title, plan.content.text)
    }

    override fun onDestroy() {
        pollingJob?.cancel()
        job.cancel()
        super.onDestroy()
    }

    override fun onBind(intent: Intent?): IBinder? = null

    companion object {
        private const val TAG = "FocusAssist/FocusMonitorService"

        /**
         * UsageStatsManager gerçek zamanlı push vermediği için polling şart. 3 saniye,
         * "yakın-gerçek-zamanlı" (roadmap.md) hedefiyle pil tüketimi arasında bir denge:
         * teorik en kötü durum gecikmesi 3sn, ortalama ~1.5sn. BİLİNÇLİ OLARAK sabit bırakıldı,
         * bkz. CLAUDE.md "Bekleyen Kararlar" — fiziksel cihaz testi sonucuna göre değiştirilecek.
         */
        const val DEFAULT_POLLING_INTERVAL_MS = 3000L

        fun start(context: Context) {
            context.startForegroundService(Intent(context, FocusMonitorService::class.java))
        }

        fun stop(context: Context) {
            context.stopService(Intent(context, FocusMonitorService::class.java))
        }
    }
}
