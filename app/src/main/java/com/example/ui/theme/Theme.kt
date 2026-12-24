package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp

private val PelleNoLightColorScheme = lightColorScheme(
    primary = JadePrimary,
    onPrimary = JadeOnPrimary,
    primaryContainer = JadePrimaryContainer,
    onPrimaryContainer = JadeOnPrimaryContainer,
    secondary = SageSecondary,
    onSecondary = SageOnSecondary,
    secondaryContainer = SageSecondaryContainer,
    onSecondaryContainer = SageOnSecondaryContainer,
    tertiary = AmberTertiary,
    onTertiary = AmberOnTertiary,
    tertiaryContainer = AmberTertiaryContainer,
    onTertiaryContainer = AmberOnTertiaryContainer,
    error = SoftCoralError,
    onError = SoftCoralOnError,
    errorContainer = SoftCoralContainer,
    onErrorContainer = SoftCoralOnErrorContainer,
    background = MarbleBackground,
    onBackground = CharcoalInk,
    surface = PureSurface,
    onSurface = CharcoalInk,
    surfaceVariant = SurfaceContainer,
    onSurfaceVariant = MutedSlateText,
    outline = SubtleOutline,
    outlineVariant = HairlineOutline,
    surfaceContainerLowest = PureSurface,
    surfaceContainerLow = SurfaceContainerLow,
    surfaceContainer = SurfaceContainer,
    surfaceContainerHigh = SurfaceContainerHigh,
    surfaceContainerHighest = SurfaceContainerHighest
)

val PelleNoShapes = Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun PelleNoTheme(
    content: @Composable () -> Unit
) {
    // Always enforce Persian Right-to-Left layout and the requested calm jade light palette.
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        MaterialTheme(
            colorScheme = PelleNoLightColorScheme,
            typography = PelleNoTypography,
            shapes = PelleNoShapes,
            content = content
        )
    }
}
