package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.BatterySaver
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.DisplaySettings
import androidx.compose.material.icons.rounded.LockClock
import androidx.compose.material.icons.rounded.OndemandVideo
import androidx.compose.material.icons.rounded.OpenInNew
import androidx.compose.material.icons.rounded.RadioButtonUnchecked
import androidx.compose.material.icons.rounded.RemoveModerator
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.ui.SleepGuardUiState
import com.example.ui.formatTimeoutLabel

@Composable
fun SystemGuideScreen(
  uiState: SleepGuardUiState,
  onApply15MinTimeout: () -> Unit,
  onGrantWriteSettings: () -> Unit,
  onOpenDisplaySettings: () -> Unit,
  onOpenSecuritySettings: () -> Unit,
  onOpenSleepGuardTab: () -> Unit,
  onDisableDeviceAdmin: () -> Unit,
  modifier: Modifier = Modifier,
) {
  Box(
    modifier = modifier.fillMaxSize(),
    contentAlignment = Alignment.TopCenter,
  ) {
    LazyColumn(
      modifier = Modifier.widthIn(max = 620.dp).fillMaxSize(),
      contentPadding = PaddingValues(horizontal = 20.dp, vertical = 16.dp),
      verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
      item {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
          Text(
            text = stringResource(R.string.guide_header_title),
            style = MaterialTheme.typography.headlineMedium,
            color = MaterialTheme.colorScheme.onBackground,
          )
          Text(
            text = stringResource(R.string.guide_header_subtitle),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
      }

      // Highlight Callout: Zero-Battery Truth
      item {
        Surface(
          shape = MaterialTheme.shapes.medium,
          color = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.7f),
          border = BorderStroke(1.dp, MaterialTheme.colorScheme.tertiary.copy(alpha = 0.4f)),
          modifier = Modifier.fillMaxWidth(),
        ) {
          Row(
            modifier = Modifier.padding(14.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.Top,
          ) {
            Icon(
              imageVector = Icons.Rounded.BatterySaver,
              contentDescription = null,
              tint = MaterialTheme.colorScheme.tertiary,
              modifier = Modifier.size(22.dp),
            )
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
              Text(
                text = "No Background App Needed",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onTertiaryContainer,
              )
              Text(
                text =
                  "Android already detects screen touches at the system level. Once you configure these 3 native phone settings, you can close SleepLock completely and use 0% battery.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onTertiaryContainer.copy(alpha = 0.9f),
              )
            }
          }
        }
      }

      // Step 1: Screen Timeout -> 15 min
      item {
        GuideStepCard(
          stepNumber = "STEP 1",
          icon = Icons.Rounded.DisplaySettings,
          title = "Screen Timeout -> 15 Minutes",
          pathText = "Settings > Display > Screen timeout",
          description =
            "If you don't touch the screen for 15 minutes, Android automatically turns off the display. Currently set to: ${formatTimeoutLabel(uiState.currentScreenTimeoutMillis)}.",
          badgeText = if (uiState.isFifteenMinuteTimeoutActive) "15m Active" else "Recommended",
          isDone = uiState.isFifteenMinuteTimeoutActive,
          primaryActionLabel =
            if (uiState.canWriteSystemSettings) {
              stringResource(R.string.btn_apply_15m)
            } else {
              stringResource(R.string.btn_grant_write_settings)
            },
          onPrimaryAction = {
            if (uiState.canWriteSystemSettings) onApply15MinTimeout() else onGrantWriteSettings()
          },
          primaryTag = "guide_apply_15m_button",
          secondaryActionLabel = stringResource(R.string.btn_open_settings),
          onSecondaryAction = onOpenDisplaySettings,
          secondaryTag = "guide_open_display_1_button",
        )
      }

      // Step 2: Screen Attention OFF
      item {
        GuideStepCard(
          stepNumber = "STEP 2",
          icon = Icons.Rounded.VisibilityOff,
          title = "Turn OFF \"Screen Attention\"",
          pathText = "Settings > Display > Screen attention / Smart Stay",
          description =
            "Some phones keep the screen awake using the front camera while your face is near. Turn this OFF so the 15-minute timer still locks the phone if you doze off.",
          primaryActionLabel = "Open Display Settings",
          onPrimaryAction = onOpenDisplaySettings,
          primaryTag = "guide_open_display_2_button",
        )
      }

      // Step 3: Lock After Screen Timeout -> Immediately
      item {
        GuideStepCard(
          stepNumber = "STEP 3",
          icon = Icons.Rounded.LockClock,
          title = "Lock Immediately on Timeout",
          pathText = "Settings > Security & privacy > Device lock > Gear icon > Lock after screen timeout",
          description =
            "Set \"Lock after screen timeout\" to \"Immediately\" (and enable Power button instantly locks) so the phone locks the moment the screen goes dark.",
          primaryActionLabel = "Open Security Settings",
          onPrimaryAction = onOpenSecuritySettings,
          primaryTag = "guide_open_security_button",
        )
      }

      // Step 4: Watching Videos at Night
      item {
        GuideStepCard(
          stepNumber = "STEP 4 • VIDEO APPS",
          icon = Icons.Rounded.OndemandVideo,
          title = "What if you fall asleep watching YouTube / Reels?",
          pathText = "Video apps block normal Screen Timeout",
          description =
            "Video players keep the screen awake even without touches. In YouTube, enable Settings > General > Remind me when it's bedtime—or arm SleepLock's 1-tap Bedtime Video Lock before sleeping (uses 1 OS alarm, 0% background CPU).",
          primaryActionLabel = "Go to Bedtime Video Lock",
          onPrimaryAction = onOpenSleepGuardTab,
          primaryTag = "guide_goto_bedtime_button",
        )
      }

      // Permissions & Device Admin Safety Card
      item {
        Surface(
          shape = MaterialTheme.shapes.large,
          color = MaterialTheme.colorScheme.surfaceContainer,
          border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
          modifier = Modifier.fillMaxWidth(),
        ) {
          Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
          ) {
            Row(
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              Icon(
                imageVector = Icons.Rounded.Security,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(20.dp),
              )
              Text(
                text = "System Permissions Status",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
              )
            }

            PermissionStatusRow(
              label = "Modify System Settings (Screen Timeout)",
              granted = uiState.canWriteSystemSettings,
            )
            PermissionStatusRow(
              label = "Device Admin (Instant Screen Lock)",
              granted = uiState.isDeviceAdminActive,
            )
            PermissionStatusRow(
              label = "Exact Alarm Timing",
              granted = uiState.canScheduleExactAlarms,
            )

            if (uiState.isDeviceAdminActive) {
              HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
              OutlinedButton(
                onClick = onDisableDeviceAdmin,
                colors =
                  ButtonDefaults.outlinedButtonColors(
                    contentColor = MaterialTheme.colorScheme.error
                  ),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.6f)),
                modifier =
                  Modifier.fillMaxWidth()
                    .heightIn(min = 48.dp)
                    .testTag("disable_admin_button"),
              ) {
                Icon(
                  imageVector = Icons.Rounded.RemoveModerator,
                  contentDescription = null,
                  modifier = Modifier.size(18.dp),
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(stringResource(R.string.btn_disable_admin))
              }
            }
          }
        }
      }
    }
  }
}

@Composable
private fun GuideStepCard(
  stepNumber: String,
  icon: ImageVector,
  title: String,
  pathText: String,
  description: String,
  primaryActionLabel: String,
  onPrimaryAction: () -> Unit,
  primaryTag: String,
  badgeText: String? = null,
  isDone: Boolean = false,
  secondaryActionLabel: String? = null,
  onSecondaryAction: (() -> Unit)? = null,
  secondaryTag: String? = null,
) {
  Surface(
    shape = MaterialTheme.shapes.large,
    color = MaterialTheme.colorScheme.surfaceContainer,
    border =
      BorderStroke(
        1.dp,
        if (isDone) {
          MaterialTheme.colorScheme.tertiary.copy(alpha = 0.45f)
        } else {
          MaterialTheme.colorScheme.outlineVariant
        },
      ),
    modifier = Modifier.fillMaxWidth(),
  ) {
    Column(
      modifier = Modifier.padding(18.dp),
      verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Text(
          text = stepNumber,
          style = MaterialTheme.typography.labelSmall,
          color = MaterialTheme.colorScheme.primary,
          fontWeight = FontWeight.Bold,
        )
        if (badgeText != null) {
          Surface(
            shape = RoundedCornerShape(999.dp),
            color =
              if (isDone) {
                MaterialTheme.colorScheme.tertiaryContainer
              } else {
                MaterialTheme.colorScheme.secondaryContainer
              },
          ) {
            Text(
              text = badgeText,
              style = MaterialTheme.typography.labelSmall,
              color =
                if (isDone) {
                  MaterialTheme.colorScheme.onTertiaryContainer
                } else {
                  MaterialTheme.colorScheme.onSecondaryContainer
                },
              modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
            )
          }
        }
      }

      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        Surface(
          shape = RoundedCornerShape(12.dp),
          color = MaterialTheme.colorScheme.primaryContainer,
          modifier = Modifier.size(36.dp),
        ) {
          Box(contentAlignment = Alignment.Center) {
            Icon(
              imageVector = icon,
              contentDescription = null,
              tint = MaterialTheme.colorScheme.primary,
              modifier = Modifier.size(20.dp),
            )
          }
        }
        Column {
          Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurface,
          )
          Text(
            text = pathText,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.secondary,
          )
        }
      }

      Text(
        text = description,
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )

      Spacer(modifier = Modifier.height(2.dp))

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        Button(
          onClick = onPrimaryAction,
          modifier = Modifier.weight(1f).heightIn(min = 48.dp).testTag(primaryTag),
        ) {
          Text(text = primaryActionLabel, style = MaterialTheme.typography.labelLarge)
        }

        if (secondaryActionLabel != null && onSecondaryAction != null && secondaryTag != null) {
          OutlinedButton(
            onClick = onSecondaryAction,
            modifier = Modifier.heightIn(min = 48.dp).testTag(secondaryTag),
          ) {
            Icon(
              imageVector = Icons.Rounded.OpenInNew,
              contentDescription = null,
              modifier = Modifier.size(16.dp),
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(text = secondaryActionLabel, style = MaterialTheme.typography.labelLarge)
          }
        }
      }
    }
  }
}

@Composable
private fun PermissionStatusRow(label: String, granted: Boolean) {
  Row(
    modifier = Modifier.fillMaxWidth(),
    horizontalArrangement = Arrangement.SpaceBetween,
    verticalAlignment = Alignment.CenterVertically,
  ) {
    Text(
      text = label,
      style = MaterialTheme.typography.bodyMedium,
      color = MaterialTheme.colorScheme.onSurface,
      modifier = Modifier.weight(1f).padding(end = 8.dp),
    )
    Row(
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(4.dp),
    ) {
      Icon(
        imageVector =
          if (granted) Icons.Rounded.CheckCircle else Icons.Rounded.RadioButtonUnchecked,
        contentDescription = null,
        tint =
          if (granted) {
            MaterialTheme.colorScheme.tertiary
          } else {
            MaterialTheme.colorScheme.onSurfaceVariant
          },
        modifier = Modifier.size(16.dp),
      )
      Text(
        text = if (granted) "Active" else "Not set",
        style = MaterialTheme.typography.labelSmall,
        color =
          if (granted) {
            MaterialTheme.colorScheme.tertiary
          } else {
            MaterialTheme.colorScheme.onSurfaceVariant
          },
      )
    }
  }
}
