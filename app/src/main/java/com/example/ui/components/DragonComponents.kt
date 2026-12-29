package com.example.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Contactless
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PowerSettingsNew
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.AntiqueGold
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
import com.example.ui.theme.LacquerSurface
import com.example.ui.theme.MoltenGold
import com.example.ui.theme.ObsidianVoid
import com.example.ui.theme.SilverWhite
import com.example.ui.theme.WarmMist
import kotlin.math.PI
import kotlin.math.sin

private data class SilkSpark(
    val xFraction: Float,
    val phaseOffset: Float,
    val radiusDp: Float,
    val speed: Float,
    val isGold: Boolean,
)

private val silkSparks = listOf(
    SilkSpark(0.10f, 0.08f, 2.0f, 0.9f, true),
    SilkSpark(0.27f, 0.45f, 1.5f, 0.75f, false),
    SilkSpark(0.49f, 0.71f, 2.2f, 1.05f, true),
    SilkSpark(0.72f, 0.19f, 1.6f, 0.85f, false),
    SilkSpark(0.88f, 0.57f, 2.1f, 1.0f, true),
    SilkSpark(0.61f, 0.84f, 1.3f, 1.15f, true),
)

/**
 * Dragon Pay diagonal brushed-carbon silk background with subtle crimson halo & drifting gold embers.
 */
@Composable
fun DragonTextureBackground(
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit,
) {
    val transition = rememberInfiniteTransition(label = "dragon_carbon_bg")
    val driftPhase by transition.animateFloat(
        initialValue = 0f,
        targetValue = (2f * PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 15_000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "drift_phase",
    )
    val sparkProgress by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 16_000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "spark_progress",
    )

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(ObsidianVoid),
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height

            // Top warm spotlight behind the metal card
            drawRect(
                brush = Brush.radialGradient(
                    colors = listOf(DeepRuby.copy(alpha = 0.55f), Color.Transparent),
                    center = Offset(w * 0.5f, h * 0.16f),
                    radius = w * 0.95f,
                ),
            )
            // Subtle bottom-right antique gold ambient wash
            drawRect(
                brush = Brush.radialGradient(
                    colors = listOf(AntiqueGold.copy(alpha = 0.10f), Color.Transparent),
                    center = Offset(w * 0.95f, h * 0.92f),
                    radius = w * 0.7f,
                ),
            )

            // Diagonal brushed-carbon micro-stripes for a matte fintech texture
            val step = 18.dp.toPx()
            val lineColor = Color(0xFF3A1318).copy(alpha = 0.18f)
            var offset = -h
            while (offset < w + h) {
                drawLine(
                    color = lineColor,
                    start = Offset(offset, 0f),
                    end = Offset(offset - h * 0.65f, h),
                    strokeWidth = 0.9.dp.toPx(),
                )
                offset += step
            }

            // Sweeping crimson-gold silk arc ribbon mid-screen
            val ribbon = Path()
            val baseY = h * 0.34f
            ribbon.moveTo(0f, baseY)
            val segments = 32
            for (i in 0..segments) {
                val t = i.toFloat() / segments
                val py = baseY + sin(t * 2f * PI + driftPhase).toFloat() * 18.dp.toPx()
                ribbon.lineTo(t * w, py)
            }
            drawPath(
                path = ribbon,
                brush = Brush.horizontalGradient(
                    listOf(
                        Color.Transparent,
                        ImperialCrimson.copy(alpha = 0.25f),
                        MoltenGold.copy(alpha = 0.28f),
                        Color.Transparent,
                    ),
                ),
                style = Stroke(width = 1.4.dp.toPx(), cap = StrokeCap.Round),
            )

            // Floating gold/crimson sparks
            silkSparks.forEach { s ->
                val cycle = (sparkProgress * s.speed + s.phaseOffset) % 1f
                val py = h * (1.02f - cycle * 1.06f)
                val px = w * s.xFraction + sin(cycle * 3f * PI + s.phaseOffset * 8f).toFloat() * 10.dp.toPx()
                val alpha = sin(cycle * PI).toFloat().coerceIn(0f, 1f) * 0.48f
                drawCircle(
                    color = (if (s.isGold) ChampagneGold else BrightVermilion).copy(alpha = alpha),
                    radius = s.radiusDp.dp.toPx(),
                    center = Offset(px, py),
                )
            }
        }
        content()
    }
}

/**
 * Iconic virtual Dragon Pay Black-Gold Metal Card inspired directly by the EMV chip
 * & contactless card clutched by the dragon in the user's logo.
 */
@Composable
fun DragonMetalCard(
    isActive: Boolean,
    isRevoked: Boolean,
    simDisplay: String,
    simLabel: String,
    uptimeText: String,
    sentCount: Int,
    onCardTap: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.97f else 1f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
        label = "metal_card_press",
    )

    val statusColor by animateColorAsState(
        targetValue = when {
            isRevoked -> BrightVermilion
            isActive -> JadeActive
            else -> MoltenGold
        },
        animationSpec = tween(320),
        label = "metal_card_status",
    )

    val borderBrush = Brush.linearGradient(
        colors = when {
            isRevoked -> listOf(BrightVermilion, CrimsonBorder, BrightVermilion.copy(alpha = 0.4f))
            isActive -> listOf(JadeActive.copy(alpha = 0.85f), ChampagneGold, JadeActive.copy(alpha = 0.5f))
            else -> listOf(ChampagneGold.copy(alpha = 0.8f), ImperialCrimson.copy(alpha = 0.7f), AntiqueGold)
        },
    )

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .scale(scale)
            .clip(RoundedCornerShape(26.dp))
            .clickable(
                enabled = !isRevoked,
                interactionSource = interactionSource,
                indication = null,
                onClick = onCardTap,
            ),
        shape = RoundedCornerShape(26.dp),
        color = Color.Transparent,
        border = BorderStroke(1.3.dp, borderBrush),
        shadowElevation = 18.dp,
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(198.dp)
                .background(
                    Brush.linearGradient(
                        colors = listOf(
                            Color(0xFF1F090D),
                            Color(0xFF0D0406),
                            Color(0xFF280B10),
                        ),
                    ),
                ),
        ) {
            // Subtle curved gold swoosh arc inside the card
            Canvas(modifier = Modifier.fillMaxSize()) {
                val w = size.width
                val h = size.height
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            (if (isActive) JadeActive else ImperialCrimson).copy(alpha = 0.24f),
                            Color.Transparent,
                        ),
                        center = Offset(w * 0.86f, h * 0.18f),
                        radius = w * 0.55f,
                    ),
                )
                val arc = Path().apply {
                    moveTo(-20f, h * 0.82f)
                    quadraticTo(w * 0.45f, h * 0.28f, w + 30f, h * 0.62f)
                }
                drawPath(
                    path = arc,
                    brush = Brush.horizontalGradient(
                        listOf(Color.Transparent, MoltenGold.copy(alpha = 0.25f), BrightVermilion.copy(alpha = 0.35f)),
                    ),
                    style = Stroke(width = 1.5.dp.toPx()),
                )
            }

            // Moving holographic sheen
            DragonSheenSweep()

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 20.dp, vertical = 18.dp),
                verticalArrangement = Arrangement.SpaceBetween,
            ) {
                // Top Row: Gold EMV chip + contactless + Live status pill
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        EmvGoldChip()
                        Icon(
                            imageVector = Icons.Default.Contactless,
                            contentDescription = "Wireless Gateway",
                            tint = ChampagneGold.copy(alpha = 0.8f),
                            modifier = Modifier.size(22.dp),
                        )
                    }

                    Surface(
                        shape = RoundedCornerShape(50),
                        color = ObsidianVoid.copy(alpha = 0.72f),
                        border = BorderStroke(1.dp, statusColor.copy(alpha = 0.6f)),
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(7.dp)
                                    .clip(CircleShape)
                                    .background(statusColor),
                            )
                            Text(
                                text = when {
                                    isRevoked -> "BLOCKED"
                                    isActive -> "LIVE • $uptimeText"
                                    else -> "STANDBY"
                                },
                                fontFamily = JetBrainsMonoFontFamily,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = statusColor,
                            )
                        }
                    }
                }

                // Middle: Giant forwarded counter
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = "TOTAL FORWARDED",
                        style = MaterialTheme.typography.labelSmall,
                        color = WarmMist.copy(alpha = 0.78f),
                        letterSpacing = 1.6.sp,
                    )
                    AnimatedContent(
                        targetState = sentCount,
                        transitionSpec = {
                            (slideInVertically { it / 2 } + fadeIn()) togetherWith
                                (slideOutVertically { -it / 2 } + fadeOut())
                        },
                        label = "card_sent_counter",
                    ) { value ->
                        Text(
                            text = value.toString().padStart(4, '0'),
                            fontFamily = JetBrainsMonoFontFamily,
                            fontSize = 36.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 4.sp,
                            color = ChampagneGold,
                        )
                    }
                }

                // Bottom: Active SIM line + Dragon Pay emblem label
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Bottom,
                ) {
                    Column {
                        Text(
                            text = simLabel.ifBlank { "PRIMARY LINE" }.uppercase(),
                            style = MaterialTheme.typography.labelSmall,
                            color = MoltenGold.copy(alpha = 0.85f),
                            letterSpacing = 1.1.sp,
                        )
                        Text(
                            text = simDisplay.ifBlank { "Tap SIM to link number" },
                            fontFamily = JetBrainsMonoFontFamily,
                            fontSize = 13.sp,
                            color = SilverWhite,
                        )
                    }
                    Text(
                        text = "DRAGON PAY",
                        fontFamily = CinzelFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp,
                        letterSpacing = 1.6.sp,
                        color = BrightVermilion,
                    )
                }
            }
        }
    }
}

@Composable
private fun EmvGoldChip(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier.size(width = 40.dp, height = 28.dp)) {
        drawRoundRect(
            brush = Brush.linearGradient(
                listOf(ChampagneGold, MoltenGold, AntiqueGold),
            ),
            cornerRadius = CornerRadius(6.dp.toPx(), 6.dp.toPx()),
        )
        val lineColor = Color(0xFF5A3B08).copy(alpha = 0.65f)
        val strokeW = 1.1.dp.toPx()
        drawLine(lineColor, Offset(size.width * 0.34f, 0f), Offset(size.width * 0.34f, size.height), strokeW)
        drawLine(lineColor, Offset(size.width * 0.66f, 0f), Offset(size.width * 0.66f, size.height), strokeW)
        drawLine(lineColor, Offset(0f, size.height * 0.5f), Offset(size.width * 0.34f, size.height * 0.5f), strokeW)
        drawLine(lineColor, Offset(size.width * 0.66f, size.height * 0.5f), Offset(size.width, size.height * 0.5f), strokeW)
        drawRoundRect(
            color = lineColor,
            topLeft = Offset(size.width * 0.34f, size.height * 0.28f),
            size = Size(size.width * 0.32f, size.height * 0.44f),
            cornerRadius = CornerRadius(2.dp.toPx(), 2.dp.toPx()),
            style = Stroke(strokeW),
        )
    }
}

/**
 * Circular quick-action button in the fintech horizontal action strip.
 */
@Composable
fun DragonQuickAction(
    label: String,
    icon: ImageVector,
    accent: Color,
    isLoading: Boolean = false,
    enabled: Boolean = true,
    testTag: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.90f else 1f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
        label = "quick_action_$label",
    )

    Column(
        modifier = modifier
            .scale(scale)
            .clip(RoundedCornerShape(16.dp))
            .clickable(
                enabled = enabled && !isLoading,
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick,
            )
            .padding(vertical = 4.dp)
            .testTag(testTag),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(7.dp),
    ) {
        Box(
            modifier = Modifier
                .size(54.dp)
                .clip(CircleShape)
                .background(
                    Brush.verticalGradient(
                        listOf(LacquerElevated, EmberBlack),
                    ),
                )
                .border(
                    width = 1.2.dp,
                    brush = Brush.linearGradient(
                        listOf(accent.copy(alpha = if (enabled) 0.8f else 0.25f), CrimsonBorder),
                    ),
                    shape = CircleShape,
                ),
            contentAlignment = Alignment.Center,
        ) {
            if (isLoading) {
                androidx.compose.material3.CircularProgressIndicator(
                    modifier = Modifier.size(20.dp),
                    strokeWidth = 2.dp,
                    color = accent,
                )
            } else {
                Icon(
                    imageVector = icon,
                    contentDescription = label,
                    tint = if (enabled) accent else WarmMist.copy(alpha = 0.4f),
                    modifier = Modifier.size(22.dp),
                )
            }
        }
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = if (enabled) SilverWhite else WarmMist.copy(alpha = 0.5f),
            maxLines = 1,
        )
    }
}

/**
 * Tall Bento Power Tile replacing the old stacked banner button.
 */
@Composable
fun DragonBentoPowerTile(
    isActive: Boolean,
    enabled: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.94f else 1f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
        label = "bento_power_scale",
    )

    val ringColor by animateColorAsState(
        targetValue = when {
            !enabled -> Color(0xFF422126)
            isActive -> JadeActive
            else -> ImperialCrimson
        },
        animationSpec = tween(300),
        label = "bento_power_color",
    )

    val infinite = rememberInfiniteTransition(label = "bento_power_pulse")
    val pulse by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(2000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "pulse",
    )

    Surface(
        modifier = modifier
            .scale(scale)
            .clip(RoundedCornerShape(24.dp))
            .clickable(
                enabled = enabled,
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick,
            )
            .testTag("toggle_relay_button"),
        shape = RoundedCornerShape(24.dp),
        color = Color.Transparent,
        border = BorderStroke(1.2.dp, ringColor.copy(alpha = 0.72f)),
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        if (isActive) {
                            listOf(Color(0xFF0A2E20), Color(0xFF061610))
                        } else {
                            listOf(Color(0xFF310B11), EmberBlack)
                        },
                    ),
                )
                .padding(14.dp),
        ) {
            Column(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.SpaceBetween,
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Box(
                    modifier = Modifier.size(64.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        if (isActive && enabled) {
                            val r = size.minDimension * (0.34f + 0.16f * pulse)
                            drawCircle(
                                color = ringColor.copy(alpha = (1f - pulse) * 0.65f),
                                radius = r,
                                style = Stroke(width = 2.dp.toPx()),
                            )
                        }
                    }
                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .clip(CircleShape)
                            .background(ringColor)
                            .border(1.5.dp, ChampagneGold.copy(alpha = 0.7f), CircleShape),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = if (isActive) Icons.Default.Pause else Icons.Default.PowerSettingsNew,
                            contentDescription = if (isActive) "Pause Dragon Pay" else "Start Dragon Pay",
                            tint = if (isActive) ObsidianVoid else SilverWhite,
                            modifier = Modifier.size(26.dp),
                        )
                    }
                }

                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = if (isActive) "TAP TO PAUSE" else "TAP TO START",
                        fontFamily = CinzelFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp,
                        letterSpacing = 1.sp,
                        color = if (isActive) JadeActive else ChampagneGold,
                    )
                    Text(
                        text = if (isActive) "Forwarding Live" else "Standby Mode",
                        style = MaterialTheme.typography.labelSmall,
                        color = WarmMist,
                    )
                }
            }
        }
    }
}

@Composable
fun DragonLacquerCard(
    modifier: Modifier = Modifier,
    goldTrim: Boolean = false,
    content: @Composable ColumnScope.() -> Unit,
) {
    val borderBrush = if (goldTrim) {
        Brush.linearGradient(
            colors = listOf(MoltenGold.copy(alpha = 0.72f), CrimsonBorder, AntiqueGold.copy(alpha = 0.5f)),
        )
    } else {
        Brush.linearGradient(
            colors = listOf(Color(0xFF5D1D26), CrimsonBorder, Color(0xFF2C0F14)),
        )
    }

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        color = Color.Transparent,
        border = BorderStroke(1.dp, borderBrush),
    ) {
        Box(
            modifier = Modifier.background(
                Brush.verticalGradient(
                    colors = listOf(
                        LacquerElevated.copy(alpha = 0.90f),
                        LacquerSurface.copy(alpha = 0.88f),
                    ),
                ),
            ),
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                content = content,
            )
        }
    }
}

@Composable
fun DragonSheenSweep(modifier: Modifier = Modifier) {
    val transition = rememberInfiniteTransition(label = "sheen")
    val progress by transition.animateFloat(
        initialValue = -0.6f,
        targetValue = 1.6f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 5200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "sheen_pos",
    )

    Canvas(modifier = modifier.fillMaxSize()) {
        val w = size.width
        val xStart = w * progress
        val band = w * 0.25f
        drawRect(
            brush = Brush.linearGradient(
                colors = listOf(
                    Color.Transparent,
                    ChampagneGold.copy(alpha = 0.14f),
                    Color.White.copy(alpha = 0.09f),
                    Color.Transparent,
                ),
                start = Offset(xStart - band, 0f),
                end = Offset(xStart + band, size.height),
            ),
        )
    }
}

@Composable
fun DragonMetricTile(
    label: String,
    value: Int,
    accent: Color,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(18.dp),
        color = EmberBlack.copy(alpha = 0.84f),
        border = BorderStroke(1.dp, accent.copy(alpha = 0.35f)),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .width(3.dp)
                        .height(22.dp)
                        .clip(RoundedCornerShape(50))
                        .background(accent),
                )
                Spacer(modifier = Modifier.width(10.dp))
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelSmall,
                    color = WarmMist,
                )
            }
            AnimatedContent(
                targetState = value,
                transitionSpec = {
                    (slideInVertically { it / 2 } + fadeIn()) togetherWith
                        (slideOutVertically { -it / 2 } + fadeOut())
                },
                label = "metric_$label",
            ) { count ->
                Text(
                    text = count.toString(),
                    fontFamily = JetBrainsMonoFontFamily,
                    style = MaterialTheme.typography.titleLarge,
                    color = accent,
                    fontWeight = FontWeight.Bold,
                )
            }
        }
    }
}

@Composable
fun DragonIconPillHeader(
    title: String,
    icon: ImageVector,
    accentColor: Color,
    trailing: (@Composable () -> Unit)? = null,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.weight(1f),
        ) {
            Box(
                modifier = Modifier
                    .size(32.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(accentColor.copy(alpha = 0.18f))
                    .border(1.dp, accentColor.copy(alpha = 0.45f), RoundedCornerShape(10.dp)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = title,
                    tint = accentColor,
                    modifier = Modifier.size(17.dp),
                )
            }
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = SilverWhite,
            )
        }
        if (trailing != null) trailing()
    }
}
