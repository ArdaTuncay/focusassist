package com.ardatuncay.focusassist.data.repository

import android.util.Log
import com.ardatuncay.focusassist.data.local.dao.TaskBreakdownCacheDao
import com.ardatuncay.focusassist.data.local.entity.toDomain
import com.ardatuncay.focusassist.data.local.entity.toEntity
import com.ardatuncay.focusassist.domain.breakdown.LocalRuleBreakdownProvider
import com.ardatuncay.focusassist.domain.breakdown.TaskBreakdownProvider
import com.ardatuncay.focusassist.domain.breakdown.TaskBreakdownResult
import kotlinx.coroutines.CancellationException
import java.util.Locale

/**
 * Sıra: önbellek -> bulut sağlayıcı (varsa VE erişim izni varsa) -> yerel kural motoru. Bulut çağrısı
 * başarısız olursa (ağ hatası, timeout, geçersiz anahtar) HATA GÖSTERİLMEZ — sessizce yerel kural
 * motoruna düşülür; kullanıcıya sadece sonucun kaynağı (bulut/yerel) nötr bir etiketle gösterilir
 * (guilt-free tasarım ilkesi, bkz. roadmap.md).
 *
 * Faz 5: bulut görev parçalama PREMIUM bir özellik (her çağrının gerçek bir API maliyeti var) — yerel
 * kural motoru her zaman ücretsiz. [allowCloud] çağıran tarafın (ör. `TaskBreakdownViewModel`, kullanıcının
 * abonelik durumuna göre; ya da onboarding demo ekranı, her zaman `true` geçerek) belirlediği bir
 * yetki bayrağı — repository billing'i bilmiyor, sadece "izin var mı" sorusuna cevap alıyor.
 */
class TaskBreakdownRepository(
    private val cacheDao: TaskBreakdownCacheDao,
    private val cloudProvider: TaskBreakdownProvider?,
    private val localProvider: TaskBreakdownProvider = LocalRuleBreakdownProvider
) {
    /**
     * GÖREV (design-mockup karşılaştırma turu, 2026-09-05): Görevlerim listesinde mockup'taki gibi
     * mikro adımları inline çip olarak göstermek için — YENİ bir AI/yerel çağrı TETİKLEMEZ, sadece
     * daha önce `getBreakdown` ile hesaplanıp önbelleğe yazılmış bir sonuç varsa onu döner, yoksa null.
     */
    suspend fun findCached(taskTitle: String): TaskBreakdownResult? =
        cacheDao.find(normalize(taskTitle))?.toDomain()

    suspend fun getBreakdown(taskTitle: String, allowCloud: Boolean = true): TaskBreakdownResult {
        val cacheKey = normalize(taskTitle)

        cacheDao.find(cacheKey)?.let { cached ->
            return cached.toDomain()
        }

        val result = if (cloudProvider != null && allowCloud) {
            try {
                cloudProvider.breakDown(taskTitle)
            } catch (e: CancellationException) {
                throw e // yapısal eşzamanlılığı bozmamak için iptal her zaman yeniden fırlatılır
            } catch (e: Exception) {
                Log.w(TAG, "Bulut görev parçalama başarısız, yerel kural motoruna düşülüyor", e)
                localProvider.breakDown(taskTitle)
            }
        } else {
            localProvider.breakDown(taskTitle)
        }

        cacheDao.upsert(result.toEntity(cacheKey))
        return result
    }

    private fun normalize(taskTitle: String) = taskTitle.trim().lowercase(Locale.getDefault())

    companion object {
        private const val TAG = "FocusAssist/TaskBreakdownRepository"
    }
}
