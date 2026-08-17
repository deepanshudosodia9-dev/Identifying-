package com.example.data.local

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.data.model.ThingEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface ThingDao {
    @Query("SELECT * FROM identified_things ORDER BY timestamp DESC")
    fun getAllThings(): Flow<List<ThingEntity>>

    @Query("SELECT * FROM identified_things WHERE isFavorite = 1 ORDER BY timestamp DESC")
    fun getFavoriteThings(): Flow<List<ThingEntity>>

    @Query("SELECT * FROM identified_things WHERE objectName LIKE '%' || :query || '%' OR category LIKE '%' || :query || '%' OR explanation LIKE '%' || :query || '%' ORDER BY timestamp DESC")
    fun searchThings(query: String): Flow<List<ThingEntity>>

    @Query("SELECT * FROM identified_things WHERE id = :id LIMIT 1")
    fun getThingById(id: Long): Flow<ThingEntity?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertThing(thing: ThingEntity): Long

    @Update
    suspend fun updateThing(thing: ThingEntity)

    @Delete
    suspend fun deleteThing(thing: ThingEntity)

    @Query("DELETE FROM identified_things WHERE id = :id")
    suspend fun deleteThingById(id: Long)

    @Query("DELETE FROM identified_things")
    suspend fun clearAll()

    @Query("UPDATE identified_things SET isFavorite = :isFavorite WHERE id = :id")
    suspend fun updateFavoriteStatus(id: Long, isFavorite: Boolean)

    @Query("SELECT COUNT(*) FROM identified_things")
    suspend fun getCount(): Int
}
