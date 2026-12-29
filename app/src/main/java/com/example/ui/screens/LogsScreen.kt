package com.example.ui.screens

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.DeleteSweep
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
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
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.local.ForwardedMessageEntity
import com.example.domain.DeliveryStatus
import com.example.domain.ElapsedTimeFormatter
import com.example.ui.LogFilterChip
import com.example.ui.RelayUiState
import com.example.ui.RelayViewModel
import com.example.ui.components.DragonLacquerCard
import com.example.ui.components.relayTextFieldColors
import com.example.ui.theme.AntiqueGold
import com.example.ui.theme.AshRose
import com.example.ui.theme.BrightVermilion
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.CrimsonBorder
import com.example.ui.theme.DeepRuby
import com.example.ui.theme.EmberBlack
import com.example.ui.theme.GoldBorder
import com.example.ui.theme.ImperialCrimson
import com.example.ui.theme.JadeActive
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.MoltenGold
import com.example.ui.theme.SilverWhite
import com.example.ui.theme.WarmMist

@Composable
fun LogsScreen(
    uiState: RelayUiState,
    viewModel: RelayViewModel,
    onOtpCopied: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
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
                Column {
                    Text(
                        text = "MESSAGE INBOX",
                        style = MaterialTheme.typography.headlineMedium,
                        color = SilverWhite,
                    )
                    Text(
                        text = "${uiState.allMessages.size} captured SMS & OTP slips",
                        style = MaterialTheme.typography.bodyMedium,
                        color = WarmMist,
                    )
                }
                if (uiState.allMessages.isNotEmpty()) {
                    TextButton(
                        onClick = viewModel::clearLogs,
                        modifier = Modifier.testTag("clear_logs_button"),
                    ) {
                        Icon(
                            imageVector = Icons.Default.DeleteSweep,
                            contentDescription = "Clear history",
                            tint = BrightVermilion,
                            modifier = Modifier.size(18.dp),
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Clear", color = BrightVermilion)
                    }
                }
            }

            OutlinedTextField(
                value = uiState.searchQuery,
                onValueChange = viewModel::setSearchQuery,
                placeholder = { Text("Search OTP, sender, or message...") },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Default.Search,
                        contentDescription = "Search logs",
                        tint = MoltenGold,
                    )
                },
                singleLine = true,
                shape = RoundedCornerShape(50),
                colors = relayTextFieldColors(),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("logs_search_input"),
            )

            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(LogFilterChip.entries) { chip ->
                    val selected = uiState.logFilter == chip
                    FilterChip(
                        selected = selected,
                        onClick = { viewModel.setLogFilter(chip) },
                        label = { Text(chip.label) },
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
                        modifier = Modifier.testTag("log_filter_${chip.name.lowercase()}"),
                    )
                }
            }

            if (uiState.filteredMessages.isEmpty()) {
                val pulse = rememberInfiniteTransition(label = "empty_inbox_pulse")
                val scale by pulse.animateFloat(
                    initialValue = 0.96f,
                    targetValue = 1.04f,
                    animationSpec = infiniteRepeatable(tween(1800), RepeatMode.Reverse),
                    label = "emblem_scale",
                )
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    contentAlignment = Alignment.Center,
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier.padding(24.dp),
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.dragon_pay_emblem),
                            contentDescription = null,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .size(78.dp)
                                .scale(scale)
                                .alpha(0.75f)
                                .clip(CircleShape)
                                .border(1.5.dp, GoldBorder, CircleShape),
                        )
                        Text(
                            text = if (uiState.allMessages.isEmpty()) "Inbox Ready" else "No Matches Found",
                            style = MaterialTheme.typography.titleLarge,
                            color = SilverWhite,
                        )
                        Text(
                            text = if (uiState.allMessages.isEmpty()) {
                                "Tap Start on the main screen or send a Test OTP to see live delivery slips here."
                            } else {
                                "Try another filter chip or clear your search text."
                            },
                            style = MaterialTheme.typography.bodyMedium,
                            color = WarmMist,
                            textAlign = TextAlign.Center,
                        )
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier.weight(1f),
                    contentPadding = PaddingValues(bottom = 24.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    items(uiState.filteredMessages, key = { it.id }) { item ->
                        DragonTransactionSlip(
                            item = item,
                            onOtpCopied = onOtpCopied,
                            onRetry = { viewModel.retryMessage(item.id) },
                            onDelete = { viewModel.deleteMessage(item.id) },
                            modifier = Modifier.animateItem(),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun DragonTransactionSlip(
    item: ForwardedMessageEntity,
    onOtpCopied: (String) -> Unit,
    onRetry: () -> Unit,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val clipboard = LocalClipboardManager.current
    val statusColor = when (item.deliveryStatus) {
        DeliveryStatus.FORWARDED -> JadeActive
        DeliveryStatus.FAILED -> BrightVermilion
        DeliveryStatus.FILTERED -> AshRose
    }

    DragonLacquerCard(
        modifier = modifier,
        goldTrim = !item.extractedOtp.isNullOrBlank(),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = item.sender,
                    style = MaterialTheme.typography.titleMedium,
                    color = SilverWhite,
                )
                Text(
                    text = "${ElapsedTimeFormatter.formatDateTime(item.receivedAtMillis)} • ${item.simNumber}",
                    style = MaterialTheme.typography.labelSmall,
                    color = AshRose,
                )
            }
            Surface(
                shape = RoundedCornerShape(50),
                color = statusColor.copy(alpha = 0.14f),
                border = BorderStroke(1.dp, statusColor.copy(alpha = 0.5f)),
            ) {
                Text(
                    text = item.deliveryStatus.label,
                    style = MaterialTheme.typography.labelSmall,
                    color = statusColor,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                )
            }
        }

        if (!item.extractedOtp.isNullOrBlank()) {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .clickable {
                        clipboard.setText(AnnotatedString(item.extractedOtp))
                        onOtpCopied(item.extractedOtp)
                    }
                    .testTag("copy_otp_${item.id}"),
                shape = RoundedCornerShape(14.dp),
                color = Color.Transparent,
                border = BorderStroke(1.dp, MoltenGold.copy(alpha = 0.65f)),
            ) {
                Row(
                    modifier = Modifier
                        .background(
                            Brush.horizontalGradient(
                                listOf(DeepRuby.copy(alpha = 0.72f), EmberBlack.copy(alpha = 0.90f)),
                            ),
                        )
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Column {
                        Text(
                            text = "VERIFICATION CODE",
                            style = MaterialTheme.typography.labelSmall,
                            color = MoltenGold.copy(alpha = 0.85f),
                        )
                        Text(
                            text = item.extractedOtp,
                            fontFamily = JetBrainsMonoFontFamily,
                            fontWeight = FontWeight.Bold,
                            style = MaterialTheme.typography.titleLarge,
                            color = ChampagneGold,
                        )
                    }
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Default.ContentCopy,
                            contentDescription = "Copy OTP",
                            tint = MoltenGold,
                            modifier = Modifier.size(16.dp),
                        )
                        Text("Copy", style = MaterialTheme.typography.labelSmall, color = MoltenGold)
                    }
                }
            }
        }

        Text(
            text = item.body,
            style = MaterialTheme.typography.bodyMedium,
            color = WarmMist,
        )

        if (!item.errorDetail.isNullOrBlank()) {
            Text(
                text = item.errorDetail,
                style = MaterialTheme.typography.labelSmall,
                color = if (item.deliveryStatus == DeliveryStatus.FILTERED) AshRose else BrightVermilion,
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (item.telegramDelivered) {
                Surface(
                    shape = RoundedCornerShape(50),
                    color = EmberBlack.copy(alpha = 0.85f),
                    border = BorderStroke(1.dp, AntiqueGold.copy(alpha = 0.45f)),
                ) {
                    Text(
                        text = "Telegram ✓",
                        style = MaterialTheme.typography.labelSmall,
                        color = ChampagneGold,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                    )
                }
            } else {
                Spacer(modifier = Modifier.width(1.dp))
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                if (item.deliveryStatus == DeliveryStatus.FAILED) {
                    OutlinedButton(
                        onClick = onRetry,
                        border = BorderStroke(1.dp, ImperialCrimson),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .height(48.dp)
                            .testTag("retry_message_${item.id}"),
                    ) {
                        Icon(
                            imageVector = Icons.Default.Refresh,
                            contentDescription = "Retry",
                            tint = MoltenGold,
                            modifier = Modifier.size(16.dp),
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Retry", color = ChampagneGold)
                    }
                    Spacer(modifier = Modifier.width(4.dp))
                }
                IconButton(
                    onClick = onDelete,
                    modifier = Modifier.testTag("delete_message_${item.id}"),
                ) {
                    Icon(
                        imageVector = Icons.Default.DeleteOutline,
                        contentDescription = "Delete log entry",
                        tint = AshRose,
                    )
                }
            }
        }
    }
}
