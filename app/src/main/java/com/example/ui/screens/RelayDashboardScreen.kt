package com.example.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.MutableTransitionState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.Block
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.FilterAlt
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.SimCard
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.local.ForwardedMessageEntity
import com.example.domain.DeliveryStatus
import com.example.domain.ElapsedTimeFormatter
import com.example.ui.RelayUiState
import com.example.ui.RelayViewModel
import com.example.ui.components.DragonBentoPowerTile
import com.example.ui.components.DragonLacquerCard
import com.example.ui.components.DragonMetalCard
import com.example.ui.components.DragonMetricTile
import com.example.ui.components.DragonQuickAction
import com.example.ui.theme.AshRose
import com.example.ui.theme.BrightVermilion
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.CinzelFontFamily
import com.example.ui.theme.CrimsonBorder
import com.example.ui.theme.DeepRuby
import com.example.ui.theme.EmberBlack
import com.example.ui.theme.GoldBorder
import com.example.ui.theme.ImperialCrimson
import com.example.ui.theme.JadeActive
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.LacquerElevated
import com.example.ui.theme.MoltenGold
import com.example.ui.theme.ObsidianVoid
import com.example.ui.theme.SilverWhite
import com.example.ui.theme.WarmMist
import kotlinx.coroutines.delay

private enum class HubBottomSection { FEED, STATUS }

@Composable
fun RelayDashboardScreen(
    uiState: RelayUiState,
    viewModel: RelayViewModel,
    isAdminUnlocked: Boolean,
    onRequestPermissions: () -> Unit,
    onOpenSimSheet: () -> Unit,
    onOpenRulesSheet: () -> Unit,
    onOpenFullInbox: () -> Unit,
    onOpenAdminLogin: () -> Unit,
    onOtpCopied: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val config = uiState.config
    var nowMillis by remember { mutableLongStateOf(System.currentTimeMillis()) }
    var activeSection by remember { mutableStateOf(HubBottomSection.FEED) }
    val enterState = remember { MutableTransitionState(false).apply { targetState = true } }

    LaunchedEffect(config.isRelayActive) {
        while (config.isRelayActive) {
            nowMillis = System.currentTimeMillis()
            delay(1_000L)
        }
    }

    val uptime = if (config.isRelayActive) {
        ElapsedTimeFormatter.formatElapsedHhMmSs(config.activatedAtMillis, nowMillis)
    } else "00:00:00"

    val missingPermissions = !uiState.permissions.receiveSmsGranted ||
        !uiState.permissions.notificationsGranted ||
        !uiState.permissions.readPhoneStateGranted

    BoxWithConstraints(modifier = modifier.fillMaxSize()) {
        val isWide = maxWidth >= 680.dp

        if (isWide) {
            // Side-by-side Tablet Bento Hub
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .statusBarsPadding()
                    .navigationBarsPadding()
                    .padding(horizontal = 24.dp, vertical = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(20.dp),
            ) {
                Column(
                    modifier = Modifier.weight(1.1f),
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                ) {
                    HeroLogoHeaderStrip(
                        isAdminUnlocked = isAdminUnlocked,
                        onOpenRulesSheet = onOpenRulesSheet,
                        onOpenAdminLogin = onOpenAdminLogin,
                    )
                    DragonMetalCard(
                        isActive = config.isRelayActive && !config.isDeviceRevoked,
                        isRevoked = config.isDeviceRevoked,
                        simDisplay = config.fullSimNumber,
                        simLabel = config.simLabel,
                        uptimeText = uptime,
                        sentCount = uiState.totalForwardedCount,
                        onCardTap = onOpenSimSheet,
                    )
                    BentoPowerAndStatsRow(
                        isActive = config.isRelayActive && !config.isDeviceRevoked,
                        enabled = !config.isDeviceRevoked,
                        otpCount = uiState.totalOtpCount,
                        failedCount = uiState.totalFailedCount,
                        onTogglePower = viewModel::toggleRelayActive,
                    )
                    QuickActionStrip(
                        uiState = uiState,
                        viewModel = viewModel,
                        onOpenSimSheet = onOpenSimSheet,
                        onOpenRulesSheet = onOpenRulesSheet,
                    )
                }
                Column(
                    modifier = Modifier.weight(0.9f),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    if (config.isDeviceRevoked) RevokedBanner()
                    if (missingPermissions) PermissionsAlertPill(onRequestPermissions)
                    FeedOrStatusSection(
                        activeSection = activeSection,
                        onSelectSection = { activeSection = it },
                        uiState = uiState,
                        onOpenFullInbox = onOpenFullInbox,
                        onOpenSimSheet = onOpenSimSheet,
                        onOpenRulesSheet = onOpenRulesSheet,
                        onOtpCopied = onOtpCopied,
                    )
                }
            }
        } else {
            // Single-Screen Mobile Fintech Super-App Hub (Zero bottom tab bar!)
            LazyColumn(
                modifier = Modifier.fillMaxSize().navigationBarsPadding(),
                contentPadding = PaddingValues(bottom = 28.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                // Full-bleed Dragon Pay artwork blending right behind the status bar
                item {
                    FullBleedDragonTopHero(
                        isAdminUnlocked = isAdminUnlocked,
                        onOpenRulesSheet = onOpenRulesSheet,
                        onOpenAdminLogin = onOpenAdminLogin,
                    )
                }

                if (config.isDeviceRevoked) {
                    item {
                        Box(Modifier.padding(horizontal = 16.dp)) { RevokedBanner() }
                    }
                }

                // Virtual Black-Gold Dragon Pay Metal Card
                item {
                    AnimatedVisibility(
                        visibleState = enterState,
                        enter = fadeIn(tween(340)) + slideInVertically(tween(340)) { it / 8 },
                    ) {
                        Box(Modifier.padding(horizontal = 16.dp)) {
                            DragonMetalCard(
                                isActive = config.isRelayActive && !config.isDeviceRevoked,
                                isRevoked = config.isDeviceRevoked,
                                simDisplay = config.fullSimNumber,
                                simLabel = config.simLabel,
                                uptimeText = uptime,
                                sentCount = uiState.totalForwardedCount,
                                onCardTap = onOpenSimSheet,
                            )
                        }
                    }
                }

                // Asymmetric Bento Row: Big Power Tile + Stacked OTP/Failed counters
                item {
                    AnimatedVisibility(
                        visibleState = enterState,
                        enter = fadeIn(tween(380, delayMillis = 60)) + slideInVertically(tween(380, delayMillis = 60)) { it / 6 },
                    ) {
                        Box(Modifier.padding(horizontal = 16.dp)) {
                            BentoPowerAndStatsRow(
                                isActive = config.isRelayActive && !config.isDeviceRevoked,
                                enabled = !config.isDeviceRevoked,
                                otpCount = uiState.totalOtpCount,
                                failedCount = uiState.totalFailedCount,
                                onTogglePower = viewModel::toggleRelayActive,
                            )
                        }
                    }
                }

                // 4 Circular Fintech Quick Action Buttons
                item {
                    Box(Modifier.padding(horizontal = 16.dp)) {
                        QuickActionStrip(
                            uiState = uiState,
                            viewModel = viewModel,
                            onOpenSimSheet = onOpenSimSheet,
                            onOpenRulesSheet = onOpenRulesSheet,
                        )
                    }
                }

                // Compact permission banner (auto-hides once granted!)
                if (missingPermissions) {
                    item {
                        Box(Modifier.padding(horizontal = 16.dp)) {
                            PermissionsAlertPill(onRequestPermissions)
                        }
                    }
                }

                // Segmented Inline Deck: Live Timeline Feed | Gateway Status Grid
                item {
                    Box(Modifier.padding(horizontal = 16.dp)) {
                        FeedOrStatusSection(
                            activeSection = activeSection,
                            onSelectSection = { activeSection = it },
                            uiState = uiState,
                            onOpenFullInbox = onOpenFullInbox,
                            onOpenSimSheet = onOpenSimSheet,
                            onOpenRulesSheet = onOpenRulesSheet,
                            onOtpCopied = onOtpCopied,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun FullBleedDragonTopHero(
    isAdminUnlocked: Boolean,
    onOpenRulesSheet: () -> Unit,
    onOpenAdminLogin: () -> Unit,
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(148.dp),
    ) {
        Image(
            painter = painterResource(id = R.drawable.dragon_pay_banner),
            contentDescription = "Dragon Pay Gateway",
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize(),
        )
        // Fade cleanly into diagonal brushed-carbon background below
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            ObsidianVoid.copy(alpha = 0.55f),
                            Color.Transparent,
                            ObsidianVoid.copy(alpha = 0.88f),
                            ObsidianVoid,
                        ),
                    ),
                ),
        )
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(horizontal = 14.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.End,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Surface(
                shape = CircleShape,
                color = EmberBlack.copy(alpha = 0.78f),
                border = BorderStroke(1.dp, GoldBorder),
            ) {
                IconButton(
                    onClick = onOpenRulesSheet,
                    modifier = Modifier.testTag("open_rules_sheet_button"),
                ) {
                    Icon(
                        imageVector = Icons.Default.Tune,
                        contentDescription = "Rules & Settings",
                        tint = ChampagneGold,
                        modifier = Modifier.size(20.dp),
                    )
                }
            }
            Spacer(modifier = Modifier.width(8.dp))
            Surface(
                shape = CircleShape,
                color = if (isAdminUnlocked) JadeActive.copy(alpha = 0.22f) else EmberBlack.copy(alpha = 0.78f),
                border = BorderStroke(1.dp, if (isAdminUnlocked) JadeActive else ImperialCrimson),
            ) {
                IconButton(
                    onClick = onOpenAdminLogin,
                    modifier = Modifier.testTag("open_admin_login_button"),
                ) {
                    Icon(
                        imageVector = Icons.Default.AdminPanelSettings,
                        contentDescription = "Admin Vault",
                        tint = if (isAdminUnlocked) JadeActive else MoltenGold,
                        modifier = Modifier.size(20.dp),
                    )
                }
            }
        }
    }
}

@Composable
private fun HeroLogoHeaderStrip(
    isAdminUnlocked: Boolean,
    onOpenRulesSheet: () -> Unit,
    onOpenAdminLogin: () -> Unit,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Image(
                painter = painterResource(id = R.drawable.dragon_pay_emblem),
                contentDescription = "Dragon Pay",
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .border(1.5.dp, MoltenGold, CircleShape),
            )
            Text(
                text = "DRAGON PAY",
                fontFamily = CinzelFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 20.sp,
                letterSpacing = 2.sp,
                color = ChampagneGold,
            )
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            IconButton(onClick = onOpenRulesSheet, modifier = Modifier.testTag("open_rules_sheet_button")) {
                Icon(Icons.Default.Tune, contentDescription = "Rules", tint = ChampagneGold)
            }
            IconButton(onClick = onOpenAdminLogin, modifier = Modifier.testTag("open_admin_login_button")) {
                Icon(
                    Icons.Default.AdminPanelSettings,
                    contentDescription = "Admin Vault",
                    tint = if (isAdminUnlocked) JadeActive else MoltenGold,
                )
            }
        }
    }
}

@Composable
private fun BentoPowerAndStatsRow(
    isActive: Boolean,
    enabled: Boolean,
    otpCount: Int,
    failedCount: Int,
    onTogglePower: () -> Unit,
) {
    Row(
        modifier = Modifier.fillMaxWidth().height(132.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        DragonBentoPowerTile(
            isActive = isActive,
            enabled = enabled,
            onClick = onTogglePower,
            modifier = Modifier.weight(1.05f),
        )
        Column(
            modifier = Modifier.weight(0.95f),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            DragonMetricTile(
                label = "OTPs",
                value = otpCount,
                accent = MoltenGold,
                modifier = Modifier.weight(1f),
            )
            DragonMetricTile(
                label = "Failed",
                value = failedCount,
                accent = if (failedCount > 0) BrightVermilion else AshRose,
                modifier = Modifier.weight(1f),
            )
        }
    }
}

@Composable
private fun QuickActionStrip(
    uiState: RelayUiState,
    viewModel: RelayViewModel,
    onOpenSimSheet: () -> Unit,
    onOpenRulesSheet: () -> Unit,
) {
    val revoked = uiState.config.isDeviceRevoked
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        DragonQuickAction(
            label = "Test Bot",
            icon = Icons.AutoMirrored.Filled.Send,
            accent = ChampagneGold,
            isLoading = uiState.isTestingTelegram,
            enabled = !revoked,
            testTag = "test_telegram_button",
            onClick = viewModel::testTelegramConnection,
            modifier = Modifier.weight(1f),
        )
        DragonQuickAction(
            label = "Test OTP",
            icon = Icons.Default.Bolt,
            accent = BrightVermilion,
            isLoading = uiState.isSendingTestRelay,
            enabled = !revoked,
            testTag = "send_test_relay_button",
            onClick = viewModel::sendTestRelay,
            modifier = Modifier.weight(1f),
        )
        DragonQuickAction(
            label = "SIM Line",
            icon = Icons.Default.SimCard,
            accent = JadeActive,
            testTag = "open_sim_sheet_button",
            onClick = onOpenSimSheet,
            modifier = Modifier.weight(1f),
        )
        DragonQuickAction(
            label = "Filters",
            icon = Icons.Default.FilterAlt,
            accent = MoltenGold,
            testTag = "quick_rules_button",
            onClick = onOpenRulesSheet,
            modifier = Modifier.weight(1f),
        )
    }
}

@Composable
private fun RevokedBanner() {
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = BrightVermilion.copy(alpha = 0.14f),
        border = BorderStroke(1.dp, BrightVermilion.copy(alpha = 0.6f)),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(Icons.Default.Block, contentDescription = null, tint = BrightVermilion)
            Text(
                text = "Device removed by Admin — forwarding disabled.",
                style = MaterialTheme.typography.bodyMedium,
                color = BrightVermilion,
            )
        }
    }
}

@Composable
private fun PermissionsAlertPill(onRequestPermissions: () -> Unit) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .minimumInteractiveComponentSize()
            .clip(RoundedCornerShape(18.dp))
            .clickable { onRequestPermissions() }
            .testTag("grant_permissions_button"),
        shape = RoundedCornerShape(18.dp),
        color = DeepRuby.copy(alpha = 0.55f),
        border = BorderStroke(1.dp, MoltenGold.copy(alpha = 0.65f)),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.weight(1f),
            ) {
                Icon(Icons.Default.Security, contentDescription = null, tint = MoltenGold, modifier = Modifier.size(20.dp))
                Text(
                    text = "Tap to allow SMS, SIM & Alert permissions",
                    style = MaterialTheme.typography.bodyMedium,
                    color = ChampagneGold,
                )
            }
            Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null, tint = MoltenGold, modifier = Modifier.size(18.dp))
        }
    }
}

@Composable
private fun FeedOrStatusSection(
    activeSection: HubBottomSection,
    onSelectSection: (HubBottomSection) -> Unit,
    uiState: RelayUiState,
    onOpenFullInbox: () -> Unit,
    onOpenSimSheet: () -> Unit,
    onOpenRulesSheet: () -> Unit,
    onOtpCopied: (String) -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        // Inline Segmented Pill Switch + View All
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Surface(
                shape = RoundedCornerShape(50),
                color = EmberBlack.copy(alpha = 0.9f),
                border = BorderStroke(1.dp, CrimsonBorder),
            ) {
                Row(modifier = Modifier.padding(4.dp)) {
                    HubBottomSection.entries.forEach { sec ->
                        val selected = activeSection == sec
                        Surface(
                            modifier = Modifier
                                .clip(RoundedCornerShape(50))
                                .clickable { onSelectSection(sec) }
                                .testTag("hub_switch_${sec.name.lowercase()}"),
                            shape = RoundedCornerShape(50),
                            color = if (selected) DeepRuby else Color.Transparent,
                            border = if (selected) BorderStroke(1.dp, MoltenGold.copy(alpha = 0.6f)) else null,
                        ) {
                            Text(
                                text = if (sec == HubBottomSection.FEED) "Live Feed" else "Status",
                                style = MaterialTheme.typography.labelSmall,
                                color = if (selected) ChampagneGold else WarmMist,
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                            )
                        }
                    }
                }
            }

            TextButton(
                onClick = onOpenFullInbox,
                modifier = Modifier.testTag("open_full_inbox_button"),
            ) {
                Text("View All (${uiState.allMessages.size})", color = MoltenGold, style = MaterialTheme.typography.labelSmall)
                Spacer(modifier = Modifier.width(2.dp))
                Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null, tint = MoltenGold, modifier = Modifier.size(14.dp))
            }
        }

        AnimatedContent(
            targetState = activeSection,
            transitionSpec = { fadeIn(tween(200)) togetherWith fadeOut(tween(150)) },
            label = "hub_section_switch",
        ) { section ->
            if (section == HubBottomSection.FEED) {
                val preview = uiState.allMessages.take(5)
                if (preview.isEmpty()) {
                    DragonLacquerCard {
                        Text(
                            text = "No activity yet",
                            style = MaterialTheme.typography.titleMedium,
                            color = SilverWhite,
                        )
                        Text(
                            text = "Tap Test OTP above or turn on the gateway to watch SMS & OTPs stream into this live timeline.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = WarmMist,
                        )
                    }
                } else {
                    // Sleek vertical-rail timeline instead of bulky cards!
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        preview.forEachIndexed { idx, msg ->
                            TimelineFeedRow(
                                item = msg,
                                isLast = idx == preview.lastIndex,
                                onOtpCopied = onOtpCopied,
                            )
                        }
                    }
                }
            } else {
                val config = uiState.config
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        StatusMiniTile(
                            title = "Telegram Vault",
                            value = if (config.hasValidTelegramDestination) "Sealed & Ready" else "Missing Keys",
                            accent = if (config.hasValidTelegramDestination) JadeActive else MoltenGold,
                            icon = if (config.hasValidTelegramDestination) Icons.Default.CheckCircle else Icons.Default.Lock,
                            onClick = {},
                            modifier = Modifier.weight(1f),
                        )
                        StatusMiniTile(
                            title = "Filter Mode",
                            value = config.filterMode.title.substringBefore(" "),
                            accent = MoltenGold,
                            icon = Icons.Default.FilterAlt,
                            onClick = onOpenRulesSheet,
                            modifier = Modifier.weight(1f),
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        StatusMiniTile(
                            title = "SIM Slot",
                            value = config.simSlotFilter.label,
                            accent = ChampagneGold,
                            icon = Icons.Default.SimCard,
                            onClick = onOpenSimSheet,
                            modifier = Modifier.weight(1f),
                        )
                        StatusMiniTile(
                            title = "Auto-Resume",
                            value = if (config.autoStartOnBoot) "Enabled" else "Off",
                            accent = if (config.autoStartOnBoot) JadeActive else AshRose,
                            icon = Icons.Default.Bolt,
                            onClick = onOpenRulesSheet,
                            modifier = Modifier.weight(1f),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun TimelineFeedRow(
    item: ForwardedMessageEntity,
    isLast: Boolean,
    onOtpCopied: (String) -> Unit,
) {
    val clipboard = LocalClipboardManager.current
    val dotColor = when (item.deliveryStatus) {
        DeliveryStatus.FORWARDED -> JadeActive
        DeliveryStatus.FAILED -> BrightVermilion
        DeliveryStatus.FILTERED -> AshRose
    }

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Spacer(modifier = Modifier.height(10.dp))
            Box(
                modifier = Modifier
                    .size(10.dp)
                    .clip(CircleShape)
                    .background(dotColor),
            )
            if (!isLast) {
                Box(
                    modifier = Modifier
                        .width(1.5.dp)
                        .height(54.dp)
                        .background(
                            Brush.verticalGradient(
                                listOf(dotColor.copy(alpha = 0.55f), CrimsonBorder),
                            ),
                        ),
                )
            }
        }

        Row(
            modifier = Modifier
                .weight(1f)
                .clip(RoundedCornerShape(14.dp))
                .background(LacquerElevated.copy(alpha = 0.55f))
                .border(0.8.dp, CrimsonBorder, RoundedCornerShape(14.dp))
                .padding(horizontal = 12.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = item.sender,
                    style = MaterialTheme.typography.titleMedium,
                    color = SilverWhite,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = item.body,
                    style = MaterialTheme.typography.labelSmall,
                    color = WarmMist,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = "${ElapsedTimeFormatter.formatDateTime(item.receivedAtMillis)} • ${item.deliveryStatus.label}",
                    style = MaterialTheme.typography.labelSmall,
                    color = dotColor,
                )
            }
            if (!item.extractedOtp.isNullOrBlank()) {
                Spacer(modifier = Modifier.width(8.dp))
                Surface(
                    modifier = Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .clickable {
                            clipboard.setText(AnnotatedString(item.extractedOtp))
                            onOtpCopied(item.extractedOtp)
                        }
                        .testTag("timeline_copy_otp_${item.id}"),
                    shape = RoundedCornerShape(10.dp),
                    color = DeepRuby,
                    border = BorderStroke(1.dp, MoltenGold.copy(alpha = 0.7f)),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        Text(
                            text = item.extractedOtp,
                            fontFamily = JetBrainsMonoFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp,
                            color = ChampagneGold,
                        )
                        Icon(
                            imageVector = Icons.Default.ContentCopy,
                            contentDescription = "Copy OTP",
                            tint = MoltenGold,
                            modifier = Modifier.size(12.dp),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun StatusMiniTile(
    title: String,
    value: String,
    accent: Color,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier
            .clip(RoundedCornerShape(18.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(18.dp),
        color = EmberBlack.copy(alpha = 0.85f),
        border = BorderStroke(1.dp, CrimsonBorder),
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Icon(icon, contentDescription = null, tint = accent, modifier = Modifier.size(18.dp))
            Text(title, style = MaterialTheme.typography.labelSmall, color = AshRose)
            Text(value, style = MaterialTheme.typography.titleMedium, color = SilverWhite, maxLines = 1)
        }
    }
}
