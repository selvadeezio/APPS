package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

enum class ThemeMode(val label: String) {
    SYSTEM("System"),
    LIGHT("Light"),
    DARK("Dark")
}

enum class AccentTheme(
    val label: String,
    val lightPrimary: Color,
    val lightOnPrimary: Color,
    val lightAccent: Color,
    val darkPrimary: Color,
    val darkOnPrimary: Color,
    val swatchColor: Color
) {
    VOLT(
        label = "Volt",
        lightPrimary = ObsidianInk,
        lightOnPrimary = VoltLime,
        lightAccent = EmeraldAction,
        darkPrimary = VoltLime,
        darkOnPrimary = ObsidianInk,
        swatchColor = VoltLime
    ),
    EMERALD(
        label = "Emerald",
        lightPrimary = Color(0xFF064E3B),
        lightOnPrimary = Color(0xFFA7F3D0),
        lightAccent = Color(0xFF059669),
        darkPrimary = Color(0xFF34D399),
        darkOnPrimary = Color(0xFF052E16),
        swatchColor = Color(0xFF10B981)
    ),
    OCEAN(
        label = "Ocean",
        lightPrimary = Color(0xFF0C4A6E),
        lightOnPrimary = Color(0xFFBAE6FD),
        lightAccent = Color(0xFF0284C7),
        darkPrimary = Color(0xFF38BDF8),
        darkOnPrimary = Color(0xFF082F49),
        swatchColor = Color(0xFF0EA5E9)
    ),
    CORAL(
        label = "Coral",
        lightPrimary = Color(0xFF7C2D12),
        lightOnPrimary = Color(0xFFFED7AA),
        lightAccent = Color(0xFFEA580C),
        darkPrimary = Color(0xFFFF7A59),
        darkOnPrimary = Color(0xFF431407),
        swatchColor = Color(0xFFFF5D3A)
    ),
    BERRY(
        label = "Berry",
        lightPrimary = Color(0xFF4C1D95),
        lightOnPrimary = Color(0xFFDDD6FE),
        lightAccent = Color(0xFF7C3AED),
        darkPrimary = Color(0xFFA78BFA),
        darkOnPrimary = Color(0xFF2E1065),
        swatchColor = Color(0xFF8B5CF6)
    )
}

enum class BackgroundPreset(val label: String) {
    NONE("Clean"),
    GRADIENT_MINT("Mint Glow"),
    GRADIENT_SUNSET("Warm Dusk"),
    GRADIENT_MIDNIGHT("Deep Slate"),
    WORKOUT("Studio"),
    HOME("Home Mat"),
    GYM("Gym Iron"),
    DIET("Fresh Bowl"),
    CUSTOM("My Photo")
}

private val LightColorScheme = lightColorScheme(
    primary = ObsidianInk,
    onPrimary = VoltLime,
    primaryContainer = SageSurfaceVariant,
    onPrimaryContainer = ObsidianInk,
    secondary = CoralBurn,
    onSecondary = Color.White,
    secondaryContainer = CoralTint,
    onSecondaryContainer = Color(0xFF6B1A09),
    tertiary = EmeraldAction,
    onTertiary = Color.White,
    tertiaryContainer = EmeraldTint,
    onTertiaryContainer = Color(0xFF063D25),
    background = ChalkBackground,
    onBackground = StrongText,
    surface = PureWhiteCard,
    onSurface = StrongText,
    surfaceVariant = SageSurfaceVariant,
    onSurfaceVariant = MutedText,
    outline = SubtleOutline,
    outlineVariant = Color(0xFFEAECE7)
)

private val DarkColorScheme = darkColorScheme(
    primary = VoltLime,
    onPrimary = ObsidianInk,
    primaryContainer = CharcoalElevated,
    onPrimaryContainer = VoltLime,
    secondary = Color(0xFFFF7252),
    onSecondary = ObsidianInk,
    secondaryContainer = Color(0xFF3E1B13),
    onSecondaryContainer = Color(0xFFFFC1B3),
    tertiary = Color(0xFF42D392),
    onTertiary = ObsidianInk,
    tertiaryContainer = Color(0xFF103425),
    onTertiaryContainer = Color(0xFF9BF2CA),
    background = MidnightCanvas,
    onBackground = DarkTextPrimary,
    surface = DarkCard,
    onSurface = DarkTextPrimary,
    surfaceVariant = DarkVariant,
    onSurfaceVariant = DarkTextMuted,
    outline = DarkOutline,
    outlineVariant = Color(0xFF232A32)
)

val FormPulseShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun FormPulseTheme(
    themeMode: ThemeMode = ThemeMode.SYSTEM,
    accentTheme: AccentTheme = AccentTheme.VOLT,
    content: @Composable () -> Unit
) {
    val useDark = when (themeMode) {
        ThemeMode.SYSTEM -> isSystemInDarkTheme()
        ThemeMode.LIGHT -> false
        ThemeMode.DARK -> true
    }
    val baseScheme = if (useDark) DarkColorScheme else LightColorScheme
    val colorScheme = if (useDark) {
        baseScheme.copy(
            primary = accentTheme.darkPrimary,
            onPrimary = accentTheme.darkOnPrimary,
            onPrimaryContainer = accentTheme.darkPrimary,
            tertiary = accentTheme.swatchColor.copy(alpha = 0.92f)
        )
    } else {
        baseScheme.copy(
            primary = accentTheme.lightPrimary,
            onPrimary = accentTheme.lightOnPrimary,
            onPrimaryContainer = accentTheme.lightPrimary,
            tertiary = accentTheme.lightAccent
        )
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = FormPulseTypography,
        shapes = FormPulseShapes,
        content = content
    )
}
