package com.example.ui.screens

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.BatteryStd
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Devices
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.SimCard
import androidx.compose.material.icons.filled.Wifi
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.local.ConnectedDeviceEntity
import com.example.domain.ElapsedTimeFormatter
import com.example.ui.AdminDevicesViewModel
import com.example.ui.DeviceFilter
import com.example.ui.UiState
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.unit.sp
import com.example.ui.components.DragonLacquerCard
import com.example.ui.components.relayTextFieldColors
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.AshRose
import com.example.ui.theme.BrightVermilion
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.CrimsonBorder
import com.example.ui.theme.DeepRuby
import com.example.ui.theme.EmberBlack
import com.example.ui.theme.GoldBorder
import com.example.ui.theme.JadeActive
import com.example.ui.theme.LacquerElevated
import com.example.ui.theme.MoltenGold
import com.example.ui.theme.SilverWhite
import com.example.ui.theme.WarmMist
import kotlinx.coroutines.delay

@Composable
fun AdminPanelScreen(
    adminViewModel: AdminDevicesViewModel,
    onBackToRules: () -> Unit,
    onLockAdminSession: () -> Unit,
    onShowMessage: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val devicesState by adminViewModel.devicesState.collectAsStateWithLifecycle()
    val selectedFilter by adminViewModel.selectedFilter.collectAsStateWithLifecycle()
    val searchQuery by adminViewModel.searchQuery.collectAsStateWithLifecycle()
    val isSyncing by adminViewModel.isSyncing.collectAsStateWithLifecycle()
    val actionMessage by adminViewModel.actionMessage.collectAsStateWithLifecycle()

    var nowMillis by remember { mutableLongStateOf(System.currentTimeMillis()) }
    var devicePendingRemoval by remember { mutableStateOf<ConnectedDeviceEntity?>(null) }

    LaunchedEffect(Unit) {
        while (true) {
            nowMillis = System.currentTimeMillis()
            delay(10_000L)
        }
    }

    LaunchedEffect(actionMessage) {
        val msg = actionMessage ?: return@LaunchedEffect
        onShowMessage(msg)
        adminViewModel.clearActionMessage()
    }

    if (devicePendingRemoval != null) {
        val target = devicePendingRemoval!!
        AlertDialog(
            onDismissRequest = { devicePendingRemoval = null },
            containerColor = LacquerElevated,
            titleContentColor = SilverWhite,
            textContentColor = WarmMist,
            title = { Text("Remove Connected Device?") },
            text = {
                Text(
                    "Removing ${target.deviceName.ifBlank { "this device" }} (${target.simNumber.ifBlank { "No SIM set" }}) removes it and blocks future messages.",
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        adminViewModel.removeDevice(target)
                        devicePendingRemoval = null
                    },
                    colors = ButtonDefaults.textButtonColors(contentColor = BrightVermilion),
                    modifier = Modifier.testTag("confirm_remove_device_button"),
                ) {
                    Text("Remove & Block")
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { devicePendingRemoval = null },
                    colors = ButtonDefaults.textButtonColors(contentColor = WarmMist),
                ) {
                    Text("Cancel")
                }
            },
        )
    }

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter,
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 680.dp)
                .fillMaxSize()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.weight(1f),
                ) {
                    Surface(
                        shape = CircleShape,
                        color = LacquerElevated,
                        border = BorderStroke(1.dp, GoldBorder),
                    ) {
                        IconButton(
                            onClick = onBackToRules,
                            modifier = Modifier.testTag("admin_back_button"),
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = "Back to Dragon Pay",
                                tint = MoltenGold,
                            )
                        }
                    }
                    Column {
                        Text(
                            text = "ADMIN VAULT",
                            style = MaterialTheme.typography.headlineMedium,
                            color = ChampagneGold,
                        )
                        Text(
                            text = "Registered devices & live status",
                            style = MaterialTheme.typography.bodyMedium,
                            color = WarmMist,
                        )
                    }
                }

                Surface(
                    shape = RoundedCornerShape(50),
                    color = DeepRuby.copy(alpha = 0.72f),
                    border = BorderStroke(1.dp, GoldBorder),
                ) {
                    TextButton(
                        onClick = onLockAdminSession,
                        modifier = Modifier.testTag("lock_admin_button"),
                    ) {
                        Icon(
                            imageVector = Icons.Default.Lock,
                            contentDescription = "Lock Admin Panel",
                            tint = MoltenGold,
                            modifier = Modifier.size(16.dp),
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Lock", color = ChampagneGold)
                    }
                }
            }

            val allDevices = (devicesState as? UiState.Success)?.data.orEmpty()
            val onlineCount = allDevices.count { it.isCurrentlyOnline(nowMillis) }
            val offlineCount = allDevices.size - onlineCount

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Surface(
                    shape = RoundedCornerShape(22.dp),
                    color = Color.Transparent,
                    border = BorderStroke(1.dp, JadeActive.copy(alpha = 0.55f)),
                    modifier = Modifier
                        .weight(1.15f)
                        .height(112.dp),
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.linearGradient(
                                    listOf(
                                        JadeActive.copy(alpha = 0.16f),
                                        LacquerElevated,
                                        EmberBlack,
                                    ),
                                ),
                            )
                            .padding(16.dp),
                        verticalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(8.dp)
                                    .clip(CircleShape)
                                    .background(JadeActive),
                            )
                            Text(
                                text = "ONLINE",
                                style = MaterialTheme.typography.labelSmall,
                                color = JadeActive,
                                fontWeight = FontWeight.Bold,
                            )
                        }
                        Text(
                            text = onlineCount.toString().padStart(2, '0'),
                            fontFamily = JetBrainsMonoFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 36.sp,
                            color = SilverWhite,
                        )
                    }
                }

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    AdminStatRow(
                        label = "Offline",
                        value = offlineCount,
                        accent = if (offlineCount > 0) BrightVermilion else AshRose,
                    )
                    AdminStatRow(
                        label = "Total",
                        value = allDevices.size,
                        accent = ChampagneGold,
                    )
                }
            }

            OutlinedButton(
                onClick = { adminViewModel.sendHeartbeatNow(silent = false) },
                enabled = !isSyncing,
                border = BorderStroke(1.dp, GoldBorder),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("sync_heartbeat_button"),
            ) {
                if (isSyncing) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(16.dp),
                        strokeWidth = 2.dp,
                        color = MoltenGold,
                    )
                } else {
                    Icon(
                        imageVector = Icons.Default.Refresh,
                        contentDescription = null,
                        tint = MoltenGold,
                        modifier = Modifier.size(18.dp),
                    )
                }
                Spacer(modifier = Modifier.width(8.dp))
                Text("Refresh Device Status", color = ChampagneGold)
            }

            OutlinedTextField(
                value = searchQuery,
                onValueChange = adminViewModel::setSearchQuery,
                placeholder = { Text("Search phone number or device name...") },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Default.Search,
                        contentDescription = null,
                        tint = MoltenGold,
                    )
                },
                trailingIcon = {
                    if (searchQuery.isNotEmpty()) {
                        IconButton(
                            onClick = { adminViewModel.setSearchQuery("") },
                            modifier = Modifier.testTag("clear_device_search_button"),
                        ) {
                            Icon(
                                imageVector = Icons.Default.Close,
                                contentDescription = "Clear search",
                                tint = WarmMist,
                            )
                        }
                    }
                },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Text),
                singleLine = true,
                shape = RoundedCornerShape(50),
                colors = relayTextFieldColors(),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("admin_device_search_input"),
            )

            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(DeviceFilter.entries) { filter ->
                    val selected = selectedFilter == filter
                    FilterChip(
                        selected = selected,
                        onClick = { adminViewModel.selectFilter(filter) },
                        label = { Text(filter.label) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = DeepRuby,
                            selectedLabelColor = ChampagneGold,
                            labelColor = WarmMist,
                        ),
                        border = FilterChipDefaults.filterChipBorder(
                            enabled = true,
                            selected = selected,
                            borderColor = CrimsonBorder,
                            selectedBorderColor = MoltenGold,
                        ),
                        modifier = Modifier.testTag("device_filter_${filter.name.lowercase()}"),
                    )
                }
            }

            when (val state = devicesState) {
                UiState.Loading -> {
                    Box(
                        modifier = Modifier.fillMaxWidth().weight(1f),
                        contentAlignment = Alignment.Center,
                    ) {
                        CircularProgressIndicator(color = MoltenGold)
                    }
                }

                is UiState.Error -> {
                    DragonLacquerCard {
                        Text(
                            text = "Unable to load devices",
                            style = MaterialTheme.typography.titleMedium,
                            color = BrightVermilion,
                        )
                        Text(
                            text = state.message,
                            style = MaterialTheme.typography.bodyMedium,
                            color = WarmMist,
                        )
                    }
                }

                is UiState.Success -> {
                    val cleanQuery = searchQuery.trim()
                    val queryDigits = cleanQuery.filter { it.isDigit() }

                    val filtered = state.data.filter { device ->
                        val online = device.isCurrentlyOnline(nowMillis)
                        val matchesStatus = when (selectedFilter) {
                            DeviceFilter.ALL -> true
                            DeviceFilter.ONLINE -> online
                            DeviceFilter.OFFLINE -> !online
                        }
                        val matchesQuery = if (cleanQuery.isEmpty()) {
                            true
                        } else {
                            val simDigits = device.simNumber.filter { it.isDigit() }
                            device.simNumber.contains(cleanQuery, ignoreCase = true) ||
                                (queryDigits.isNotEmpty() && simDigits.contains(queryDigits)) ||
                                device.deviceName.contains(cleanQuery, ignoreCase = true) ||
                                device.simLabel.contains(cleanQuery, ignoreCase = true)
                        }
                        matchesStatus && matchesQuery
                    }

                    if (filtered.isEmpty()) {
                        Box(
                            modifier = Modifier.fillMaxWidth().weight(1f),
                            contentAlignment = Alignment.Center,
                        ) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(10.dp),
                                modifier = Modifier.padding(24.dp),
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Devices,
                                    contentDescription = null,
                                    tint = MoltenGold.copy(alpha = 0.65f),
                                    modifier = Modifier.size(54.dp),
                                )
                                Text(
                                    text = if (cleanQuery.isNotEmpty()) "No Matching Devices" else "No Active Devices",
                                    style = MaterialTheme.typography.titleLarge,
                                    color = SilverWhite,
                                )
                                Text(
                                    text = "Removed devices stay blocked from posting messages.",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = WarmMist,
                                )
                            }
                        }
                    } else {
                        LazyColumn(
                            modifier = Modifier.weight(1f),
                            contentPadding = PaddingValues(bottom = 24.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            items(filtered, key = { it.id }) { device ->
                                DragonDeviceCard(
                                    device = device,
                                    isCurrentDevice = device.id == adminViewModel.currentDeviceId,
                                    isOnline = device.isCurrentlyOnline(nowMillis),
                                    nowMillis = nowMillis,
                                    onRemove = { devicePendingRemoval = device },
                                    modifier = Modifier.animateItem(),
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun DragonDeviceCard(
    device: ConnectedDeviceEntity,
    isCurrentDevice: Boolean,
    isOnline: Boolean,
    nowMillis: Long,
    onRemove: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val statusColor by animateColorAsState(
        targetValue = if (isOnline) JadeActive else BrightVermilion,
        label = "device_status_color",
    )
    val transition = rememberInfiniteTransition(label = "online_dot")
    val pulse by transition.animateFloat(
        initialValue = 0.85f,
        targetValue = 1.3f,
        animationSpec = infiniteRepeatable(tween(900), RepeatMode.Reverse),
        label = "online_pulse",
    )

    val lastSeenText = formatRelativeHeartbeat(device.lastHeartbeatAtMillis, nowMillis)

    DragonLacquerCard(
        modifier = modifier.testTag("device_card_${device.id}"),
        goldTrim = isOnline,
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Text(
                        text = device.deviceName.ifBlank { "Android Device" },
                        style = MaterialTheme.typography.titleMedium,
                        color = SilverWhite,
                    )
                    if (isCurrentDevice) {
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = DeepRuby,
                            border = BorderStroke(1.dp, GoldBorder),
                        ) {
                            Text(
                                text = "This Phone",
                                style = MaterialTheme.typography.labelSmall,
                                color = ChampagneGold,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                            )
                        }
                    }
                }
                Text(
                    text = "Last seen: $lastSeenText",
                    style = MaterialTheme.typography.labelSmall,
                    color = AshRose,
                )
            }

            Surface(
                shape = RoundedCornerShape(50),
                color = statusColor.copy(alpha = 0.14f),
                border = BorderStroke(1.dp, statusColor.copy(alpha = 0.55f)),
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .size(8.dp)
                            .scale(if (isOnline) pulse else 1f)
                            .clip(CircleShape)
                            .background(statusColor),
                    )
                    Text(
                        text = if (isOnline) "ONLINE" else "OFFLINE",
                        style = MaterialTheme.typography.labelSmall,
                        color = statusColor,
                        fontWeight = FontWeight.Bold,
                    )
                }
            }
        }

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Icon(
                imageVector = Icons.Default.SimCard,
                contentDescription = "SIM",
                tint = MoltenGold,
                modifier = Modifier.size(16.dp),
            )
            Text(
                text = buildString {
                    append(device.simNumber.ifBlank { "SIM number not set" })
                    if (device.simLabel.isNotBlank()) append(" · ${device.simLabel}")
                },
                style = MaterialTheme.typography.bodyMedium,
                color = WarmMist,
            )
        }

        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            DeviceTelemetryPill(
                text = if (device.isGatewayActive) "LIVE" else "STANDBY",
                color = if (device.isGatewayActive) JadeActive else MoltenGold,
            )
            DeviceTelemetryPill(
                text = "Sent: ${device.forwardedCount}",
                color = ChampagneGold,
            )
            DeviceTelemetryPill(
                text = "${device.batteryLevel}%",
                color = WarmMist,
                icon = Icons.Default.BatteryStd,
            )
            DeviceTelemetryPill(
                text = device.networkType.ifBlank { "Unknown" },
                color = WarmMist,
                icon = Icons.Default.Wifi,
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.End,
        ) {
            TextButton(
                onClick = onRemove,
                colors = ButtonDefaults.textButtonColors(contentColor = BrightVermilion),
                modifier = Modifier.testTag("remove_device_${device.id}"),
            ) {
                Icon(
                    imageVector = Icons.Default.DeleteOutline,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp),
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text("Remove Device")
            }
        }
    }
}

@Composable
private fun DeviceTelemetryPill(
    text: String,
    color: Color,
    icon: androidx.compose.ui.graphics.vector.ImageVector? = null,
) {
    Surface(
        shape = RoundedCornerShape(50),
        color = EmberBlack.copy(alpha = 0.82f),
        border = BorderStroke(1.dp, CrimsonBorder),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            if (icon != null) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = color,
                    modifier = Modifier.size(13.dp),
                )
            }
            Text(
                text = text,
                style = MaterialTheme.typography.labelSmall,
                color = color,
            )
        }
    }
}

@Composable
private fun AdminStatRow(
    label: String,
    value: Int,
    accent: Color,
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = LacquerElevated.copy(alpha = 0.92f),
        border = BorderStroke(1.dp, accent.copy(alpha = 0.35f)),
        modifier = Modifier
            .fillMaxWidth()
            .height(51.dp),
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 14.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                color = WarmMist,
            )
            Text(
                text = value.toString(),
                fontFamily = JetBrainsMonoFontFamily,
                fontWeight = FontWeight.Bold,
                style = MaterialTheme.typography.titleLarge,
                color = accent,
            )
        }
    }
}

private fun formatRelativeHeartbeat(heartbeatMs: Long, nowMillis: Long): String {
    if (heartbeatMs <= 0L) return "Never"
    val diffSeconds = ((nowMillis - heartbeatMs).coerceAtLeast(0L)) / 1000L
    return when {
        diffSeconds < 15L -> "Just now"
        diffSeconds < 60L -> "${diffSeconds}s ago"
        diffSeconds < 3600L -> "${diffSeconds / 60L}m ago"
        else -> ElapsedTimeFormatter.formatDateTime(heartbeatMs)
    }
}
