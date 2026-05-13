package com.londontrip.app.data

import android.app.Application
import android.location.Geocoder
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import java.util.Locale
import java.util.UUID

class TripViewModel(app: Application) : AndroidViewModel(app) {

    private val repo = TripRepository(app)

    private val _sites    = MutableStateFlow<List<Site>>(emptyList())
    val sites = _sites.asStateFlow()

    private val _schedule = MutableStateFlow<List<ScheduleEntry>>(emptyList())
    val schedule = _schedule.asStateFlow()

    private val _geocodeError = MutableStateFlow<String?>(null)
    val geocodeError = _geocodeError.asStateFlow()

    private val _geocoding = MutableStateFlow(false)
    val geocoding = _geocoding.asStateFlow()

    init {
        viewModelScope.launch {
            _sites.value    = repo.sitesFlow.first()
            _schedule.value = repo.scheduleFlow.first()
        }
    }

    // ── Sites ─────────────────────────────────────────────────────
    fun geocodeAndAdd(
        name: String,
        address: String,
        category: String,
        notes: String,
        onSuccess: () -> Unit
    ) {
        viewModelScope.launch {
            _geocoding.value    = true
            _geocodeError.value = null
            try {
                val geocoder = Geocoder(getApplication(), Locale.ENGLISH)
                val query    = if (address.contains("london", ignoreCase = true)) address
                               else "$address, London"
                @Suppress("DEPRECATION")
                val results  = geocoder.getFromLocationName(query, 1)
                if (results.isNullOrEmpty()) {
                    _geocodeError.value = "No se encontró \"$address\". Prueba en inglés."
                } else {
                    val loc  = results[0]
                    val site = Site(
                        id       = UUID.randomUUID().toString(),
                        name     = name.trim(),
                        address  = address.trim(),
                        category = category,
                        notes    = notes.trim(),
                        lat      = loc.latitude,
                        lng      = loc.longitude
                    )
                    val updated = _sites.value + site
                    _sites.value = updated
                    repo.saveSites(updated)
                    onSuccess()
                }
            } catch (e: Exception) {
                _geocodeError.value = "Error de geocodificación. Comprueba tu conexión."
            } finally {
                _geocoding.value = false
            }
        }
    }

    fun toggleVisited(id: String) {
        viewModelScope.launch {
            val updated = _sites.value.map { if (it.id == id) it.copy(visited = !it.visited) else it }
            _sites.value = updated
            repo.saveSites(updated)
        }
    }

    fun removeSite(id: String) {
        viewModelScope.launch {
            val updatedSites    = _sites.value.filter { it.id != id }
            val updatedSchedule = _schedule.value.filter { it.siteId != id }
            _sites.value    = updatedSites
            _schedule.value = updatedSchedule
            repo.saveSites(updatedSites)
            repo.saveSchedule(updatedSchedule)
        }
    }

    // ── Schedule ──────────────────────────────────────────────────
    fun addEntry(entry: ScheduleEntry) {
        viewModelScope.launch {
            val updated = _schedule.value + entry
            _schedule.value = updated
            repo.saveSchedule(updated)
        }
    }

    fun removeEntry(id: String) {
        viewModelScope.launch {
            val updated = _schedule.value.filter { it.id != id }
            _schedule.value = updated
            repo.saveSchedule(updated)
        }
    }

    fun clearGeocodeError() { _geocodeError.value = null }
}
