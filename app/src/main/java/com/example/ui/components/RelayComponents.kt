package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import com.example.domain.CountryCodeOption
import com.example.domain.CountryCodes
import com.example.ui.theme.AshRose
import com.example.ui.theme.BrightVermilion
import com.example.ui.theme.CrimsonBorder
import com.example.ui.theme.EmberBlack
import com.example.ui.theme.GoldBorder
import com.example.ui.theme.ImperialCrimson
import com.example.ui.theme.JadeActive
import com.example.ui.theme.LacquerElevated
import com.example.ui.theme.LacquerInput
import com.example.ui.theme.MoltenGold
import com.example.ui.theme.ObsidianVoid
import com.example.ui.theme.SilverWhite
import com.example.ui.theme.WarmMist

@Composable
fun RelaySectionCard(
    title: String,
    icon: ImageVector,
    modifier: Modifier = Modifier,
    accentColor: Color = MoltenGold,
    goldTrim: Boolean = false,
    trailing: (@Composable () -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    DragonLacquerCard(
        modifier = modifier,
        goldTrim = goldTrim,
    ) {
        DragonIconPillHeader(
            title = title,
            icon = icon,
            accentColor = accentColor,
            trailing = trailing,
        )
        content()
    }
}

@Composable
fun StatusPulseBadge(
    isActive: Boolean,
    modifier: Modifier = Modifier,
) {
    val color by animateColorAsState(
        targetValue = if (isActive) JadeActive else MoltenGold,
        animationSpec = tween(300),
        label = "status_color",
    )
    val transition = rememberInfiniteTransition(label = "pulse_transition")
    val pulseScale by transition.animateFloat(
        initialValue = 0.8f,
        targetValue = 1.35f,
        animationSpec = infiniteRepeatable(
            animation = tween(950),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "pulse_scale",
    )

    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(50),
        color = EmberBlack.copy(alpha = 0.85f),
        border = BorderStroke(1.dp, color.copy(alpha = 0.6f)),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(7.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(8.dp)
                    .scale(if (isActive) pulseScale else 1f)
                    .clip(CircleShape)
                    .background(color),
            )
            Text(
                text = if (isActive) "LIVE" else "STANDBY",
                style = MaterialTheme.typography.labelMedium,
                color = color,
                fontWeight = FontWeight.Bold,
            )
        }
    }
}

@Composable
fun CountryCodeFieldButton(
    selectedDialCode: String,
    onSelectCountry: (CountryCodeOption) -> Unit,
    testTag: String,
    modifier: Modifier = Modifier,
) {
    var showDialog by remember { mutableStateOf(false) }
    val selected = remember(selectedDialCode) { CountryCodes.findByDialCode(selectedDialCode) }

    Surface(
        modifier = modifier
            .minimumInteractiveComponentSize()
            .clip(RoundedCornerShape(14.dp))
            .clickable { showDialog = true }
            .testTag(testTag),
        shape = RoundedCornerShape(14.dp),
        color = LacquerInput,
        border = BorderStroke(1.dp, CrimsonBorder),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Text(
                text = "${selected.flagEmoji} ${selected.dialCode}",
                style = MaterialTheme.typography.bodyMedium,
                color = SilverWhite,
            )
            Icon(
                imageVector = Icons.Default.ArrowDropDown,
                contentDescription = "Select country code",
                tint = MoltenGold,
                modifier = Modifier.size(18.dp),
            )
        }
    }

    if (showDialog) {
        AlertDialog(
            onDismissRequest = { showDialog = false },
            containerColor = LacquerElevated,
            titleContentColor = SilverWhite,
            title = { Text("Select Country Code", style = MaterialTheme.typography.titleLarge) },
            text = {
                LazyColumn(
                    modifier = Modifier.height(320.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    items(CountryCodes.supportedCountries) { option ->
                        val isSelected = option.dialCode == selected.dialCode && option.isoCode == selected.isoCode
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .minimumInteractiveComponentSize()
                                .clip(RoundedCornerShape(12.dp))
                                .background(
                                    if (isSelected) ImperialCrimson.copy(alpha = 0.25f) else EmberBlack,
                                )
                                .border(
                                    width = 1.dp,
                                    color = if (isSelected) MoltenGold.copy(alpha = 0.6f) else Color.Transparent,
                                    shape = RoundedCornerShape(12.dp),
                                )
                                .clickable {
                                    onSelectCountry(option)
                                    showDialog = false
                                }
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Text(
                                text = "${option.flagEmoji}  ${option.name}",
                                style = MaterialTheme.typography.bodyMedium,
                                color = SilverWhite,
                            )
                            Text(
                                text = option.dialCode,
                                style = MaterialTheme.typography.labelMedium,
                                color = MoltenGold,
                            )
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showDialog = false }) {
                    Text("Close", color = MoltenGold)
                }
            },
        )
    }
}

@Composable
fun PermissionStatusPill(
    label: String,
    granted: Boolean,
    modifier: Modifier = Modifier,
) {
    val tint = if (granted) JadeActive else MoltenGold
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(50),
        color = tint.copy(alpha = 0.10f),
        border = BorderStroke(1.dp, tint.copy(alpha = 0.45f)),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp),
        ) {
            Icon(
                imageVector = if (granted) Icons.Default.CheckCircle else Icons.Default.Warning,
                contentDescription = if (granted) "$label granted" else "$label needed",
                tint = tint,
                modifier = Modifier.size(14.dp),
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = tint,
            )
        }
    }
}

@Composable
fun relayTextFieldColors() = OutlinedTextFieldDefaults.colors(
    focusedTextColor = SilverWhite,
    unfocusedTextColor = SilverWhite,
    focusedContainerColor = LacquerInput,
    unfocusedContainerColor = LacquerInput,
    focusedBorderColor = MoltenGold,
    unfocusedBorderColor = CrimsonBorder,
    focusedLabelColor = MoltenGold,
    unfocusedLabelColor = AshRose,
    cursorColor = MoltenGold,
)

@Composable
fun AdminPinLockOverlay(
    onUnlock: (String) -> Boolean,
) {
    var enteredPin by remember { mutableStateOf("") }
    var showError by remember { mutableStateOf(false) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianVoid)
            .padding(24.dp),
        contentAlignment = Alignment.Center,
    ) {
        DragonLacquerCard(
            modifier = Modifier.widthIn(max = 400.dp),
            goldTrim = true,
        ) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                Box(
                    modifier = Modifier
                        .size(60.dp)
                        .clip(CircleShape)
                        .background(
                            Brush.radialGradient(
                                listOf(ImperialCrimson.copy(alpha = 0.45f), EmberBlack),
                            ),
                        )
                        .border(1.5.dp, GoldBorder, CircleShape),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = Icons.Default.Lock,
                        contentDescription = "Dragon Pay Locked",
                        tint = MoltenGold,
                        modifier = Modifier.size(28.dp),
                    )
                }
                Text(
                    text = "Dragon Pay Locked",
                    style = MaterialTheme.typography.headlineMedium,
                    color = SilverWhite,
                )
                Text(
                    text = "Enter your 4-digit PIN to view OTP logs and gateway settings.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = WarmMist,
                )
                OutlinedTextField(
                    value = enteredPin,
                    onValueChange = { value ->
                        enteredPin = value.filter { it.isDigit() }.take(4)
                        showError = false
                    },
                    label = { Text("4-Digit PIN") },
                    visualTransformation = PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                    singleLine = true,
                    isError = showError,
                    supportingText = if (showError) {
                        { Text("Incorrect PIN. Try again.", color = BrightVermilion) }
                    } else null,
                    colors = relayTextFieldColors(),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("pin_unlock_input"),
                )
                Button(
                    onClick = {
                        if (!onUnlock(enteredPin)) {
                            showError = true
                            enteredPin = ""
                        }
                    },
                    enabled = enteredPin.length == 4,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = ImperialCrimson,
                        contentColor = SilverWhite,
                    ),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .testTag("pin_unlock_button"),
                ) {
                    Text("UNLOCK", style = MaterialTheme.typography.labelLarge)
                }
            }
        }
    }
}
