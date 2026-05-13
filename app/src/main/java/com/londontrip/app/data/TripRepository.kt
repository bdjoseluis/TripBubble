package com.londontrip.app.data

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore by preferencesDataStore(name = "london_trip")

class TripRepository(private val context: Context) {

    private val gson = Gson()
    private val SITES_KEY    = stringPreferencesKey("sites")
    private val SCHEDULE_KEY = stringPreferencesKey("schedule")

    val sitesFlow: Flow<List<Site>> = context.dataStore.data.map { prefs ->
        val json = prefs[SITES_KEY] ?: "[]"
        gson.fromJson(json, object : TypeToken<List<Site>>() {}.type) ?: emptyList()
    }

    val scheduleFlow: Flow<List<ScheduleEntry>> = context.dataStore.data.map { prefs ->
        val json = prefs[SCHEDULE_KEY] ?: "[]"
        gson.fromJson(json, object : TypeToken<List<ScheduleEntry>>() {}.type) ?: emptyList()
    }

    suspend fun saveSites(sites: List<Site>) {
        context.dataStore.edit { it[SITES_KEY] = gson.toJson(sites) }
    }

    suspend fun saveSchedule(schedule: List<ScheduleEntry>) {
        context.dataStore.edit { it[SCHEDULE_KEY] = gson.toJson(schedule) }
    }
}
