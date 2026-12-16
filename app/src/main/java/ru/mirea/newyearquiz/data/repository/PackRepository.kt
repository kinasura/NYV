package ru.mirea.newyearquiz.data.repository

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import ru.mirea.newyearquiz.data.local.PackDao
import ru.mirea.newyearquiz.data.mapper.toDomain
import ru.mirea.newyearquiz.data.mapper.toEntity
import ru.mirea.newyearquiz.data.remote.QuizApi
import ru.mirea.newyearquiz.model.Pack

/**
 * Repository — единая точка доступа к данным для UI.
 *
 * Офлайн-первый подход:
 *  - UI подписан на observePacks() -> данные приходят мгновенно из Room (кэш);
 *  - refresh() ходит в сеть и обновляет Room, Flow сам эмитит новый список;
 *  - при отсутствии сети refresh() возвращает Result.failure, кэш не затирается.
 */
class PackRepository(
    private val api: QuizApi,
    private val dao: PackDao
) {

    /** Источник истины для UI — Flow из Room. */
    fun observePacks(): Flow<List<Pack>> =
        dao.observeAll().map { list -> list.map { it.toDomain() } }

    /** Пак по id — для экрана деталей. */
    fun observePack(id: Int): Flow<Pack?> =
        dao.observeById(id).map { it?.toDomain() }

    /** Сетевое обновление с сохранением пользовательских отметок (избранное/пройдено). */
    suspend fun refresh(): Result<Unit> = withContext(Dispatchers.IO) {
        runCatching {
            val remote = api.getProducts().products
            // Сохраняем isFavorite/completed у уже существующих записей
            val old = dao.observeAll().first().associateBy { it.id }
            val merged = remote.map { dto ->
                val existing = old[dto.id]
                dto.toEntity().copy(
                    isFavorite = existing?.isFavorite ?: false,
                    completed = existing?.completed ?: false
                )
            }
            dao.upsertAll(merged)
        }
    }

    /** Пользовательское действие: ⭐ в избранное / убрать из избранного. */
    suspend fun toggleFavorite(id: Int, current: Boolean) =
        withContext(Dispatchers.IO) { dao.setFavorite(id, !current) }

    /** Пользовательское действие: отметить пак пройденным / снять отметку. */
    suspend fun toggleCompleted(id: Int, current: Boolean) =
        withContext(Dispatchers.IO) { dao.setCompleted(id, !current) }
}
