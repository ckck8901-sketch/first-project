package com.example.gpstracker.ui

import android.app.Application
import android.content.Intent
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.asLiveData
import androidx.lifecycle.switchMap
import androidx.lifecycle.viewModelScope
import com.example.gpstracker.data.db.LocationEntity
import com.example.gpstracker.data.repository.LocationRepository
import com.example.gpstracker.service.LocationService
import kotlinx.coroutines.launch

class MapViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = LocationRepository(application)

    private val _currentTrackId = MutableLiveData<Long>()
    val isTracking = MutableLiveData(false)

    val locations: LiveData<List<LocationEntity>> = _currentTrackId.switchMap { trackId ->
        repository.getLocationsForTrack(trackId).asLiveData()
    }

    fun loadTrack(trackId: Long) {
        _currentTrackId.value = trackId
    }

    fun startTracking() {
        viewModelScope.launch {
            val trackId = repository.startNewTrack()
            _currentTrackId.value = trackId
            isTracking.value = true

            val intent = Intent(getApplication(), LocationService::class.java).apply {
                action = LocationService.ACTION_START
                putExtra(LocationService.EXTRA_TRACK_ID, trackId)
            }
            getApplication<Application>().startForegroundService(intent)
        }
    }

    fun stopTracking() {
        isTracking.value = false
        val intent = Intent(getApplication(), LocationService::class.java).apply {
            action = LocationService.ACTION_STOP
        }
        getApplication<Application>().startService(intent)
    }
}
