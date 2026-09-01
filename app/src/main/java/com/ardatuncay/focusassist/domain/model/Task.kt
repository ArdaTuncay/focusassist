package com.ardatuncay.focusassist.domain.model

data class Task(
    val id: Long = 0L,
    val title: String,
    val isDone: Boolean = false,
    val createdAtMillis: Long = System.currentTimeMillis()
)
