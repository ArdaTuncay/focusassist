package com.ardatuncay.focusassist.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.ardatuncay.focusassist.domain.model.Task

@Entity(tableName = "tasks")
data class TaskEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val title: String,
    val isDone: Boolean = false,
    val createdAtMillis: Long = System.currentTimeMillis()
)

fun TaskEntity.toDomain() = Task(
    id = id,
    title = title,
    isDone = isDone,
    createdAtMillis = createdAtMillis
)

fun Task.toEntity() = TaskEntity(
    id = id,
    title = title,
    isDone = isDone,
    createdAtMillis = createdAtMillis
)
