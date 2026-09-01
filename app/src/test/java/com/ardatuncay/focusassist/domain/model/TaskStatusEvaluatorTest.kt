package com.ardatuncay.focusassist.domain.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Test

class TaskStatusEvaluatorTest {

    private val threeDaysMillis = 3L * 24 * 60 * 60 * 1000

    @Test
    fun `done task is always DONE regardless of age`() {
        val old = Task(title = "Eski görev", isDone = true, createdAtMillis = 0L)

        val status = TaskStatusEvaluator.evaluate(old, nowMillis = threeDaysMillis * 10)

        assertEquals(TaskUiStatus.DONE, status)
    }

    @Test
    fun `freshly created incomplete task is ACTIVE`() {
        val task = Task(title = "Yeni görev", isDone = false, createdAtMillis = 1_000L)

        val status = TaskStatusEvaluator.evaluate(task, nowMillis = 1_000L + 60_000L) // 1 dakika sonra

        assertEquals(TaskUiStatus.ACTIVE, status)
    }

    @Test
    fun `incomplete task older than threshold is WAITING`() {
        val task = Task(title = "Eski görev", isDone = false, createdAtMillis = 0L)

        val status = TaskStatusEvaluator.evaluate(task, nowMillis = threeDaysMillis + 1)

        assertEquals(TaskUiStatus.WAITING, status)
    }

    @Test
    fun `WAITING is never a punitive state - no separate FAILED or OVERDUE status exists`() {
        // Guilt-free ilkesi: enum'da ceza/başarısızlık ima eden bir değer OLMAMALI.
        val allStatuses = TaskUiStatus.entries.map { it.name }

        assertEquals(setOf("ACTIVE", "DONE", "WAITING"), allStatuses.toSet())
        assertNotEquals(true, allStatuses.any { it.contains("FAIL", ignoreCase = true) })
        assertNotEquals(true, allStatuses.any { it.contains("OVERDUE", ignoreCase = true) })
        assertNotEquals(true, allStatuses.any { it.contains("MISSED", ignoreCase = true) })
    }

    @Test
    fun `task exactly at the threshold is WAITING`() {
        val task = Task(title = "Sınırda görev", isDone = false, createdAtMillis = 0L)

        val status = TaskStatusEvaluator.evaluate(task, nowMillis = threeDaysMillis)

        assertEquals(TaskUiStatus.WAITING, status)
    }
}
