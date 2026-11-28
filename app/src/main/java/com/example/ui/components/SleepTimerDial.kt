package com.example.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Bedtime
import androidx.compose.material.icons.rounded.LockClock
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.ui.formatCountdownClock
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun SleepTimerDial(
  isArmed: Boolean,
  progress: Float,
  remainingMillis: Long,
  selectedMinutes: Int,
  modifier: Modifier = Modifier,
) {
  val animatedProgress by
    animateFloatAsState(
      targetValue = if (isArmed) progress else 1f,
      animationSpec = spring(stiffness = 220f),
      label = "dial_progress",
    )

  val trackColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.35f)
  val activeStartColor = MaterialTheme.colorScheme.primary
  val activeEndColor = MaterialTheme.colorScheme.secondary
  val idleGlowColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.14f)
  val armedGlowColor = MaterialTheme.colorScheme.secondary.copy(alpha = 0.18f)
  val tickColor = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.35f)

  Box(modifier = modifier.size(210.dp), contentAlignment = Alignment.Center) {
    Canvas(modifier = Modifier.fillMaxSize()) {
      val center = Offset(size.width / 2f, size.height / 2f)
      val minDim = minOf(size.width, size.height)
      val strokeWidth = minDim * 0.068f
      val inset = strokeWidth * 1.4f
      val arcSize = Size(minDim - inset * 2f, minDim - inset * 2f)
      val topLeft = Offset((size.width - arcSize.width) / 2f, (size.height - arcSize.height) / 2f)

      // Atmospheric radial glow inside the dial
      drawCircle(
        brush =
          Brush.radialGradient(
            colors =
              listOf(
                if (isArmed) armedGlowColor else idleGlowColor,
                activeStartColor.copy(alpha = 0f),
              ),
            center = center,
            radius = minDim * 0.48f,
          ),
        radius = minDim * 0.48f,
        center = center,
      )

      // Subtle clock tick marks around perimeter
      val tickOuter = minDim * 0.48f
      val tickInner = tickOuter - strokeWidth * 0.45f
      for (i in 0 until 24) {
        val angleRad = (i * 15.0 - 90.0) * (PI / 180.0)
        val start =
          Offset(
            x = center.x + (tickInner * cos(angleRad)).toFloat(),
            y = center.y + (tickInner * sin(angleRad)).toFloat(),
          )
        val end =
          Offset(
            x = center.x + (tickOuter * cos(angleRad)).toFloat(),
            y = center.y + (tickOuter * sin(angleRad)).toFloat(),
          )
        drawLine(
          color = tickColor,
          start = start,
          end = end,
          strokeWidth = if (i % 6 == 0) 3.2f else 1.6f,
          cap = StrokeCap.Round,
        )
      }

      // Base ring track
      drawArc(
        color = trackColor,
        startAngle = -90f,
        sweepAngle = 360f,
        useCenter = false,
        topLeft = topLeft,
        size = arcSize,
        style = Stroke(width = strokeWidth, cap = StrokeCap.Round),
      )

      // Active countdown or ready arc
      val sweep =
        if (isArmed) {
          360f * animatedProgress
        } else {
          360f * (selectedMinutes.coerceIn(1, 60) / 60f)
        }
      drawArc(
        brush =
          Brush.sweepGradient(
            colors =
              if (isArmed) {
                listOf(activeEndColor, activeStartColor, activeEndColor)
              } else {
                listOf(
                  activeStartColor.copy(alpha = 0.85f),
                  activeStartColor.copy(alpha = 0.35f),
                  activeStartColor.copy(alpha = 0.85f),
                )
              },
            center = center,
          ),
        startAngle = -90f,
        sweepAngle = sweep.coerceAtLeast(10f),
        useCenter = false,
        topLeft = topLeft,
        size = arcSize,
        style = Stroke(width = strokeWidth, cap = StrokeCap.Round),
      )
    }

    Column(
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.Center,
    ) {
      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp),
      ) {
        Icon(
          imageVector = if (isArmed) Icons.Rounded.LockClock else Icons.Rounded.Bedtime,
          contentDescription = null,
          tint =
            if (isArmed) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.primary,
          modifier = Modifier.size(18.dp),
        )
        Text(
          text = if (isArmed) "LOCKING IN" else "READY",
          style = MaterialTheme.typography.labelSmall,
          color =
            if (isArmed) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.primary,
          fontWeight = FontWeight.Bold,
        )
      }
      Spacer(modifier = Modifier.height(4.dp))
      Text(
        text =
          if (isArmed) {
            formatCountdownClock(remainingMillis)
          } else {
            String.format("%02d:00", selectedMinutes)
          },
        style = MaterialTheme.typography.displayLarge,
        color = MaterialTheme.colorScheme.onSurface,
      )
      Text(
        text = if (isArmed) "AlarmManager wake-up" else "$selectedMinutes min timer",
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )
    }
  }
}
