package ru.mirea.newyearquiz.data.mapper

import ru.mirea.newyearquiz.data.local.PackEntity
import ru.mirea.newyearquiz.data.remote.ProductDto
import ru.mirea.newyearquiz.model.Pack

/**
 * Простые мапперы между слоями (DTO -> Entity -> Domain).
 *
 * Маппинг Product -> Pack (для отчёта):
 *  - title       -> название тематического пака вопросов;
 *  - description -> описание пака;
 *  - thumbnail   -> обложка пака;
 *  - rating      -> «сложность»: чем выше рейтинг, тем проще пак.
 */

/** Рейтинг DummyJSON (0..5) -> текстовая сложность пака. */
fun difficultyFromRating(rating: Double): String = when {
    rating >= 4.5 -> "ЛЕГКО"
    rating >= 4.0 -> "СРЕДНЕ"
    else -> "СЛОЖНО"
}

fun ProductDto.toEntity(): PackEntity = PackEntity(
    id = id,
    title = title,
    description = description,
    coverUrl = thumbnail,
    difficulty = difficultyFromRating(rating)
)

fun PackEntity.toDomain(): Pack = Pack(
    id = id,
    title = title,
    description = description,
    coverUrl = coverUrl,
    difficulty = difficulty,
    isFavorite = isFavorite,
    completed = completed
)
