package com.example

import com.example.ui.SleepGuardUiState
import com.example.ui.formatCountdownClock
import com.example.ui.formatTimeoutLabel
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ExampleUnitTest {
  @Test
  fun `timeout formatter displays readable durations`() {
    assertEquals("30 sec", formatTimeoutLabel(30_000L))
    assertEquals("15 min", formatTimeoutLabel(900_000L))
    assertEquals("1h", formatTimeoutLabel(3_600_000L))
  }

  @Test
  fun `countdown formatter displays mm ss and hh mm ss`() {
    assertEquals("15:00", formatCountdownClock(900_000L))
    assertEquals("00:59", formatCountdownClock(59_000L))
    assertEquals("1:00:00", formatCountdownClock(3_600_000L))
  }

  @Test
  fun `ui state computes armed progress and 15 minute flag`() {
    val state =
      SleepGuardUiState(
        currentScreenTimeoutMillis = 900_000L,
        armedTargetMillis = 1_000L,
        armedDurationMillis = 100_000L,
        remainingMillis = 50_000L,
      )
    assertTrue(state.isFifteenMinuteTimeoutActive)
    assertTrue(state.isTimerArmed)
    assertEquals(0.5f, state.timerProgress, 0.001f)

    val idleState = state.copy(remainingMillis = 0L)
    assertFalse(idleState.isTimerArmed)
    assertEquals(0f, idleState.timerProgress, 0.001f)
  }
}
