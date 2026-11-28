package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.sleepLockDataStore: DataStore<Preferences> by preferencesDataStore(
  name = "sleep_lock_prefs"
)

data class SleepPreferences(
  val armedTargetMillis: Long = 0L,
  val armedDurationMillis: Long = 0L,
  val selectedBedtimeMinutes: Int = 15,
  val pauseMediaOnLock: Boolean = true,
  val lastTriggeredMillis: Long = 0L,
)

class SleepPreferencesRepository(private val context: Context) {

  private object Keys {
    val ARMED_TARGET_MILLIS = longPreferencesKey("armed_target_millis")
    val ARMED_DURATION_MILLIS = longPreferencesKey("armed_duration_millis")
    val SELECTED_BEDTIME_MINUTES = intPreferencesKey("selected_bedtime_minutes")
    val PAUSE_MEDIA_ON_LOCK = booleanPreferencesKey("pause_media_on_lock")
    val LAST_TRIGGERED_MILLIS = longPreferencesKey("last_triggered_millis")
  }

  val preferencesFlow: Flow<SleepPreferences> =
    context.sleepLockDataStore.data.map { prefs ->
      SleepPreferences(
        armedTargetMillis = prefs[Keys.ARMED_TARGET_MILLIS] ?: 0L,
        armedDurationMillis = prefs[Keys.ARMED_DURATION_MILLIS] ?: 0L,
        selectedBedtimeMinutes = prefs[Keys.SELECTED_BEDTIME_MINUTES] ?: 15,
        pauseMediaOnLock = prefs[Keys.PAUSE_MEDIA_ON_LOCK] ?: true,
        lastTriggeredMillis = prefs[Keys.LAST_TRIGGERED_MILLIS] ?: 0L,
      )
    }

  suspend fun setSelectedBedtimeMinutes(minutes: Int) {
    context.sleepLockDataStore.edit { prefs ->
      prefs[Keys.SELECTED_BEDTIME_MINUTES] = minutes.coerceIn(1, 180)
    }
  }

  suspend fun setPauseMediaOnLock(enabled: Boolean) {
    context.sleepLockDataStore.edit { prefs ->
      prefs[Keys.PAUSE_MEDIA_ON_LOCK] = enabled
    }
  }

  suspend fun setArmedTimer(targetMillis: Long, durationMillis: Long) {
    context.sleepLockDataStore.edit { prefs ->
      prefs[Keys.ARMED_TARGET_MILLIS] = targetMillis
      prefs[Keys.ARMED_DURATION_MILLIS] = durationMillis
    }
  }

  suspend fun clearArmedTimer(triggeredAtMillis: Long? = null) {
    context.sleepLockDataStore.edit { prefs ->
      prefs[Keys.ARMED_TARGET_MILLIS] = 0L
      prefs[Keys.ARMED_DURATION_MILLIS] = 0L
      if (triggeredAtMillis != null) {
        prefs[Keys.LAST_TRIGGERED_MILLIS] = triggeredAtMillis
      }
    }
  }
}
