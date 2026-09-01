package com.ardatuncay.focusassist.data.local.entity

import com.ardatuncay.focusassist.domain.model.Task
import org.junit.Assert.assertEquals
import org.junit.Test

class TaskEntityMappingTest {

    @Test
    fun `domain to entity and back preserves fields`() {
        val task = Task(id = 5L, title = "Bulaşıkları yıka", isDone = true, createdAtMillis = 123L)

        val roundTripped = task.toEntity().toDomain()

        assertEquals(task, roundTripped)
    }
}
