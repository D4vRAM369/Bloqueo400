package io.github.d4vram369.bloqueo400.ui

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

// Fixed brand colours: the app always matches its icon, whatever the wallpaper.
private val Light = lightColorScheme(
    primary = Color(0xFF064050), onPrimary = Color.White,
    primaryContainer = Color(0xFFB6EBF9), onPrimaryContainer = Color(0xFF001F26),
    secondaryContainer = Color(0xFFCDE7EE), onSecondaryContainer = Color(0xFF051F25),
    background = Color(0xFFF6FAFB), onBackground = Color(0xFF171D1E),
    surface = Color(0xFFF6FAFB), onSurface = Color(0xFF171D1E),
    surfaceVariant = Color(0xFFDBE4E6), onSurfaceVariant = Color(0xFF3F484A),
    surfaceContainerLowest = Color.White, surfaceContainerLow = Color(0xFFEEF5F6),
    surfaceContainer = Color(0xFFEAF1F2), surfaceContainerHigh = Color(0xFFE5ECED),
    surfaceContainerHighest = Color(0xFFDFE6E8),
    outline = Color(0xFF6F797A), outlineVariant = Color(0xFFDBE4E6),
    error = Color(0xFFBA1A1A), onError = Color.White,
    errorContainer = Color(0xFFFFDAD6), onErrorContainer = Color(0xFF410002),
)

private val Dark = darkColorScheme(
    primary = Color(0xFF82D3E6), onPrimary = Color(0xFF003640),
    primaryContainer = Color(0xFF004F5F), onPrimaryContainer = Color(0xFFB6EBF9),
    secondaryContainer = Color(0xFF334A51), onSecondaryContainer = Color(0xFFCDE7EE),
    background = Color(0xFF0F1415), onBackground = Color(0xFFDEE3E5),
    surface = Color(0xFF0F1415), onSurface = Color(0xFFDEE3E5),
    surfaceVariant = Color(0xFF3F484A), onSurfaceVariant = Color(0xFFBFC8CA),
    surfaceContainerLowest = Color(0xFF1B2122), surfaceContainerLow = Color(0xFF171D1E),
    surfaceContainer = Color(0xFF1B2122), surfaceContainerHigh = Color(0xFF252B2D),
    surfaceContainerHighest = Color(0xFF303638),
    outline = Color(0xFF899294), outlineVariant = Color(0xFF3F484A),
    error = Color(0xFFFFB4AB), onError = Color(0xFF690005),
    errorContainer = Color(0xFF93000A), onErrorContainer = Color(0xFFFFDAD6),
)

@Composable
fun Bloqueo400Theme(dark: Boolean, content: @Composable () -> Unit) =
    MaterialTheme(colorScheme = if (dark) Dark else Light, content = content)

/** Amber always means "time". */
val TimeAmber = Color(0xFFFFB454)
val OnTimeAmber = Color(0xFF2B1700)

@Composable
fun timeText(): Color = if (MaterialTheme.colorScheme.surface.red < .5f) TimeAmber else Color(0xFF7A4A00)
