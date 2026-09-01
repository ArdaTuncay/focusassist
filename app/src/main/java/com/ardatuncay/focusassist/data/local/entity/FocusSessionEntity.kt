package com.ardatuncay.focusassist.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "focus_sessions")
data class FocusSessionEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val startedAtMillis: Long,
    val endedAtMillis: Long? = null,
    val plannedDurationMinutes: Int,
    val distractionCount: Int = 0,
    val wasCompleted: Boolean = false,
    // Faz 3: müdahale bildiriminde "[Görev adı] seni bekliyor" diyebilmek için. Opsiyonel — kullanıcı
    // görev seçmeden de genel bir odak oturumu başlatabilir (bkz. FocusScreen).
    val taskTitle: String? = null
)
