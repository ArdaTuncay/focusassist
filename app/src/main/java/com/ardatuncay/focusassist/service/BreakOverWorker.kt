package com.ardatuncay.focusassist.service

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.ExistingWorkPolicy
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import com.ardatuncay.focusassist.FocusAssistApplication
import java.util.concurrent.TimeUnit

/**
 * Güvenilirlik düzeltmesi (bkz. CLAUDE.md "Yeni Kararlar"): Faz 4'te "Mola bitti" bildirimi sadece
 * bellekte çalışan bir coroutine ticker'a bağlıydı — uygulama işlemi mola sırasında öldürülürse
 * bildirim hiç gelmiyordu. WorkManager'ın kendi kalıcı (SQLite tabanlı, process/reboot'tan bağımsız)
 * zamanlayıcısı bunu çözüyor: bu iş, [FocusViewModel] odak oturumunu BAŞLATTIĞI anda, gecikmesi
 * (odak + mola süresi) olacak şekilde kuyruğa alınıyor — sadece "mola başladığında" değil, çünkü
 * uygulama odak fazının ortasında kapatılıp bir daha hiç açılmasa bile bildirim yine de gitmeli.
 *
 * Bu, "Mola bitti" bildirimini gösteren TEK yer — bellekteki ticker (FocusViewModel.onBreakPhaseCompleted)
 * kendi bildirimini GÖSTERMİYOR, sadece kalıcı state'i temizliyor; aksi halde uygulama açıkken çift
 * bildirim gelirdi.
 */
class BreakOverWorker(
    context: Context,
    params: WorkerParameters
) : CoroutineWorker(context, params) {

    override suspend fun doWork(): Result {
        val app = applicationContext as FocusAssistApplication
        // Her ikisi de idempotent: uygulama zaten açıkken ticker bu işleri yapmış olabilir, burada
        // tekrar çağırmak zararsız (aktif oturum/kayıt yoksa no-op).
        app.focusSessionRepository.endActiveSession()
        app.timerStateRepository.clear()
        NotificationHelper.showBreakOverNotification(applicationContext)
        return Result.success()
    }

    companion object {
        const val UNIQUE_WORK_NAME = "mola-bildirimi"

        fun schedule(context: Context, delayMillis: Long) {
            val request = OneTimeWorkRequestBuilder<BreakOverWorker>()
                .setInitialDelay(delayMillis, TimeUnit.MILLISECONDS)
                .build()
            // REPLACE: yeni bir oturum başlarsa (teorik olarak eskisi hâlâ kuyruktaysa) hayalet bir
            // eski iş kalmasın, her zaman en güncel zamanlamayla değiştirilsin.
            WorkManager.getInstance(context).enqueueUniqueWork(
                UNIQUE_WORK_NAME,
                ExistingWorkPolicy.REPLACE,
                request
            )
        }

        fun cancel(context: Context) {
            WorkManager.getInstance(context).cancelUniqueWork(UNIQUE_WORK_NAME)
        }
    }
}
