package com.example

import android.Manifest
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.data.local.DeviceRevokedException
import com.example.data.telephony.DeviceTelemetryHelper
import com.example.service.RelayForegroundService
import com.example.ui.AdminDevicesViewModel
import com.example.ui.RelayViewModel
import com.example.ui.components.DragonTextureBackground
import com.example.ui.screens.AdminLoginDialog
import com.example.ui.screens.AdminPanelScreen
import com.example.ui.screens.DragonRulesSheet
import com.example.ui.screens.DragonSimSheet
import com.example.ui.screens.LogsScreen
import com.example.ui.screens.RelayDashboardScreen
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.LacquerElevated
import com.example.ui.theme.MoltenGold
import com.example.ui.theme.SilverWhite
import com.example.ui.theme.SmsRelayTheme
import kotlinx.coroutines.launch

private enum class AppDestination { HOME, INBOX, ADMIN }

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            SmsRelayTheme {
                DragonPayAppRoot()
            }
        }
    }
}

@Composable
fun DragonPayAppRoot(
    viewModel: RelayViewModel = viewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    var destination by remember { mutableStateOf(AppDestination.HOME) }
    var isAdminVerified by remember { mutableStateOf(false) }
    var showAdminLoginDialog by remember { mutableStateOf(false) }
    var showSimSheet by remember { mutableStateOf(false) }
    var showRulesSheet by remember { mutableStateOf(false) }

    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val context = LocalContext.current

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions(),
    ) {
        viewModel.refreshPermissionsAndSims()
    }

    val requestAllPermissions: () -> Unit = {
        val perms = buildList {
            add(Manifest.permission.RECEIVE_SMS)
            add(Manifest.permission.READ_SMS)
            add(Manifest.permission.READ_PHONE_STATE)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                add(Manifest.permission.READ_PHONE_NUMBERS)
            }
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                add(Manifest.permission.POST_NOTIFICATIONS)
            }
        }.toTypedArray()
        permissionLauncher.launch(perms)
    }

    LaunchedEffect(
        uiState.config.isRelayActive,
        uiState.config.fullSimNumber,
        uiState.config.simLabel,
        uiState.config.isDeviceRevoked,
    ) {
        if (uiState.config.isRelayActive && !uiState.config.isDeviceRevoked) {
            RelayForegroundService.start(context)
        } else if (uiState.config.isDeviceRevoked) {
            RelayForegroundService.stop(context)
        }
        if (!uiState.config.isDeviceRevoked) {
            val app = context.applicationContext as SmsRelayApplication
            val result = app.deviceRegistryRepository.upsertDeviceHeartbeat(
                deviceId = app.currentDeviceId,
                deviceName = DeviceTelemetryHelper.resolveDeviceName(),
                simNumber = uiState.config.fullSimNumber,
                simLabel = uiState.config.simLabel,
                relayState = if (uiState.config.isRelayActive) "ACTIVE" else "STANDBY",
                onlineStatus = "ONLINE",
                forwardedCount = uiState.totalForwardedCount.toLong(),
                networkType = DeviceTelemetryHelper.readNetworkType(app),
                batteryLevel = DeviceTelemetryHelper.readBatteryPercent(app),
            )
            if (result.exceptionOrNull() is DeviceRevokedException) {
                app.preferencesRepository.updateConfig {
                    it.copy(isRelayActive = false, activatedAtMillis = 0L, isDeviceRevoked = true)
                }
            }
        }
    }

    LaunchedEffect(uiState.feedback) {
        val feedback = uiState.feedback ?: return@LaunchedEffect
        snackbarHostState.showSnackbar(feedback.message)
        viewModel.dismissFeedback()
    }

    val openAdminEntry = {
        if (isAdminVerified) {
            destination = AppDestination.ADMIN
        } else {
            showAdminLoginDialog = true
        }
    }

    if (showSimSheet) {
        DragonSimSheet(
            uiState = uiState,
            viewModel = viewModel,
            onDismiss = { showSimSheet = false },
        )
    }

    if (showRulesSheet) {
        DragonRulesSheet(
            uiState = uiState,
            viewModel = viewModel,
            isAdminUnlocked = isAdminVerified,
            onOpenAdminLogin = openAdminEntry,
            onDismiss = { showRulesSheet = false },
        )
    }

    if (showAdminLoginDialog) {
        AdminLoginDialog(
            localAdminRecord = uiState.adminCredentials,
            onSaveInitialCredentials = viewModel::saveInitialAdminCredentials,
            onAdminSuccess = {
                showAdminLoginDialog = false
                isAdminVerified = true
                destination = AppDestination.ADMIN
            },
            onDismiss = { showAdminLoginDialog = false },
        )
    }

    BackHandler(enabled = destination != AppDestination.HOME) {
        destination = AppDestination.HOME
    }

    DragonTextureBackground {
        Scaffold(
            modifier = Modifier.fillMaxSize(),
            containerColor = Color.Transparent,
            snackbarHost = {
                SnackbarHost(
                    hostState = snackbarHostState,
                    modifier = Modifier.navigationBarsPadding(),
                ) { data ->
                    Snackbar(
                        snackbarData = data,
                        containerColor = LacquerElevated,
                        contentColor = SilverWhite,
                        actionColor = MoltenGold,
                        shape = RoundedCornerShape(16.dp),
                    )
                }
            },
        ) { _ ->
            AnimatedContent(
                targetState = destination,
                transitionSpec = {
                    val forward = targetState.ordinal >= initialState.ordinal
                    (fadeIn(tween(240)) + slideInHorizontally { if (forward) it / 6 else -it / 6 }) togetherWith
                        (fadeOut(tween(180)) + slideOutHorizontally { if (forward) -it / 6 else it / 6 })
                },
                label = "dragon_root_dest",
            ) { current ->
                when (current) {
                    AppDestination.HOME -> RelayDashboardScreen(
                        uiState = uiState,
                        viewModel = viewModel,
                        isAdminUnlocked = isAdminVerified,
                        onRequestPermissions = requestAllPermissions,
                        onOpenSimSheet = { showSimSheet = true },
                        onOpenRulesSheet = { showRulesSheet = true },
                        onOpenFullInbox = { destination = AppDestination.INBOX },
                        onOpenAdminLogin = openAdminEntry,
                        onOtpCopied = { otp ->
                            scope.launch { snackbarHostState.showSnackbar("Copied OTP $otp") }
                        },
                    )

                    AppDestination.INBOX -> Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .statusBarsPadding()
                            .navigationBarsPadding(),
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 8.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            IconButton(
                                onClick = { destination = AppDestination.HOME },
                                modifier = Modifier.testTag("inbox_back_button"),
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                    contentDescription = "Back to Home",
                                    tint = MoltenGold,
                                )
                            }
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "Back to Dragon Pay",
                                style = MaterialTheme.typography.titleMedium,
                                color = ChampagneGold,
                            )
                        }
                        Box(modifier = Modifier.weight(1f)) {
                            LogsScreen(
                                uiState = uiState,
                                viewModel = viewModel,
                                onOtpCopied = { otp ->
                                    scope.launch { snackbarHostState.showSnackbar("Copied OTP $otp") }
                                },
                            )
                        }
                    }

                    AppDestination.ADMIN -> if (isAdminVerified) {
                        val adminViewModel: AdminDevicesViewModel = viewModel(
                            factory = viewModelFactory {
                                initializer {
                                    val app = checkNotNull(this[APPLICATION_KEY]) as SmsRelayApplication
                                    AdminDevicesViewModel(
                                        deviceRegistry = app.deviceRegistryRepository,
                                        preferencesRepository = app.preferencesRepository,
                                        messageRepository = app.messageRepository,
                                        currentDeviceId = app.currentDeviceId,
                                        deviceNameProvider = { DeviceTelemetryHelper.resolveDeviceName() },
                                        batteryProvider = { DeviceTelemetryHelper.readBatteryPercent(app) },
                                        networkProvider = { DeviceTelemetryHelper.readNetworkType(app) },
                                    )
                                }
                            },
                        )

                        AdminPanelScreen(
                            adminViewModel = adminViewModel,
                            onBackToRules = { destination = AppDestination.HOME },
                            onLockAdminSession = {
                                destination = AppDestination.HOME
                                isAdminVerified = false
                            },
                            onShowMessage = { msg ->
                                scope.launch { snackbarHostState.showSnackbar(msg) }
                            },
                            modifier = Modifier
                                .fillMaxSize()
                                .statusBarsPadding()
                                .navigationBarsPadding(),
                        )
                    }
                }
            }
        }
    }
}
