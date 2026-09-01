package com.ardatuncay.focusassist.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Kullanıcının "dağıtıcı" olarak işaretlediği yüklü uygulama (roadmap.md Faz 3 — Faz 0'daki sabit
 * listenin yerini alıyor). [label] PackageManager'dan seçim ekranında bir kez okunup burada
 * saklanıyor ki bildirim gösterirken tekrar PackageManager sorgusu gerekmesin.
 */
@Entity(tableName = "distractor_apps")
data class DistractorAppEntity(
    @PrimaryKey val packageName: String,
    val label: String,
    val addedAtMillis: Long = System.currentTimeMillis()
)
