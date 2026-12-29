package com.example.ui.screens

import android.content.Intent
import android.provider.Settings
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.BatteryChargingFull
import androidx.compose.material.icons.filled.Block
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.FilterAlt
import androidx.compose.material.icons.filled.FormatListBulleted
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.InputChip
import androidx.compose.material3.InputChipDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.domain.ForwardingFilterMode
import com.example.ui.RelayUiState
import com.example.ui.RelayViewModel
import com.example.ui.components.DragonLacquerCard
import com.example.ui.components.RelaySectionCard
import com.example.ui.components.relayTextFieldColors
import com.example.ui.theme.BrightVermilion
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.CrimsonBorder
import com.example.ui.theme.DeepRuby
import com.example.ui.theme.EmberBlack
import com.example.ui.theme.GoldBorder
import com.example.ui.theme.ImperialCrimson
import com.example.ui.theme.JadeActive
import com.example.ui.theme.MoltenGold
import com.example.ui.theme.ObsidianVoid
import com.example.ui.theme.SilverWhite
import com.example.ui.theme.WarmMist

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun RulesScreen(
    uiState: RelayUiState,
    viewModel: RelayViewModel,
    isAdminUnlocked: Boolean,
    onOpenAdminLogin: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val config = uiState.config
    val context = LocalContext.current
    var newKeyword by remember { mutableStateOf("") }
    var newBlockedSender by remember { mutableStateOf("") }

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter,
    ) {
        LazyColumn(
            modifier = Modifier
                .widthIn(max = 680.dp)
                .fillMaxSize(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            // Gold-Trimmed Admin Vault Entry
            item {
                DragonLacquerCard(goldTrim = true) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(
                                    Brush.linearGradient(listOf(ImperialCrimson, DeepRuby)),
                                ),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                imageVector = Icons.Default.AdminPanelSettings,
                                contentDescription = null,
                                tint = ChampagneGold,
                                modifier = Modifier.size(24.dp),
                            )
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "ADMIN VAULT",
                                style = MaterialTheme.typography.headlineMedium,
                                color = ChampagneGold,
                            )
                            Text(
                                text = if (isAdminUnlocked) {
                                    "Session unlocked — manage connected devices."
                                } else {
                                    "ID, password & security question required."
                                },
                                style = MaterialTheme.typography.bodyMedium,
                                color = WarmMist,
                            )
                        }
                    }

                    Button(
                        onClick = onOpenAdminLogin,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (isAdminUnlocked) JadeActive else ImperialCrimson,
                            contentColor = if (isAdminUnlocked) ObsidianVoid else SilverWhite,
                        ),
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .testTag("open_admin_login_button"),
                    ) {
                        Icon(Icons.Default.AdminPanelSettings, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = if (isAdminUnlocked) "OPEN ADMIN PANEL" else "ADMIN LOGIN",
                            style = MaterialTheme.typography.labelLarge,
                        )
                    }
                }
            }

            // Forwarding Mode Selector with Animated Keyword Expansion
            item {
                RelaySectionCard(
                    title = "Forwarding Mode",
                    icon = Icons.Default.FilterAlt,
                    accentColor = MoltenGold,
                ) {
                    ForwardingFilterMode.entries.forEach { mode ->
                        val selected = config.filterMode == mode
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .minimumInteractiveComponentSize()
                                .clip(RoundedCornerShape(16.dp))
                                .clickable { viewModel.setFilterMode(mode) }
                                .testTag("filter_mode_${mode.name.lowercase()}"),
                            shape = RoundedCornerShape(16.dp),
                            color = if (selected) DeepRuby.copy(alpha = 0.65f) else EmberBlack.copy(alpha = 0.72f),
                            border = BorderStroke(
                                1.dp,
                                if (selected) MoltenGold else CrimsonBorder,
                            ),
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                            ) {
                                RadioButton(
                                    selected = selected,
                                    onClick = { viewModel.setFilterMode(mode) },
                                    colors = RadioButtonDefaults.colors(
                                        selectedColor = MoltenGold,
                                        unselectedColor = WarmMist,
                                    ),
                                )
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = mode.title,
                                        style = MaterialTheme.typography.titleMedium,
                                        color = if (selected) ChampagneGold else SilverWhite,
                                    )
                                    Text(
                                        text = mode.subtitle,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = WarmMist,
                                    )
                                }
                            }
                        }
                    }

                    AnimatedVisibility(
                        visible = config.filterMode == ForwardingFilterMode.KEYWORD_MATCH,
                        enter = expandVertically() + fadeIn(),
                        exit = shrinkVertically() + fadeOut(),
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Spacer(modifier = Modifier.height(4.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                OutlinedTextField(
                                    value = newKeyword,
                                    onValueChange = { newKeyword = it },
                                    label = { Text("Add keyword (e.g. HDFC, OTP)") },
                                    singleLine = true,
                                    shape = RoundedCornerShape(14.dp),
                                    colors = relayTextFieldColors(),
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("add_keyword_input"),
                                )
                                IconButton(
                                    onClick = {
                                        viewModel.addKeyword(newKeyword)
                                        newKeyword = ""
                                    },
                                    modifier = Modifier
                                        .minimumInteractiveComponentSize()
                                        .testTag("add_keyword_button"),
                                ) {
                                    Icon(Icons.Default.Add, contentDescription = "Add keyword", tint = JadeActive)
                                }
                            }
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                config.customKeywords.forEach { keyword ->
                                    InputChip(
                                        selected = true,
                                        onClick = { viewModel.removeKeyword(keyword) },
                                        label = { Text(keyword) },
                                        trailingIcon = {
                                            Icon(
                                                imageVector = Icons.Default.Close,
                                                contentDescription = "Remove $keyword",
                                                modifier = Modifier.size(16.dp),
                                            )
                                        },
                                        colors = InputChipDefaults.inputChipColors(
                                            selectedContainerColor = DeepRuby,
                                            selectedLabelColor = ChampagneGold,
                                            selectedTrailingIconColor = MoltenGold,
                                        ),
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Blocked Senders
            item {
                RelaySectionCard(
                    title = "Blocked Senders",
                    icon = Icons.Default.Block,
                    accentColor = BrightVermilion,
                ) {
                    Text(
                        text = "Ignore spam or promotional sender IDs.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = WarmMist,
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        OutlinedTextField(
                            value = newBlockedSender,
                            onValueChange = { newBlockedSender = it },
                            label = { Text("Sender name or number") },
                            singleLine = true,
                            shape = RoundedCornerShape(14.dp),
                            colors = relayTextFieldColors(),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("blocked_sender_input"),
                        )
                        IconButton(
                            onClick = {
                                viewModel.addBlockedSender(newBlockedSender)
                                newBlockedSender = ""
                            },
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("add_blocked_sender_button"),
                        ) {
                            Icon(Icons.Default.Add, contentDescription = "Add blocked sender", tint = BrightVermilion)
                        }
                    }
                    if (config.blockedSenders.isNotEmpty()) {
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            config.blockedSenders.forEach { blocked ->
                                InputChip(
                                    selected = true,
                                    onClick = { viewModel.removeBlockedSender(blocked) },
                                    label = { Text(blocked) },
                                    trailingIcon = {
                                        Icon(
                                            imageVector = Icons.Default.Close,
                                            contentDescription = "Unblock $blocked",
                                            modifier = Modifier.size(16.dp),
                                        )
                                    },
                                    colors = InputChipDefaults.inputChipColors(
                                        selectedContainerColor = BrightVermilion.copy(alpha = 0.16f),
                                        selectedLabelColor = SilverWhite,
                                        selectedTrailingIconColor = BrightVermilion,
                                    ),
                                )
                            }
                        }
                    }
                }
            }

            // Formatting & Boot Toggles
            item {
                RelaySectionCard(
                    title = "Message Formatting",
                    icon = Icons.Default.FormatListBulleted,
                    accentColor = JadeActive,
                ) {
                    RuleToggleRow(
                        title = "Pin OTP at Top",
                        subtitle = "Highlight 4–8 digit verification code first",
                        checked = config.pinOtpAtTop,
                        onCheckedChange = {
                            viewModel.updateFormattingAndBoot(
                                includeSenderId = config.includeSenderId,
                                includeSimTag = config.includeSimTag,
                                pinOtpAtTop = it,
                                autoStartOnBoot = config.autoStartOnBoot,
                            )
                        },
                        testTag = "toggle_pin_otp",
                    )
                    RuleToggleRow(
                        title = "Include Sender ID",
                        subtitle = "Show original SMS sender name or number",
                        checked = config.includeSenderId,
                        onCheckedChange = {
                            viewModel.updateFormattingAndBoot(
                                includeSenderId = it,
                                includeSimTag = config.includeSimTag,
                                pinOtpAtTop = config.pinOtpAtTop,
                                autoStartOnBoot = config.autoStartOnBoot,
                            )
                        },
                        testTag = "toggle_include_sender",
                    )
                    RuleToggleRow(
                        title = "Include SIM Tag",
                        subtitle = "Show which SIM line received the message",
                        checked = config.includeSimTag,
                        onCheckedChange = {
                            viewModel.updateFormattingAndBoot(
                                includeSenderId = config.includeSenderId,
                                includeSimTag = it,
                                pinOtpAtTop = config.pinOtpAtTop,
                                autoStartOnBoot = config.autoStartOnBoot,
                            )
                        },
                        testTag = "toggle_include_sim",
                    )
                    RuleToggleRow(
                        title = "Auto-Resume on Reboot",
                        subtitle = "Restart Dragon Pay automatically after reboot",
                        checked = config.autoStartOnBoot,
                        onCheckedChange = {
                            viewModel.updateFormattingAndBoot(
                                includeSenderId = config.includeSenderId,
                                includeSimTag = config.includeSimTag,
                                pinOtpAtTop = config.pinOtpAtTop,
                                autoStartOnBoot = it,
                            )
                        },
                        testTag = "toggle_auto_boot",
                    )
                }
            }

            // Battery Optimization
            item {
                RelaySectionCard(
                    title = "24/7 Background Power",
                    icon = Icons.Default.BatteryChargingFull,
                    accentColor = MoltenGold,
                ) {
                    Text(
                        text = "Turn off battery optimization for Dragon Pay so forwarding never pauses.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = WarmMist,
                    )
                    OutlinedButton(
                        onClick = {
                            runCatching {
                                context.startActivity(
                                    Intent(Settings.ACTION_IGNORE_BATTERY_OPTIMIZATION_SETTINGS).apply {
                                        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                                    },
                                )
                            }
                        },
                        border = BorderStroke(1.dp, GoldBorder),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("battery_settings_button"),
                    ) {
                        Text("Open Battery Settings", color = ChampagneGold)
                    }
                }
            }

            item { Spacer(modifier = Modifier.height(6.dp)) }
        }
    }
}

@Composable
private fun RuleToggleRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    testTag: String,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .minimumInteractiveComponentSize()
            .clickable { onCheckedChange(!checked) }
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = SilverWhite,
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodyMedium,
                color = WarmMist,
            )
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = ObsidianVoid,
                checkedTrackColor = MoltenGold,
                uncheckedTrackColor = EmberBlack,
                uncheckedBorderColor = CrimsonBorder,
            ),
            modifier = Modifier.testTag(testTag),
        )
    }
}
