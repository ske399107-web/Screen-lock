package com.example.ui

enum class SleepTab {
  SLEEP_GUARD,
  SYSTEM_GUIDE,
}

data class TimeoutPreset(
  val label: String,
  val millis: Long,
  val isSleepRecommended: Boolean = false,
)

val DefaultTimeoutPresets =
  listOf(
    TimeoutPreset("1m", 60_000L),
    TimeoutPreset("2m", 120_000L),
    TimeoutPreset("5m", 300_000L),
    TimeoutPreset("10m", 600_000L),
    TimeoutPreset("15m", 900_000L, isSleepRecommended = true),
    TimeoutPreset("30m", 1_800_000L),
  )

val BedtimeDurationOptions = listOf(10, 15, 30, 45, 60)

data class SleepGuardUiState(
  val selectedTab: SleepTab = SleepTab.SLEEP_GUARD,
  val canWriteSystemSettings: Boolean = false,
  val currentScreenTimeoutMillis: Long = 60_000L,
  val isDeviceAdminActive: Boolean = false,
  val canScheduleExactAlarms: Boolean = true,
  val selectedBedtimeMinutes: Int = 15,
  val pauseMediaOnLock: Boolean = true,
  val armedTargetMillis: Long = 0L,
  val armedDurationMillis: Long = 0L,
  val remainingMillis: Long = 0L,
  val lastTriggeredMillis: Long = 0L,
  val statusMessage: String? = null,
) {
  val isTimerArmed: Boolean
    get() = armedTargetMillis > 0L && remainingMillis > 0L

  val isFifteenMinuteTimeoutActive: Boolean
    get() = currentScreenTimeoutMillis == 900_000L

  val timerProgress: Float
    get() =
      if (!isTimerArmed || armedDurationMillis <= 0L) {
        0f
      } else {
        (remainingMillis.toFloat() / armedDurationMillis.toFloat()).coerceIn(0f, 1f)
      }
}
