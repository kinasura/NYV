package ru.mirea.newyearquiz.data.local

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Entity Room — строка таблицы "packs".
 * Здесь же хранится состояние избранного (isFavorite) и отметка «пак пройден»
 * (completed) — пользовательские действия, которые должны переживать перезапуск.
 */
@Entity(tableName = "packs")
data class PackEntity(
    @PrimaryKey
    val id: Int,

    val title: String,
    val description: String,
    val coverUrl: String,
    val difficulty: String,

    @ColumnInfo(defaultValue = "0")
    val isFavorite: Boolean = false,

    @ColumnInfo(defaultValue = "0")
    val completed: Boolean = false
)
