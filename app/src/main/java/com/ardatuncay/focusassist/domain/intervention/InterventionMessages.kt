package com.ardatuncay.focusassist.domain.intervention

data class InterventionContent(val title: String, val text: String)

/**
 * Tüm tonlarda ortak kural: YARGILAMAYAN, suçlamayan dil (guilt-free tasarım ilkesi,
 * bkz. roadmap.md/CLAUDE.md). "Esprili" ton bile alay etmiyor, sadece daha hafif bir dil kullanıyor.
 */
object InterventionMessages {

    fun build(tone: InterventionTone, appLabel: String, taskTitle: String?): InterventionContent =
        when (tone) {
            InterventionTone.GENTLE -> gentle(appLabel, taskTitle)
            InterventionTone.DIRECT -> direct(appLabel, taskTitle)
            InterventionTone.PLAYFUL -> playful(appLabel, taskTitle)
        }

    private fun gentle(appLabel: String, taskTitle: String?) = InterventionContent(
        title = "Dikkatin dağılmış olabilir",
        text = if (taskTitle != null) {
            "$appLabel'a geçtin. \"$taskTitle\" seni bekliyor — geri dönmek ister misin?"
        } else {
            "$appLabel'a geçtin. Odaklanmaya devam etmek ister misin?"
        }
    )

    private fun direct(appLabel: String, taskTitle: String?) = InterventionContent(
        title = "Odak molası bitti mi?",
        text = if (taskTitle != null) {
            "$appLabel açık. \"$taskTitle\" için geri dön."
        } else {
            "$appLabel açık. Odak moduna dön."
        }
    )

    private fun playful(appLabel: String, taskTitle: String?) = InterventionContent(
        title = "Yakalandın (şaka şaka)",
        text = if (taskTitle != null) {
            "$appLabel seni çağırdı ama \"$taskTitle\" hâlâ orada duruyor, unutmadı seni."
        } else {
            "$appLabel cazip geldi galiba. Odağa dönmeye ne dersin?"
        }
    )
}
