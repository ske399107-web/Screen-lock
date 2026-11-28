package com.example.system

import android.app.admin.DevicePolicyManager
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.media.AudioAttributes
import android.media.AudioFocusRequest
import android.media.AudioManager
import android.os.Build
import com.example.data.SleepPreferencesRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class SleepTimerReceiver : BroadcastReceiver() {

  override fun onReceive(context: Context, intent: Intent) {
    if (intent.action != ACTION_EXECUTE_SLEEP_LOCK) return

    val pauseMedia = intent.getBooleanExtra(EXTRA_PAUSE_MEDIA, true)
    val pendingResult = goAsync()

    CoroutineScope(Dispatchers.IO).launch {
      try {
        if (pauseMedia) {
          pauseActiveMediaPlayback(context.applicationContext)
        }

        val dpm = context.getSystemService(Context.DEVICE_POLICY_SERVICE) as? DevicePolicyManager
        val adminComponent = SleepDeviceAdminReceiver.getComponentName(context)
        if (dpm != null && dpm.isAdminActive(adminComponent)) {
          dpm.lockNow()
        }

        val repo = SleepPreferencesRepository(context.applicationContext)
        repo.clearArmedTimer(triggeredAtMillis = System.currentTimeMillis())
      } finally {
        pendingResult.finish()
      }
    }
  }

  private fun pauseActiveMediaPlayback(context: Context) {
    val audioManager = context.getSystemService(Context.AUDIO_SERVICE) as? AudioManager ?: return
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
      val attributes =
        AudioAttributes.Builder()
          .setUsage(AudioAttributes.USAGE_MEDIA)
          .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
          .build()
      val focusRequest =
        AudioFocusRequest.Builder(AudioManager.AUDIOFOCUS_GAIN)
          .setAudioAttributes(attributes)
          .setAcceptsDelayedFocusGain(false)
          .setOnAudioFocusChangeListener {}
          .build()
      audioManager.requestAudioFocus(focusRequest)
      audioManager.abandonAudioFocusRequest(focusRequest)
    } else {
      @Suppress("DEPRECATION")
      audioManager.requestAudioFocus(
        null,
        AudioManager.STREAM_MUSIC,
        AudioManager.AUDIOFOCUS_GAIN,
      )
      @Suppress("DEPRECATION")
      audioManager.abandonAudioFocus(null)
    }
  }

  companion object {
    const val ACTION_EXECUTE_SLEEP_LOCK = "com.example.action.EXECUTE_SLEEP_LOCK"
    const val EXTRA_PAUSE_MEDIA = "extra_pause_media"
  }
}
