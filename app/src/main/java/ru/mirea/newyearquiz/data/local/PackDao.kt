package ru.mirea.newyearquiz.data.local

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import kotlinx.coroutines.flow.Flow

/**
 * DAO — точки доступа к данным. Room генерирует реализацию через KSP.
 * observeAll() возвращает Flow: при любом изменении таблицы UI перерисзуется сам.
 */
@Dao
interface PackDao {

    @Query("SELECT * FROM packs ORDER BY isFavorite DESC, title")
    fun observeAll(): Flow<List<PackEntity>>

    @Query("SELECT * FROM packs WHERE id = :id")
    fun observeById(id: Int): Flow<PackEntity?>

    /** INSERT OR UPDATE по первичному ключу (Room >= 2.5). */
    @Upsert
    suspend fun upsertAll(packs: List<PackEntity>)

    @Query("UPDATE packs SET isFavorite = :fav WHERE id = :id")
    suspend fun setFavorite(id: Int, fav: Boolean)

    @Query("UPDATE packs SET completed = :done WHERE id = :id")
    suspend fun setCompleted(id: Int, done: Boolean)

    @Query("SELECT COUNT(*) FROM packs")
    suspend fun count(): Int
}
