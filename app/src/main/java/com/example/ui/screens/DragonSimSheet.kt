package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.SimCard
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SuggestionChip
import androidx.compose.material3.SuggestionChipDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.domain.SimSlotFilter
import com.example.ui.RelayUiState
import com.example.ui.RelayViewModel
import com.example.ui.components.CountryCodeFieldButton
import com.example.ui.components.DragonIconPillHeader
import com.example.ui.components.relayTextFieldColors
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.CrimsonBorder
import com.example.ui.theme.DeepRuby
import com.example.ui.theme.GoldBorder
import com.example.ui.theme.ImperialCrimson
import com.example.ui.theme.LacquerElevated
import com.example.ui.theme.MoltenGold
import com.example.ui.theme.SilverWhite
import com.example.ui.theme.WarmMist

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun DragonSimSheet(
    uiState: RelayUiState,
    viewModel: RelayViewModel,
    onDismiss: () -> Unit,
) {
    val config = uiState.config
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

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
                title = "Active SIM Card Setup",
                icon = Icons.Default.SimCard,
                accentColor = MoltenGold,
            )

            Text(
                text = "Link the phone number shown on your Dragon Pay metal card and Telegram alerts.",
                style = MaterialTheme.typography.bodyMedium,
                color = WarmMist,
            )

            if (uiState.detectedSims.isNotEmpty()) {
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    uiState.detectedSims.forEach { sim ->
                        SuggestionChip(
                            onClick = { viewModel.applyDetectedSim(sim) },
                            label = { Text(sim.displayLabel, color = SilverWhite) },
                            colors = SuggestionChipDefaults.suggestionChipColors(
                                containerColor = DeepRuby.copy(alpha = 0.6f),
                            ),
                            border = BorderStroke(1.dp, GoldBorder),
                        )
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                CountryCodeFieldButton(
                    selectedDialCode = config.simCountryCode,
                    onSelectCountry = { option ->
                        viewModel.updateSimConfig(
                            countryCode = option.dialCode,
                            number = config.simNumber,
                            label = config.simLabel,
                            slotFilter = config.simSlotFilter,
                        )
                    },
                    testTag = "sim_country_picker",
                )
                OutlinedTextField(
                    value = config.simNumber,
                    onValueChange = { input ->
                        viewModel.updateSimConfig(
                            countryCode = config.simCountryCode,
                            number = input,
                            label = config.simLabel,
                            slotFilter = config.simSlotFilter,
                        )
                    },
                    label = { Text("Phone Number") },
                    placeholder = { Text("9876543210") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    colors = relayTextFieldColors(),
                    modifier = Modifier.weight(1f).testTag("sim_number_input"),
                )
            }

            OutlinedTextField(
                value = config.simLabel,
                onValueChange = { label ->
                    viewModel.updateSimConfig(
                        countryCode = config.simCountryCode,
                        number = config.simNumber,
                        label = label,
                        slotFilter = config.simSlotFilter,
                    )
                },
                label = { Text("Device / SIM Label") },
                placeholder = { Text("e.g. Dragon Pay Line 1") },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                colors = relayTextFieldColors(),
                modifier = Modifier.fillMaxWidth().testTag("sim_label_input"),
            )

            Text(
                text = "Listen on SIM Slot",
                style = MaterialTheme.typography.labelSmall,
                color = MoltenGold,
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                SimSlotFilter.entries.forEach { slot ->
                    val selected = config.simSlotFilter == slot
                    FilterChip(
                        selected = selected,
                        onClick = {
                            viewModel.updateSimConfig(
                                countryCode = config.simCountryCode,
                                number = config.simNumber,
                                label = config.simLabel,
                                slotFilter = slot,
                            )
                        },
                        label = { Text(slot.label) },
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
                        modifier = Modifier.testTag("sim_slot_${slot.name.lowercase()}"),
                    )
                }
            }

            Spacer(modifier = Modifier.height(4.dp))

            Button(
                onClick = onDismiss,
                colors = ButtonDefaults.buttonColors(
                    containerColor = ImperialCrimson,
                    contentColor = SilverWhite,
                ),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth().height(50.dp),
            ) {
                Text("DONE", style = MaterialTheme.typography.labelLarge)
            }
        }
    }
}
