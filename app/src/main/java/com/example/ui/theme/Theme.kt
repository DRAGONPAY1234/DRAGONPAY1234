package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val DragonPayDarkColorScheme = darkColorScheme(
    primary = ImperialCrimson,
    onPrimary = SilverWhite,
    primaryContainer = LacquerElevated,
    onPrimaryContainer = SilverWhite,
    secondary = MoltenGold,
    onSecondary = ObsidianVoid,
    secondaryContainer = LacquerSurface,
    onSecondaryContainer = WarmMist,
    tertiary = JadeActive,
    onTertiary = ObsidianVoid,
    background = ObsidianVoid,
    onBackground = SilverWhite,
    surface = EmberBlack,
    onSurface = SilverWhite,
    surfaceVariant = LacquerSurface,
    onSurfaceVariant = WarmMist,
    outline = CrimsonBorder,
    outlineVariant = GoldBorder,
    error = BrightVermilion,
    onError = SilverWhite,
)

private val DragonPayShapes = Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(30.dp),
)

@Composable
fun SmsRelayTheme(
    content: @Composable () -> Unit,
) {
    MaterialTheme(
        colorScheme = DragonPayDarkColorScheme,
        typography = SmsRelayTypography,
        shapes = DragonPayShapes,
        content = content,
    )
}
