package com.example.ui.screens

import android.content.Intent
import android.provider.Settings
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.BatteryChargingFull
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.InputChip
import androidx.compose.material3.InputChipDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.domain.ForwardingFilterMode
import com.example.ui.RelayUiState
import com.example.ui.RelayViewModel
import com.example.ui.components.DragonIconPillHeader
import com.example.ui.components.relayTextFieldColors
import com.example.ui.theme.BrightVermilion
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.CrimsonBorder
import com.example.ui.theme.DeepRuby
import com.example.ui.theme.EmberBlack
import com.example.ui.theme.GoldBorder
import com.example.ui.theme.ImperialCrimson
import com.example.ui.theme.JadeActive
import com.example.ui.theme.LacquerElevated
import com.example.ui.theme.MoltenGold
import com.example.ui.theme.ObsidianVoid
import com.example.ui.theme.SilverWhite
import com.example.ui.theme.WarmMist

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun DragonRulesSheet(
    uiState: RelayUiState,
    viewModel: RelayViewModel,
    isAdminUnlocked: Boolean,
    onOpenAdminLogin: () -> Unit,
    onDismiss: () -> Unit,
) {
    val config = uiState.config
    val context = LocalContext.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var newKeyword by remember { mutableStateOf("") }
    var newBlockedSender by remember { mutableStateOf("") }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = LacquerElevated,
        contentColor = SilverWhite,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .navigationBarsPadding()
                .padding(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            DragonIconPillHeader(
                title = "Rules & Gateway Settings",
                icon = Icons.Default.Tune,
                accentColor = MoltenGold,
            )

            // Horizontal 3-Way Mode Picker
            Text(
                text = "Forwarding Filter",
                style = MaterialTheme.typography.labelSmall,
                color = MoltenGold,
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                ForwardingFilterMode.entries.forEach { mode ->
                    val selected = config.filterMode == mode
                    val shortLabel = when (mode) {
                        ForwardingFilterMode.ALL_SMS -> "All SMS"
                        ForwardingFilterMode.OTP_ONLY -> "OTP Only"
                        ForwardingFilterMode.KEYWORD_MATCH -> "Keywords"
                    }
                    Surface(
                        modifier = Modifier
                            .weight(1f)
                            .minimumInteractiveComponentSize()
                            .clip(RoundedCornerShape(14.dp))
                            .clickable { viewModel.setFilterMode(mode) }
                            .testTag("filter_mode_${mode.name.lowercase()}"),
                        shape = RoundedCornerShape(14.dp),
                        color = if (selected) DeepRuby else EmberBlack,
                        border = BorderStroke(1.dp, if (selected) MoltenGold else CrimsonBorder),
                    ) {
                        Text(
                            text = shortLabel,
                            style = MaterialTheme.typography.labelSmall,
                            color = if (selected) ChampagneGold else WarmMist,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 14.dp),
                            maxLines = 1,
                        )
                    }
                }
            }

            AnimatedVisibility(
                visible = config.filterMode == ForwardingFilterMode.KEYWORD_MATCH,
                enter = expandVertically() + fadeIn(),
                exit = shrinkVertically() + fadeOut(),
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        OutlinedTextField(
                            value = newKeyword,
                            onValueChange = { newKeyword = it },
                            label = { Text("Add keyword (HDFC, OTP)") },
                            singleLine = true,
                            shape = RoundedCornerShape(14.dp),
                            colors = relayTextFieldColors(),
                            modifier = Modifier.weight(1f).testTag("add_keyword_input"),
                        )
                        IconButton(
                            onClick = {
                                viewModel.addKeyword(newKeyword)
                                newKeyword = ""
                            },
                            modifier = Modifier.minimumInteractiveComponentSize().testTag("add_keyword_button"),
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
                                    Icon(Icons.Default.Close, contentDescription = "Remove $keyword", modifier = Modifier.size(16.dp))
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

            // Blocked senders
            Text(
                text = "Blocked Senders",
                style = MaterialTheme.typography.labelSmall,
                color = BrightVermilion,
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                OutlinedTextField(
                    value = newBlockedSender,
                    onValueChange = { newBlockedSender = it },
                    label = { Text("Ignore sender ID or number") },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    colors = relayTextFieldColors(),
                    modifier = Modifier.weight(1f).testTag("blocked_sender_input"),
                )
                IconButton(
                    onClick = {
                        viewModel.addBlockedSender(newBlockedSender)
                        newBlockedSender = ""
                    },
                    modifier = Modifier.minimumInteractiveComponentSize().testTag("add_blocked_sender_button"),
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
                                Icon(Icons.Default.Close, contentDescription = "Unblock $blocked", modifier = Modifier.size(16.dp))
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

            // Compact toggles
            SheetToggleRow("Pin OTP at Top", config.pinOtpAtTop, "toggle_pin_otp") {
                viewModel.updateFormattingAndBoot(config.includeSenderId, config.includeSimTag, it, config.autoStartOnBoot)
            }
            SheetToggleRow("Include Sender ID", config.includeSenderId, "toggle_include_sender") {
                viewModel.updateFormattingAndBoot(it, config.includeSimTag, config.pinOtpAtTop, config.autoStartOnBoot)
            }
            SheetToggleRow("Include SIM Tag", config.includeSimTag, "toggle_include_sim") {
                viewModel.updateFormattingAndBoot(config.includeSenderId, it, config.pinOtpAtTop, config.autoStartOnBoot)
            }
            SheetToggleRow("Auto-Resume on Reboot", config.autoStartOnBoot, "toggle_auto_boot") {
                viewModel.updateFormattingAndBoot(config.includeSenderId, config.includeSimTag, config.pinOtpAtTop, it)
            }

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
                modifier = Modifier.fillMaxWidth().height(48.dp).testTag("battery_settings_button"),
            ) {
                Icon(Icons.Default.BatteryChargingFull, contentDescription = null, tint = MoltenGold, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("24/7 Battery Optimization", color = ChampagneGold)
            }

            Button(
                onClick = {
                    onDismiss()
                    onOpenAdminLogin()
                },
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (isAdminUnlocked) JadeActive else ImperialCrimson,
                    contentColor = if (isAdminUnlocked) ObsidianVoid else SilverWhite,
                ),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth().height(50.dp).testTag("sheet_admin_login_button"),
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
}

@Composable
private fun SheetToggleRow(
    title: String,
    checked: Boolean,
    testTag: String,
    onCheckedChange: (Boolean) -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .minimumInteractiveComponentSize()
            .clickable { onCheckedChange(!checked) }
            .padding(vertical = 2.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(text = title, style = MaterialTheme.typography.bodyLarge, color = SilverWhite)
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
