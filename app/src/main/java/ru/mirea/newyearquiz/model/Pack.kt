package ru.mirea.newyearquiz.model

/**
 * Domain-модель — то, что видит UI. Не знает ни про Retrofit, ни про Room.
 */
data class Pack(
    val id: Int,
    val title: String,
    val description: String,
    val coverUrl: String,
    /** "ЛЕГКО" / "СРЕДНЕ" / "СЛОЖНО" — вычисляется из рейтинга DummyJSON. */
    val difficulty: String,
    val isFavorite: Boolean = false,
    val completed: Boolean = false
)
