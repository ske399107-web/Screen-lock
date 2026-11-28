package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Alarm
import androidx.compose.material.icons.rounded.BatterySaver
import androidx.compose.material.icons.rounded.Bedtime
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.MusicOff
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.TouchApp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.ui.BedtimeDurationOptions
import com.example.ui.DefaultTimeoutPresets
import com.example.ui.SleepGuardUiState
import com.example.ui.components.SleepTimerDial
import com.example.ui.formatTimeoutLabel

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SleepGuardScreen(
  uiState: SleepGuardUiState,
  onSelectTimeout: (Long) -> Unit,
  onGrantWriteSettings: () -> Unit,
  onSelectBedtimeMinutes: (Int) -> Unit,
  onTogglePauseMedia: (Boolean) -> Unit,
  onArmBedtimeLock: () -> Unit,
  onCancelBedtimeLock: () -> Unit,
  onRequestDeviceAdmin: () -> Unit,
  onRequestExactAlarm: () -> Unit,
  onTestLockNow: () -> Unit,
  modifier: Modifier = Modifier,
) {
  Box(
    modifier = modifier.fillMaxSize(),
    contentAlignment = Alignment.TopCenter,
  ) {
    LazyColumn(
      modifier = Modifier.widthIn(max = 620.dp).fillMaxSize(),
      contentPadding = PaddingValues(horizontal = 20.dp, vertical = 16.dp),
      verticalArrangement = Arrangement.spacedBy(18.dp),
    ) {
      // Hero Header
      item {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Row(
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
              Surface(
                shape = CircleShape,
                color = MaterialTheme.colorScheme.primaryContainer,
                modifier = Modifier.size(40.dp),
              ) {
                Box(contentAlignment = Alignment.Center) {
                  Icon(
                    imageVector = Icons.Rounded.Bedtime,
                    contentDescription = stringResource(R.string.app_name),
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(22.dp),
                  )
                }
              }
              Text(
                text = stringResource(R.string.app_name),
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.onBackground,
              )
            }

            Surface(
              shape = RoundedCornerShape(999.dp),
              color = MaterialTheme.colorScheme.tertiaryContainer,
              border =
                BorderStroke(
                  1.dp,
                  MaterialTheme.colorScheme.tertiary.copy(alpha = 0.4f),
                ),
            ) {
              Row(
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
              ) {
                Icon(
                  imageVector = Icons.Rounded.BatterySaver,
                  contentDescription = null,
                  tint = MaterialTheme.colorScheme.tertiary,
                  modifier = Modifier.size(15.dp),
                )
                Text(
                  text = stringResource(R.string.badge_zero_battery),
                  style = MaterialTheme.typography.labelSmall,
                  color = MaterialTheme.colorScheme.onTertiaryContainer,
                  fontWeight = FontWeight.SemiBold,
                )
              }
            }
          }

          Text(
            text = stringResource(R.string.header_subtitle),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
      }

      // Card 1: Native OS Touch-Inactivity Auto-Lock
      item {
        Surface(
          shape = MaterialTheme.shapes.large,
          color = MaterialTheme.colorScheme.surfaceContainer,
          border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
          modifier = Modifier.fillMaxWidth(),
        ) {
          Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
          ) {
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.Top,
            ) {
              Row(
                modifier = Modifier.weight(1f),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically,
              ) {
                Surface(
                  shape = RoundedCornerShape(12.dp),
                  color = MaterialTheme.colorScheme.primaryContainer,
                  modifier = Modifier.size(38.dp),
                ) {
                  Box(contentAlignment = Alignment.Center) {
                    Icon(
                      imageVector = Icons.Rounded.TouchApp,
                      contentDescription = null,
                      tint = MaterialTheme.colorScheme.primary,
                      modifier = Modifier.size(20.dp),
                    )
                  }
                }
                Column {
                  Text(
                    text = stringResource(R.string.card_os_timeout_title),
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                  )
                  Text(
                    text = stringResource(R.string.label_current_timeout) +
                      ": " +
                      formatTimeoutLabel(uiState.currentScreenTimeoutMillis),
                    style = MaterialTheme.typography.bodyMedium,
                    color =
                      if (uiState.isFifteenMinuteTimeoutActive) {
                        MaterialTheme.colorScheme.tertiary
                      } else {
                        MaterialTheme.colorScheme.primary
                      },
                    fontWeight = FontWeight.SemiBold,
                  )
                }
              }

              if (uiState.isFifteenMinuteTimeoutActive) {
                Surface(
                  shape = RoundedCornerShape(999.dp),
                  color = MaterialTheme.colorScheme.tertiaryContainer,
                ) {
                  Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                  ) {
                    Icon(
                      imageVector = Icons.Rounded.CheckCircle,
                      contentDescription = null,
                      tint = MaterialTheme.colorScheme.tertiary,
                      modifier = Modifier.size(14.dp),
                    )
                    Text(
                      text = "15m Ready",
                      style = MaterialTheme.typography.labelSmall,
                      color = MaterialTheme.colorScheme.onTertiaryContainer,
                    )
                  }
                }
              }
            }

            Text(
              text = stringResource(R.string.card_os_timeout_subtitle),
              style = MaterialTheme.typography.bodyMedium,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )

            FlowRow(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.spacedBy(8.dp),
              verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              DefaultTimeoutPresets.forEach { preset ->
                val isSelected = uiState.currentScreenTimeoutMillis == preset.millis
                TimeoutPresetChip(
                  label =
                    if (preset.isSleepRecommended) {
                      stringResource(R.string.label_recommended_15m)
                    } else {
                      preset.label
                    },
                  isSelected = isSelected,
                  isRecommended = preset.isSleepRecommended,
                  onClick = { onSelectTimeout(preset.millis) },
                  modifier = Modifier.testTag("timeout_preset_${preset.label}"),
                )
              }
            }

            AnimatedVisibility(
              visible = !uiState.canWriteSystemSettings,
              enter = fadeIn() + expandVertically(),
              exit = fadeOut() + shrinkVertically(),
            ) {
              Surface(
                shape = MaterialTheme.shapes.medium,
                color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.65f),
                border =
                  BorderStroke(
                    1.dp,
                    MaterialTheme.colorScheme.secondary.copy(alpha = 0.35f),
                  ),
              ) {
                Column(
                  modifier = Modifier.fillMaxWidth().padding(14.dp),
                  verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                  Text(
                    text = stringResource(R.string.msg_write_settings_required),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSecondaryContainer,
                  )
                  Button(
                    onClick = onGrantWriteSettings,
                    colors =
                      ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.secondary,
                        contentColor = MaterialTheme.colorScheme.onSecondary,
                      ),
                    modifier =
                      Modifier.fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .testTag("grant_write_settings_button"),
                  ) {
                    Icon(
                      imageVector = Icons.Rounded.Settings,
                      contentDescription = null,
                      modifier = Modifier.size(18.dp),
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(stringResource(R.string.btn_grant_write_settings))
                  }
                }
              }
            }
          }
        }
      }

      // Card 2: One-Shot Bedtime Video Lock
      item {
        val cardBrush =
          Brush.verticalGradient(
            colors =
              listOf(
                MaterialTheme.colorScheme.surfaceContainerHigh,
                MaterialTheme.colorScheme.surfaceContainer,
              )
          )
        Surface(
          shape = MaterialTheme.shapes.large,
          color = MaterialTheme.colorScheme.surfaceContainer,
          border =
            BorderStroke(
              width = 1.dp,
              color =
                if (uiState.isTimerArmed) {
                  MaterialTheme.colorScheme.secondary.copy(alpha = 0.55f)
                } else {
                  MaterialTheme.colorScheme.outlineVariant
                },
            ),
          modifier = Modifier.fillMaxWidth(),
        ) {
          Column(
            modifier = Modifier.background(cardBrush).padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
          ) {
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Column(modifier = Modifier.weight(1f)) {
                Text(
                  text = stringResource(R.string.card_bedtime_title),
                  style = MaterialTheme.typography.titleLarge,
                  color = MaterialTheme.colorScheme.onSurface,
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                  text =
                    if (uiState.isTimerArmed) {
                      stringResource(R.string.status_timer_armed)
                    } else {
                      stringResource(R.string.status_timer_idle)
                    },
                  style = MaterialTheme.typography.labelMedium,
                  color =
                    if (uiState.isTimerArmed) {
                      MaterialTheme.colorScheme.secondary
                    } else {
                      MaterialTheme.colorScheme.tertiary
                    },
                )
              }
            }

            Text(
              text = stringResource(R.string.card_bedtime_subtitle),
              style = MaterialTheme.typography.bodyMedium,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
              modifier = Modifier.fillMaxWidth(),
            )

            SleepTimerDial(
              isArmed = uiState.isTimerArmed,
              progress = uiState.timerProgress,
              remainingMillis = uiState.remainingMillis,
              selectedMinutes = uiState.selectedBedtimeMinutes,
            )

            AnimatedVisibility(visible = !uiState.isTimerArmed) {
              FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
                verticalArrangement = Arrangement.spacedBy(8.dp),
              ) {
                BedtimeDurationOptions.forEach { minutes ->
                  val selected = uiState.selectedBedtimeMinutes == minutes
                  TimeoutPresetChip(
                    label = "${minutes}m",
                    isSelected = selected,
                    isRecommended = minutes == 15,
                    onClick = { onSelectBedtimeMinutes(minutes) },
                    modifier = Modifier.testTag("bedtime_duration_${minutes}m"),
                  )
                }
              }
            }

            // Pause Media Toggle
            Surface(
              shape = MaterialTheme.shapes.medium,
              color = MaterialTheme.colorScheme.surface.copy(alpha = 0.6f),
              modifier = Modifier.fillMaxWidth(),
            ) {
              Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
              ) {
                Row(
                  modifier = Modifier.weight(1f).padding(end = 12.dp),
                  horizontalArrangement = Arrangement.spacedBy(10.dp),
                  verticalAlignment = Alignment.CenterVertically,
                ) {
                  Icon(
                    imageVector = Icons.Rounded.MusicOff,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(20.dp),
                  )
                  Column {
                    Text(
                      text = stringResource(R.string.label_pause_media),
                      style = MaterialTheme.typography.bodyLarge,
                      color = MaterialTheme.colorScheme.onSurface,
                      fontWeight = FontWeight.Medium,
                    )
                    Text(
                      text = stringResource(R.string.label_pause_media_desc),
                      style = MaterialTheme.typography.bodyMedium,
                      color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                  }
                }
                Switch(
                  checked = uiState.pauseMediaOnLock,
                  onCheckedChange = onTogglePauseMedia,
                  enabled = !uiState.isTimerArmed,
                  modifier = Modifier.testTag("pause_media_switch"),
                )
              }
            }

            // Primary Arm / Cancel CTA
            if (uiState.isTimerArmed) {
              OutlinedButton(
                onClick = onCancelBedtimeLock,
                border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.error),
                colors =
                  ButtonDefaults.outlinedButtonColors(
                    contentColor = MaterialTheme.colorScheme.error
                  ),
                modifier =
                  Modifier.fillMaxWidth()
                    .heightIn(min = 54.dp)
                    .testTag("arm_cancel_bedtime_button"),
              ) {
                Text(
                  text = stringResource(R.string.btn_cancel_lock),
                  style = MaterialTheme.typography.labelLarge,
                )
              }
            } else {
              Button(
                onClick = onArmBedtimeLock,
                modifier =
                  Modifier.fillMaxWidth()
                    .heightIn(min = 54.dp)
                    .testTag("arm_cancel_bedtime_button"),
              ) {
                Icon(
                  imageVector = Icons.Rounded.Lock,
                  contentDescription = null,
                  modifier = Modifier.size(18.dp),
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                  text = stringResource(R.string.btn_arm_lock, uiState.selectedBedtimeMinutes),
                  style = MaterialTheme.typography.labelLarge,
                )
              }
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

            // Instant Lock (Device Admin) & Exact Alarm Footer
            if (!uiState.isDeviceAdminActive) {
              Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(10.dp),
              ) {
                Text(
                  text = stringResource(R.string.hint_admin_optional),
                  style = MaterialTheme.typography.bodyMedium,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                OutlinedButton(
                  onClick = onRequestDeviceAdmin,
                  modifier =
                    Modifier.fillMaxWidth()
                      .heightIn(min = 48.dp)
                      .testTag("enable_device_admin_button"),
                ) {
                  Icon(
                    imageVector = Icons.Rounded.Security,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp),
                  )
                  Spacer(modifier = Modifier.width(8.dp))
                  Text(stringResource(R.string.btn_enable_admin))
                }
              }
            } else {
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
              ) {
                Row(
                  verticalAlignment = Alignment.CenterVertically,
                  horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                  Icon(
                    imageVector = Icons.Rounded.CheckCircle,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.tertiary,
                    modifier = Modifier.size(18.dp),
                  )
                  Text(
                    text = "Instant Lock Active",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.tertiary,
                  )
                }

                TextButton(
                  onClick = onTestLockNow,
                  modifier =
                    Modifier.minimumInteractiveComponentSize()
                      .testTag("test_lock_now_button"),
                ) {
                  Icon(
                    imageVector = Icons.Rounded.Lock,
                    contentDescription = null,
                    modifier = Modifier.size(16.dp),
                  )
                  Spacer(modifier = Modifier.width(6.dp))
                  Text(stringResource(R.string.btn_lock_now))
                }
              }
            }

            if (!uiState.canScheduleExactAlarms) {
              OutlinedButton(
                onClick = onRequestExactAlarm,
                modifier =
                  Modifier.fillMaxWidth()
                    .heightIn(min = 48.dp)
                    .testTag("grant_exact_alarm_button"),
              ) {
                Icon(
                  imageVector = Icons.Rounded.Alarm,
                  contentDescription = null,
                  modifier = Modifier.size(18.dp),
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text("Allow Exact Alarm Timing")
              }
            }
          }
        }
      }
    }
  }
}

@Composable
private fun TimeoutPresetChip(
  label: String,
  isSelected: Boolean,
  isRecommended: Boolean,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val containerColor =
    when {
      isSelected -> MaterialTheme.colorScheme.primaryContainer
      isRecommended -> MaterialTheme.colorScheme.surfaceContainerHigh
      else -> MaterialTheme.colorScheme.surface
    }
  val contentColor =
    when {
      isSelected -> MaterialTheme.colorScheme.onPrimaryContainer
      isRecommended -> MaterialTheme.colorScheme.secondary
      else -> MaterialTheme.colorScheme.onSurfaceVariant
    }
  val borderColor =
    when {
      isSelected -> MaterialTheme.colorScheme.primary
      isRecommended -> MaterialTheme.colorScheme.secondary.copy(alpha = 0.5f)
      else -> MaterialTheme.colorScheme.outline
    }

  Surface(
    shape = RoundedCornerShape(14.dp),
    color = containerColor,
    border = BorderStroke(if (isSelected) 1.5.dp else 1.dp, borderColor),
    modifier =
      modifier
        .heightIn(min = 48.dp)
        .clip(RoundedCornerShape(14.dp))
        .clickable(onClick = onClick),
  ) {
    Box(
      modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
      contentAlignment = Alignment.Center,
    ) {
      Text(
        text = label,
        style = MaterialTheme.typography.labelLarge,
        color = contentColor,
        fontWeight = if (isSelected || isRecommended) FontWeight.Bold else FontWeight.Medium,
      )
    }
  }
}
