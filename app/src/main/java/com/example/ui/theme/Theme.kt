package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val NamanLightColorScheme = lightColorScheme(
    primary = KumkumMaroon,
    onPrimary = CreamOnDark,
    primaryContainer = RoyalVelvetMaroon,
    onPrimaryContainer = ChampagneGold,
    secondary = SacredSaffron,
    onSecondary = WarmIvory,
    secondaryContainer = SaffronSoft,
    onSecondaryContainer = DeepTempleMaroon,
    tertiary = AntiqueGoldDeep,
    onTertiary = WarmIvory,
    tertiaryContainer = ParchedSand,
    onTertiaryContainer = TempleStoneText,
    background = SandalwoodCream,
    onBackground = TempleStoneText,
    surface = WarmIvory,
    onSurface = TempleStoneText,
    surfaceVariant = LotusBlush,
    onSurfaceVariant = TempleMutedText,
    outline = AntiqueGold,
    outlineVariant = GoldHairline,
    error = SacredCrimson,
    onError = WarmIvory,
)

private val NamanDarkColorScheme = darkColorScheme(
    primary = ChampagneGold,
    onPrimary = DeepTempleMaroon,
    primaryContainer = RoyalVelvetMaroon,
    onPrimaryContainer = ChampagneGold,
    secondary = SaffronBright,
    onSecondary = DeepTempleMaroon,
    secondaryContainer = MaroonCardDark,
    onSecondaryContainer = SaffronSoft,
    tertiary = AntiqueGold,
    onTertiary = DeepTempleMaroon,
    background = DeepTempleMaroon,
    onBackground = CreamOnDark,
    surface = MaroonSurfaceDark,
    onSurface = CreamOnDark,
    surfaceVariant = MaroonCardDark,
    onSurfaceVariant = CreamMutedOnDark,
    outline = AntiqueGold,
    outlineVariant = GoldHairline,
    error = SacredCrimson,
    onError = WarmIvory,
)

val NamanShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp),
)

@Composable
fun NamanMusicTheme(
    darkTheme: Boolean = false,
    content: @Composable () -> Unit,
) {
    val colorScheme = if (darkTheme) NamanDarkColorScheme else NamanLightColorScheme
    MaterialTheme(
        colorScheme = colorScheme,
        typography = NamanTypography,
        shapes = NamanShapes,
        content = content,
    )
}
