package io.github.tibelleck.meusestudos.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

/** Paleta de quadro de horários: branco, preto e vermelho sinal. */
val SignalRed = Color(0xFFE4002B)
private val Ink = Color(0xFF111111)
private val Paper = Color(0xFFFFFFFF)
private val Night = Color(0xFF0E0E0E)
private val NightInk = Color(0xFFF2F2F2)

private val LightColors = lightColorScheme(
    primary = SignalRed,
    onPrimary = Color.White,
    secondary = Ink,
    onSecondary = Color.White,
    background = Paper,
    onBackground = Ink,
    surface = Paper,
    onSurface = Ink,
    surfaceVariant = Color(0xFFF2F2F2),
    onSurfaceVariant = Color(0xFF5E5E5E),
    surfaceContainer = Color(0xFFF5F5F5),
    outline = Ink,
    outlineVariant = Color(0xFFE0E0E0),
    inverseSurface = Ink,
    inverseOnSurface = Color.White,
)

private val DarkColors = darkColorScheme(
    primary = SignalRed,
    onPrimary = Color.White,
    secondary = NightInk,
    onSecondary = Night,
    background = Night,
    onBackground = NightInk,
    surface = Night,
    onSurface = NightInk,
    surfaceVariant = Color(0xFF1C1C1C),
    onSurfaceVariant = Color(0xFFA0A0A0),
    surfaceContainer = Color(0xFF161616),
    outline = NightInk,
    outlineVariant = Color(0xFF2A2A2A),
    inverseSurface = NightInk,
    inverseOnSurface = Ink,
)

@Composable
fun MeusEstudosTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = if (isSystemInDarkTheme()) DarkColors else LightColors,
        content = content,
    )
}
