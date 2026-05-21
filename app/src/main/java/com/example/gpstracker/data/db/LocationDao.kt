package com.example.gpstracker.data.db

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface LocationDao {
    @Insert
    suspend fun insert(location: LocationEntity)

    @Query("SELECT * FROM locations WHERE trackId = :trackId ORDER BY timestamp ASC")
    fun getLocationsForTrack(trackId: Long): Flow<List<LocationEntity>>

    @Query("DELETE FROM locations WHERE trackId = :trackId")
    suspend fun deleteLocationsForTrack(trackId: Long)

    @Query("SELECT COUNT(*) FROM locations WHERE trackId = :trackId")
    suspend fun getCountForTrack(trackId: Long): Int
}
