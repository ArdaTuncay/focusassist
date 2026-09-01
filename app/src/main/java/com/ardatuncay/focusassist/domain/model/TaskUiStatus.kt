package com.ardatuncay.focusassist.domain.model

/**
 * Task'ın v1'de bir bitiş tarihi yok, bu yüzden "kaçırılmış görev" kavramı yok — bunun yerine,
 * uzun süredir tamamlanmamış görevler için nötr bir "bekliyor" durumu var. WAITING KESİNLİKLE bir
 * ceza/başarısızlık göstergesi DEĞİL (roadmap.md Faz 4 guilt-free ilkesi): kırmızı yok, "kaçırdın"/
 * "geciktin" gibi bir dil yok — sadece hafif bir görsel ayrım ve nötr bir metin ("Bu görev bekliyor").
 */
enum class TaskUiStatus { ACTIVE, DONE, WAITING }

object TaskStatusEvaluator {

    // 3 gün: "henüz yeni" ile "bir süredir listede duruyor" arasında makul, keyfi olmayan bir eşik.
    // Bir uyarı/ceza değil, sadece kullanıcının gözünden kaçmasın diye hafif bir görsel ipucu.
    private const val WAITING_THRESHOLD_MILLIS = 3L * 24 * 60 * 60 * 1000

    fun evaluate(task: Task, nowMillis: Long = System.currentTimeMillis()): TaskUiStatus = when {
        task.isDone -> TaskUiStatus.DONE
        nowMillis - task.createdAtMillis >= WAITING_THRESHOLD_MILLIS -> TaskUiStatus.WAITING
        else -> TaskUiStatus.ACTIVE
    }
}
