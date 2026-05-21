package com.example.gpstracker.data.repository

import android.content.Context
import com.example.gpstracker.data.db.AppDatabase
import com.example.gpstracker.data.db.LocationEntity
import com.example.gpstracker.data.db.TrackEntity
import kotlinx.coroutines.flow.Flow
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class LocationRepository(context: Context) {
    private val db = AppDatabase.getInstance(context)
    private val locationDao = db.locationDao()
    private val trackDao = db.trackDao()

    val allTracks: Flow<List<TrackEntity>> = trackDao.getAllTracks()

    suspend fun startNewTrack(): Long {
        val name = SimpleDateFormat("MM/dd HH:mm", Locale.getDefault()).format(Date())
        return trackDao.insert(TrackEntity(name = name))
    }

    suspend fun stopTrack(trackId: Long) {
        val track = trackDao.getById(trackId) ?: return
        val count = locationDao.getCountForTrack(trackId)
        trackDao.update(track.copy(endTime = System.currentTimeMillis(), pointCount = count))
    }

    suspend fun insertLocation(location: LocationEntity) {
        locationDao.insert(location)
    }

    fun getLocationsForTrack(trackId: Long): Flow<List<LocationEntity>> =
        locationDao.getLocationsForTrack(trackId)

    suspend fun deleteTrack(track: TrackEntity) {
        trackDao.delete(track)
    }
}
