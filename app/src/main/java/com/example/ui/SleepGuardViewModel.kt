package com.example.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.SleepPreferencesRepository
import com.example.system.SystemSleepController
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class SleepGuardViewModel(
  private val repository: SleepPreferencesRepository,
  private val controller: SystemSleepController,
) : ViewModel() {

  private val _uiState = MutableStateFlow(SleepGuardUiState())
  val uiState: StateFlow<SleepGuardUiState> = _uiState.asStateFlow()

  init {
    observePreferences()
    refreshSystemStatus()
  }

  private fun observePreferences() {
    viewModelScope.launch {
      repository.preferencesFlow.collect { prefs ->
        val now = System.currentTimeMillis()
        val remaining = (prefs.armedTargetMillis - now).coerceAtLeast(0L)
        if (prefs.armedTargetMillis > 0L && remaining == 0L) {
          repository.clearArmedTimer()
        }
        _uiState.update { state ->
          state.copy(
            selectedBedtimeMinutes = prefs.selectedBedtimeMinutes,
            pauseMediaOnLock = prefs.pauseMediaOnLock,
            armedTargetMillis = if (remaining > 0L) prefs.armedTargetMillis else 0L,
            armedDurationMillis = if (remaining > 0L) prefs.armedDurationMillis else 0L,
            remainingMillis = remaining,
            lastTriggeredMillis = prefs.lastTriggeredMillis,
          )
        }
      }
    }
  }

  fun refreshRemainingCountdown() {
    val target = _uiState.value.armedTargetMillis
    if (target <= 0L) return
    val remaining = (target - System.currentTimeMillis()).coerceAtLeast(0L)
    _uiState.update { it.copy(remainingMillis = remaining) }
    if (remaining == 0L) {
      viewModelScope.launch { repository.clearArmedTimer() }
    }
  }

  fun refreshSystemStatus() {
    _uiState.update { state ->
      state.copy(
        canWriteSystemSettings = controller.canWriteSystemSettings(),
        currentScreenTimeoutMillis = controller.getScreenTimeoutMillis(),
        isDeviceAdminActive = controller.isDeviceAdminActive(),
        canScheduleExactAlarms = controller.canScheduleExactAlarms(),
      )
    }
  }

  fun selectTab(tab: SleepTab) {
    _uiState.update { it.copy(selectedTab = tab) }
  }

  fun applyScreenTimeout(timeoutMillis: Long) {
    if (!controller.canWriteSystemSettings()) {
      _uiState.update {
        it.copy(statusMessage = "Allow 'Modify system settings' first to change screen timeout.")
      }
      return
    }
    val success = controller.setScreenTimeoutMillis(timeoutMillis)
    refreshSystemStatus()
    _uiState.update {
      it.copy(
        statusMessage =
          if (success) {
            "OS Screen Timeout updated to ${formatTimeoutLabel(timeoutMillis)} (0% app battery)."
          } else {
            "Could not update system timeout on this device. Use Display Settings instead."
          }
      )
    }
  }

  fun selectBedtimeMinutes(minutes: Int) {
    viewModelScope.launch { repository.setSelectedBedtimeMinutes(minutes) }
  }

  fun togglePauseMediaOnLock(enabled: Boolean) {
    viewModelScope.launch { repository.setPauseMediaOnLock(enabled) }
  }

  fun armBedtimeLock() {
    val state = _uiState.value
    val durationMillis = state.selectedBedtimeMinutes * 60_000L
    val targetMillis = System.currentTimeMillis() + durationMillis
    controller.scheduleBedtimeLock(targetMillis, state.pauseMediaOnLock)
    viewModelScope.launch {
      repository.setArmedTimer(targetMillis = targetMillis, durationMillis = durationMillis)
    }
    _uiState.update {
      it.copy(
        armedTargetMillis = targetMillis,
        armedDurationMillis = durationMillis,
        remainingMillis = durationMillis,
        statusMessage =
          "Bedtime lock armed for ${state.selectedBedtimeMinutes}m. You can close this app now.",
      )
    }
  }

  fun cancelBedtimeLock() {
    controller.cancelBedtimeLock()
    viewModelScope.launch { repository.clearArmedTimer() }
    _uiState.update {
      it.copy(
        armedTargetMillis = 0L,
        armedDurationMillis = 0L,
        remainingMillis = 0L,
        statusMessage = "Bedtime lock timer cancelled.",
      )
    }
  }

  fun testLockNow() {
    val locked = controller.lockScreenNow()
    if (!locked) {
      _uiState.update {
        it.copy(statusMessage = "Enable Instant Lock (Device Admin) first to lock immediately.")
      }
    }
  }

  fun disableDeviceAdmin() {
    val removed = controller.disableDeviceAdmin()
    refreshSystemStatus()
    if (removed) {
      _uiState.update { it.copy(statusMessage = "Device Admin lock permission removed.") }
    }
  }

  fun clearStatusMessage() {
    _uiState.update { it.copy(statusMessage = null) }
  }

  class Factory(
    private val repository: SleepPreferencesRepository,
    private val controller: SystemSleepController,
  ) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
      return SleepGuardViewModel(repository, controller) as T
    }
  }
}

fun formatTimeoutLabel(millis: Long): String {
  val totalSeconds = (millis / 1000L).coerceAtLeast(0L)
  return when {
    totalSeconds >= 3600L -> {
      val hours = totalSeconds / 3600L
      val mins = (totalSeconds % 3600L) / 60L
      if (mins > 0) "${hours}h ${mins}m" else "${hours}h"
    }
    totalSeconds >= 60L -> {
      val mins = totalSeconds / 60L
      val secs = totalSeconds % 60L
      if (secs > 0) "${mins}m ${secs}s" else "${mins} min"
    }
    else -> "${totalSeconds} sec"
  }
}

fun formatCountdownClock(millis: Long): String {
  val totalSeconds = ((millis + 999L) / 1000L).coerceAtLeast(0L)
  val hours = totalSeconds / 3600L
  val minutes = (totalSeconds % 3600L) / 60L
  val seconds = totalSeconds % 60L
  return if (hours > 0) {
    String.format("%d:%02d:%02d", hours, minutes, seconds)
  } else {
    String.format("%02d:%02d", minutes, seconds)
  }
}
