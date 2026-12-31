package com.example.ui.theme

import android.app.Activity
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat

enum class AccentOption(
    val id: String,
    val label: String,
    val primary: Color,
    val light: Color,
    val dark: Color,
    val dim: Color,
) {
    GOLD("gold", "Champagne Gold", ChampagneGold, ChampagneGoldLight, ChampagneGoldDark, ChampagneGoldDim),
    PLATINUM("platinum", "Platinum", PlatinumAccent, Color(0xFFF4F4F5), PlatinumDark, PlatinumDim),
    EMERALD("emerald", "Emerald", EmeraldAccent, Color(0xFF86EFAC), EmeraldDark, EmeraldDim);

    companion object {
        fun fromId(id: String): AccentOption = entries.firstOrNull { it.id == id } ?: GOLD
    }
}

data class AuraAccentTokens(
    val accent: Color = ChampagneGold,
    val accentLight: Color = ChampagneGoldLight,
    val accentDark: Color = ChampagneGoldDark,
    val accentDim: Color = ChampagneGoldDim,
    val borderGlow: Color = Color(0x38E8C07A),
)

val LocalAuraAccent = staticCompositionLocalOf { AuraAccentTokens() }

val AuraShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(20.dp),
    extraLarge = RoundedCornerShape(28.dp),
)

@Composable
fun AuraPrimeTheme(
    accentOption: AccentOption = AccentOption.GOLD,
    content: @Composable () -> Unit,
) {
    val tokens = AuraAccentTokens(
        accent = accentOption.primary,
        accentLight = accentOption.light,
        accentDark = accentOption.dark,
        accentDim = accentOption.dim,
        borderGlow = accentOption.primary.copy(alpha = 0.28f),
    )

    val colorScheme = darkColorScheme(
        primary = accentOption.primary,
        onPrimary = TextOnAccent,
        primaryContainer = accentOption.dim,
        onPrimaryContainer = accentOption.light,
        secondary = StatusMint,
        onSecondary = TextOnAccent,
        secondaryContainer = StatusMintDim,
        onSecondaryContainer = StatusMint,
        tertiary = StatusAmber,
        onTertiary = TextOnAccent,
        tertiaryContainer = StatusAmberDim,
        onTertiaryContainer = StatusAmber,
        background = ObsidianBase,
        onBackground = TextPrimary,
        surface = ObsidianCard,
        onSurface = TextPrimary,
        surfaceVariant = ObsidianElevated,
        onSurfaceVariant = TextSecondary,
        surfaceContainerLowest = ObsidianBase,
        surfaceContainerLow = Color(0xFF0E0E11),
        surfaceContainer = ObsidianCard,
        surfaceContainerHigh = ObsidianElevated,
        surfaceContainerHighest = Color(0xFF1D1D23),
        outline = ObsidianBorder,
        outlineVariant = ObsidianDivider,
        error = StatusRose,
        onError = TextOnAccent,
        errorContainer = StatusRoseDim,
        onErrorContainer = StatusRose,
    )

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window
            if (window != null) {
                val controller = WindowCompat.getInsetsController(window, view)
                controller.isAppearanceLightStatusBars = false
                controller.isAppearanceLightNavigationBars = false
            }
        }
    }

    CompositionLocalProvider(LocalAuraAccent provides tokens) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = AppTypography,
            shapes = AuraShapes,
            content = content,
        )
    }
}
