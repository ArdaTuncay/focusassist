package com.ardatuncay.focusassist.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.ardatuncay.focusassist.domain.breakdown.BreakdownSource
import com.ardatuncay.focusassist.domain.breakdown.MicroStep
import com.ardatuncay.focusassist.domain.breakdown.TaskBreakdownResult

private const val STEP_DELIMITER = "\n"

/**
 * normalizedTaskTitle (trim + lowercase) doğrudan önbellek anahtarı olarak kullanılıyor —
 * ayrı bir hash fonksiyonuna gerek yok, görev metinleri zaten kısa ve karşılaştırma için yeterli.
 * Adımlar bir TypeConverter/JSON kütüphanesi yerine basit newline-ayraçlı bir string olarak
 * saklanıyor (mikro adım metinleri tek satırlık cümleler, newline içermez) — bu sayede
 * org.json gibi Android-stub'lı sınıflara bağımlı olmadan saf JVM unit testiyle doğrulanabiliyor.
 */
@Entity(tableName = "task_breakdown_cache")
data class TaskBreakdownCacheEntity(
    @PrimaryKey val normalizedTaskTitle: String,
    val stepsText: String,
    val source: String,
    val createdAtMillis: Long = System.currentTimeMillis()
)

fun TaskBreakdownCacheEntity.toDomain(): TaskBreakdownResult {
    val steps = stepsText.split(STEP_DELIMITER)
        .filter { it.isNotEmpty() }
        .mapIndexed { index, text -> MicroStep(order = index + 1, text = text) }
    return TaskBreakdownResult(steps = steps, source = BreakdownSource.valueOf(source))
}

fun TaskBreakdownResult.toEntity(normalizedTaskTitle: String): TaskBreakdownCacheEntity {
    val stepsText = steps.sortedBy { it.order }.joinToString(STEP_DELIMITER) { it.text }
    return TaskBreakdownCacheEntity(
        normalizedTaskTitle = normalizedTaskTitle,
        stepsText = stepsText,
        source = source.name
    )
}
