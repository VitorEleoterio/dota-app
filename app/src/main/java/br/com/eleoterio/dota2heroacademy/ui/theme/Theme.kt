package br.com.eleoterio.dota2heroacademy.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable

private val DotaDarkColorScheme = darkColorScheme(
    primary = DotaCrimson,
    onPrimary = DotaTextPrimary,
    primaryContainer = DotaCrimsonDark,
    onPrimaryContainer = DotaTextPrimary,
    secondary = DotaGold,
    onSecondary = DotaObsidian,
    secondaryContainer = DotaSurfaceVariant,
    onSecondaryContainer = DotaGoldSoft,
    background = DotaObsidian,
    onBackground = DotaTextPrimary,
    surface = DotaSurface,
    onSurface = DotaTextPrimary,
    surfaceVariant = DotaSurfaceVariant,
    onSurfaceVariant = DotaTextSecondary,
    outline = DotaOutline,
    error = DotaError,
    onError = DotaObsidian
)

@Composable
fun DotaHeroAcademyTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = DotaDarkColorScheme,
        typography = DotaTypography,
        content = content
    )
}
