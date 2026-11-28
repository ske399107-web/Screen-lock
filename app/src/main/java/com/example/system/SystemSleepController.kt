package com.example.system

import android.app.AlarmManager
import android.app.PendingIntent
import android.app.admin.DevicePolicyManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.provider.Settings
import com.example.R

class SystemSleepController(private val context: Context) {

  private val appContext = context.applicationContext
  private val alarmManager = appContext.getSystemService(Context.ALARM_SERVICE) as AlarmManager
  private val devicePolicyManager =
    appContext.getSystemService(Context.DEVICE_POLICY_SERVICE) as DevicePolicyManager

  fun canWriteSystemSettings(): Boolean = Settings.System.canWrite(appContext)

  fun getScreenTimeoutMillis(): Long {
    return try {
      Settings.System.getLong(
        appContext.contentResolver,
        Settings.System.SCREEN_OFF_TIMEOUT,
        60_000L,
      )
    } catch (_: SecurityException) {
      60_000L
    }
  }

  fun setScreenTimeoutMillis(timeoutMillis: Long): Boolean {
    if (!canWriteSystemSettings()) return false
    return try {
      Settings.System.putInt(
        appContext.contentResolver,
        Settings.System.SCREEN_OFF_TIMEOUT,
        timeoutMillis.toInt(),
      )
    } catch (_: SecurityException) {
      false
    }
  }

  fun isDeviceAdminActive(): Boolean {
    return devicePolicyManager.isAdminActive(SleepDeviceAdminReceiver.getComponentName(appContext))
  }

  fun disableDeviceAdmin(): Boolean {
    return if (isDeviceAdminActive()) {
      devicePolicyManager.removeActiveAdmin(SleepDeviceAdminReceiver.getComponentName(appContext))
      true
    } else {
      false
    }
  }

  fun lockScreenNow(): Boolean {
    return if (isDeviceAdminActive()) {
      devicePolicyManager.lockNow()
      true
    } else {
      false
    }
  }

  fun canScheduleExactAlarms(): Boolean {
    return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
      alarmManager.canScheduleExactAlarms()
    } else {
      true
    }
  }

  fun scheduleBedtimeLock(triggerAtMillis: Long, pauseMedia: Boolean) {
    cancelBedtimeLock()
    val pendingIntent = buildSleepTimerPendingIntent(pauseMedia)
    if (canScheduleExactAlarms()) {
      alarmManager.setExactAndAllowWhileIdle(
        AlarmManager.RTC_WAKEUP,
        triggerAtMillis,
        pendingIntent,
      )
    } else {
      alarmManager.setAndAllowWhileIdle(
        AlarmManager.RTC_WAKEUP,
        triggerAtMillis,
        pendingIntent,
      )
    }
  }

  fun cancelBedtimeLock() {
    val intent =
      Intent(appContext, SleepTimerReceiver::class.java).apply {
        action = SleepTimerReceiver.ACTION_EXECUTE_SLEEP_LOCK
      }
    val pendingIntent =
      PendingIntent.getBroadcast(
        appContext,
        SLEEP_ALARM_REQUEST_CODE,
        intent,
        PendingIntent.FLAG_NO_CREATE or PendingIntent.FLAG_IMMUTABLE,
      )
    if (pendingIntent != null) {
      alarmManager.cancel(pendingIntent)
      pendingIntent.cancel()
    }
  }

  private fun buildSleepTimerPendingIntent(pauseMedia: Boolean): PendingIntent {
    val intent =
      Intent(appContext, SleepTimerReceiver::class.java).apply {
        action = SleepTimerReceiver.ACTION_EXECUTE_SLEEP_LOCK
        putExtra(SleepTimerReceiver.EXTRA_PAUSE_MEDIA, pauseMedia)
      }
    return PendingIntent.getBroadcast(
      appContext,
      SLEEP_ALARM_REQUEST_CODE,
      intent,
      PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
    )
  }

  fun createWriteSettingsIntent(): Intent {
    return Intent(Settings.ACTION_MANAGE_WRITE_SETTINGS).apply {
      data = Uri.parse("package:${appContext.packageName}")
    }
  }

  fun createDeviceAdminIntent(): Intent {
    return Intent(DevicePolicyManager.ACTION_ADD_DEVICE_ADMIN).apply {
      putExtra(
        DevicePolicyManager.EXTRA_DEVICE_ADMIN,
        SleepDeviceAdminReceiver.getComponentName(appContext),
      )
      putExtra(
        DevicePolicyManager.EXTRA_ADD_EXPLANATION,
        appContext.getString(R.string.device_admin_explanation),
      )
    }
  }

  fun createExactAlarmIntent(): Intent? {
    return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
      Intent(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM).apply {
        data = Uri.parse("package:${appContext.packageName}")
      }
    } else {
      null
    }
  }

  fun createDisplaySettingsIntent(): Intent = Intent(Settings.ACTION_DISPLAY_SETTINGS)

  fun createSecuritySettingsIntent(): Intent = Intent(Settings.ACTION_SECURITY_SETTINGS)

  fun createSoundOrDndSettingsIntent(): Intent = Intent(Settings.ACTION_SOUND_SETTINGS)

  fun createFallbackSettingsIntent(): Intent = Intent(Settings.ACTION_SETTINGS)

  companion object {
    private const val SLEEP_ALARM_REQUEST_CODE = 4201
  }
}
