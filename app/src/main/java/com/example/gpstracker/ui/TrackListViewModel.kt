package com.example.gpstracker.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.asLiveData
import androidx.lifecycle.viewModelScope
import com.example.gpstracker.data.db.TrackEntity
import com.example.gpstracker.data.repository.LocationRepository
import kotlinx.coroutines.launch

class TrackListViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = LocationRepository(application)
    val tracks = repository.allTracks.asLiveData()

    fun deleteTrack(track: TrackEntity) {
        viewModelScope.launch { repository.deleteTrack(track) }
    }
}
