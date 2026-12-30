package ir.negar.donyayeminoo_khordsalan.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val LightColorScheme = lightColorScheme(
    primary = RahaTeal,
    onPrimary = Color.White,
    primaryContainer = RahaTealLight,
    onPrimaryContainer = EspressoInk,
    secondary = MinoGold,
    onSecondary = EspressoInk,
    secondaryContainer = MinoGoldLight,
    onSecondaryContainer = EspressoInk,
    tertiary = MilaRose,
    onTertiary = Color.White,
    tertiaryContainer = MilaRoseLight,
    onTertiaryContainer = EspressoInk,
    background = WarmCream,
    onBackground = EspressoInk,
    surface = WarmCream,
    onSurface = EspressoInk,
    surfaceVariant = SoftLinen,
    onSurfaceVariant = WarmSlate,
    surfaceContainerLow = SoftLinen,
    surfaceContainer = SoftLinen,
    surfaceContainerHigh = WarmSurfaceHigh,
    outline = WarmOutline,
    outlineVariant = WarmOutline,
    error = CoralGentle,
    onError = Color.White,
    errorContainer = CoralGentleLight,
    onErrorContainer = EspressoInk,
)
private val DarkColorScheme = darkColorScheme(
    primary = Color(0xFF69C5BD),
    onPrimary = EspressoInk,
    primaryContainer = Color(0xFF1D4F4B),
    onPrimaryContainer = DarkInk,
    secondary = Color(0xFFF6C65B),
    onSecondary = EspressoInk,
    secondaryContainer = Color(0xFF564011),
    onSecondaryContainer = DarkInk,
    tertiary = Color(0xFFF09EB7),
    onTertiary = EspressoInk,
    tertiaryContainer = Color(0xFF5E2B3E),
    onTertiaryContainer = DarkInk,
    background = DarkBg,
    onBackground = DarkInk,
    surface = DarkSurface,
    onSurface = DarkInk,
    surfaceVariant = DarkSurfaceHigh,
    onSurfaceVariant = DarkSubInk,
    surfaceContainerLow = DarkSurface,
    surfaceContainer = DarkSurface,
    surfaceContainerHigh = DarkSurfaceHigh,
    outline = Color(0xFF4F4238),
    outlineVariant = Color(0xFF42372F),
    error = Color(0xFFF09B85),
    onError = EspressoInk,
)

private val PlayfulShapes = Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(30.dp),
)

@Composable
fun NewtestTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    // Dynamic color is available on Android 12+
    dynamicColor: Boolean = true,
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme


    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        shapes = PlayfulShapes,
        content = content,
    )
}