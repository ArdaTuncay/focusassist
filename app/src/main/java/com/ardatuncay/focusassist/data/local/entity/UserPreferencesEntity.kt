package com.ardatuncay.focusassist.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Tek satırlık tercih tablosu (id her zaman SINGLETON_ID). Ayrı bir key-value tablosu yerine
 * bu basit yaklaşım tercih edildi çünkü v1'de sadece birkaç sabit tercih var.
 */
@Entity(tableName = "user_preferences")
data class UserPreferencesEntity(
    @PrimaryKey val id: Int = SINGLETON_ID,
    val distractionNudgesEnabled: Boolean = true,
    val nudgePollingIntervalSeconds: Int = 3,
    val breakDurationMinutes: Int = 5,
    val gentleToneEnabled: Boolean = true
) {
    companion object {
        const val SINGLETON_ID = 0
    }
}
