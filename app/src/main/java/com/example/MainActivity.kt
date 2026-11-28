package com.example

import android.content.ActivityNotFoundException
import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Bedtime
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material.icons.rounded.Bedtime
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.repeatOnLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.SleepPreferencesRepository
import com.example.system.SystemSleepController
import com.example.ui.SleepGuardUiState
import com.example.ui.SleepGuardViewModel
import com.example.ui.SleepTab
import com.example.ui.screens.SleepGuardScreen
import com.example.ui.screens.SystemGuideScreen
import com.example.ui.theme.SleepLockTheme
import kotlinx.coroutines.delay

class MainActivity : ComponentActivity() {
  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    enableEdgeToEdge()
    val repository = SleepPreferencesRepository(applicationContext)
    val controller = SystemSleepController(applicationContext)
    val factory = SleepGuardViewModel.Factory(repository, controller)

    setContent {
      SleepLockTheme(darkTheme = true) {
        val viewModel: SleepGuardViewModel = viewModel(factory = factory)
        SleepLockApp(viewModel = viewModel, controller = controller)
      }
    }
  }
}

@Composable
fun SleepLockApp(
  viewModel: SleepGuardViewModel,
  controller: SystemSleepController,
) {
  val uiState by viewModel.uiState.collectAsStateWithLifecycle()
  val context = LocalContext.current
  val lifecycleOwner = LocalLifecycleOwner.current
  val snackbarHostState = remember { SnackbarHostState() }

  val settingsLauncher =
    rememberLauncherForActivityResult(
      contract = ActivityResultContracts.StartActivityForResult()
    ) {
      viewModel.refreshSystemStatus()
    }

  fun launchIntentSafely(intent: Intent) {
    try {
      settingsLauncher.launch(intent)
    } catch (_: ActivityNotFoundException) {
      try {
        context.startActivity(controller.createFallbackSettingsIntent())
      } catch (_: ActivityNotFoundException) {
        // Ignore if settings cannot be opened in constrained test environment
      }
    }
  }

  // Refresh OS settings status every time user returns to the app
  DisposableEffect(lifecycleOwner) {
    val observer = LifecycleEventObserver { _, event ->
      if (event == Lifecycle.Event.ON_RESUME) {
        viewModel.refreshSystemStatus()
        viewModel.refreshRemainingCountdown()
      }
    }
    lifecycleOwner.lifecycle.addObserver(observer)
    onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
  }

  // Tick countdown UI only while app is STARTED and timer is armed (0% background CPU)
  LaunchedEffect(uiState.isTimerArmed, lifecycleOwner) {
    if (uiState.isTimerArmed) {
      lifecycleOwner.lifecycle.repeatOnLifecycle(Lifecycle.State.STARTED) {
        while (true) {
          viewModel.refreshRemainingCountdown()
          delay(500L)
        }
      }
    }
  }

  // Show status snackbars
  LaunchedEffect(uiState.statusMessage) {
    val message = uiState.statusMessage ?: return@LaunchedEffect
    snackbarHostState.showSnackbar(message)
    viewModel.clearStatusMessage()
  }

  // Back button from System Guide returns to Sleep Guard
  BackHandler(enabled = uiState.selectedTab != SleepTab.SLEEP_GUARD) {
    viewModel.selectTab(SleepTab.SLEEP_GUARD)
  }

  BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
    val useNavigationRail = maxWidth >= 600.dp

    Scaffold(
      modifier = Modifier.fillMaxSize(),
      containerColor = MaterialTheme.colorScheme.background,
      contentWindowInsets = WindowInsets.safeDrawing,
      snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
      bottomBar = {
        if (!useNavigationRail) {
          SleepBottomNavigationBar(
            selectedTab = uiState.selectedTab,
            onSelectTab = viewModel::selectTab,
          )
        }
      },
    ) { innerPadding ->
      Row(modifier = Modifier.fillMaxSize().padding(innerPadding)) {
        if (useNavigationRail) {
          SleepNavigationRail(
            selectedTab = uiState.selectedTab,
            onSelectTab = viewModel::selectTab,
          )
        }

        Box(modifier = Modifier.weight(1f).fillMaxHeight()) {
          SleepScreenContent(
            uiState = uiState,
            viewModel = viewModel,
            controller = controller,
            onLaunchIntent = ::launchIntentSafely,
          )
        }
      }
    }
  }
}

@Composable
private fun SleepScreenContent(
  uiState: SleepGuardUiState,
  viewModel: SleepGuardViewModel,
  controller: SystemSleepController,
  onLaunchIntent: (Intent) -> Unit,
) {
  when (uiState.selectedTab) {
    SleepTab.SLEEP_GUARD -> {
      SleepGuardScreen(
        uiState = uiState,
        onSelectTimeout = viewModel::applyScreenTimeout,
        onGrantWriteSettings = { onLaunchIntent(controller.createWriteSettingsIntent()) },
        onSelectBedtimeMinutes = viewModel::selectBedtimeMinutes,
        onTogglePauseMedia = viewModel::togglePauseMediaOnLock,
        onArmBedtimeLock = viewModel::armBedtimeLock,
        onCancelBedtimeLock = viewModel::cancelBedtimeLock,
        onRequestDeviceAdmin = { onLaunchIntent(controller.createDeviceAdminIntent()) },
        onRequestExactAlarm = {
          controller.createExactAlarmIntent()?.let(onLaunchIntent)
        },
        onTestLockNow = viewModel::testLockNow,
      )
    }
    SleepTab.SYSTEM_GUIDE -> {
      SystemGuideScreen(
        uiState = uiState,
        onApply15MinTimeout = { viewModel.applyScreenTimeout(900_000L) },
        onGrantWriteSettings = { onLaunchIntent(controller.createWriteSettingsIntent()) },
        onOpenDisplaySettings = { onLaunchIntent(controller.createDisplaySettingsIntent()) },
        onOpenSecuritySettings = { onLaunchIntent(controller.createSecuritySettingsIntent()) },
        onOpenSleepGuardTab = { viewModel.selectTab(SleepTab.SLEEP_GUARD) },
        onDisableDeviceAdmin = viewModel::disableDeviceAdmin,
      )
    }
  }
}

@Composable
private fun SleepBottomNavigationBar(
  selectedTab: SleepTab,
  onSelectTab: (SleepTab) -> Unit,
) {
  NavigationBar(
    containerColor = MaterialTheme.colorScheme.surface,
    tonalElevation = 2.dp,
  ) {
    NavigationBarItem(
      selected = selectedTab == SleepTab.SLEEP_GUARD,
      onClick = { onSelectTab(SleepTab.SLEEP_GUARD) },
      icon = {
        Icon(
          imageVector =
            if (selectedTab == SleepTab.SLEEP_GUARD) {
              Icons.Rounded.Bedtime
            } else {
              Icons.Outlined.Bedtime
            },
          contentDescription = stringResource(R.string.nav_sleep_guard),
        )
      },
      label = { Text(stringResource(R.string.nav_sleep_guard)) },
      modifier = Modifier.testTag("tab_sleep_guard"),
    )
    NavigationBarItem(
      selected = selectedTab == SleepTab.SYSTEM_GUIDE,
      onClick = { onSelectTab(SleepTab.SYSTEM_GUIDE) },
      icon = {
        Icon(
          imageVector =
            if (selectedTab == SleepTab.SYSTEM_GUIDE) {
              Icons.Rounded.Tune
            } else {
              Icons.Outlined.Tune
            },
          contentDescription = stringResource(R.string.nav_phone_settings),
        )
      },
      label = { Text(stringResource(R.string.nav_phone_settings)) },
      modifier = Modifier.testTag("tab_phone_settings"),
    )
  }
}

@Composable
private fun SleepNavigationRail(
  selectedTab: SleepTab,
  onSelectTab: (SleepTab) -> Unit,
) {
  NavigationRail(containerColor = MaterialTheme.colorScheme.surface) {
    NavigationRailItem(
      selected = selectedTab == SleepTab.SLEEP_GUARD,
      onClick = { onSelectTab(SleepTab.SLEEP_GUARD) },
      icon = {
        Icon(
          imageVector =
            if (selectedTab == SleepTab.SLEEP_GUARD) {
              Icons.Rounded.Bedtime
            } else {
              Icons.Outlined.Bedtime
            },
          contentDescription = stringResource(R.string.nav_sleep_guard),
        )
      },
      label = { Text(stringResource(R.string.nav_sleep_guard)) },
      modifier = Modifier.testTag("rail_sleep_guard"),
    )
    NavigationRailItem(
      selected = selectedTab == SleepTab.SYSTEM_GUIDE,
      onClick = { onSelectTab(SleepTab.SYSTEM_GUIDE) },
      icon = {
        Icon(
          imageVector =
            if (selectedTab == SleepTab.SYSTEM_GUIDE) {
              Icons.Rounded.Tune
            } else {
              Icons.Outlined.Tune
            },
          contentDescription = stringResource(R.string.nav_phone_settings),
        )
      },
      label = { Text(stringResource(R.string.nav_phone_settings)) },
      modifier = Modifier.testTag("rail_phone_settings"),
    )
  }
}
