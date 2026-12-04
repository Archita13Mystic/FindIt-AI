
package com.findit.ai.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val DarkColorScheme = darkColorScheme(
    primary = Lavender,
    onPrimary = DeepCharcoal,

    secondary = SoftPink,
    onSecondary = DeepCharcoal,

    tertiary = LostCoral,
    onTertiary = DeepCharcoal,

    background = DarkBackground,
    onBackground = WarmCream,

    surface = DarkSurface,
    onSurface = WarmCream,

    surfaceVariant = DeepPlum,
    onSurfaceVariant = SecondaryText,

    error = LostCoral,
    onError = DeepCharcoal,

    outline = SecondaryText
)

private val LightColorScheme = lightColorScheme(
    primary = Lavender,
    onPrimary = DeepCharcoal,

    secondary = SoftPink,
    onSecondary = DeepCharcoal,

    tertiary = LostCoral,
    onTertiary = DeepCharcoal,

    background = LightBackground,
    onBackground = DarkPrimaryText,

    surface = LightSurface,
    onSurface = DarkPrimaryText,

    surfaceVariant = LightBackground,
    onSurfaceVariant = DeepPlum,

    error = LostCoral,
    onError = DeepCharcoal,

    outline = DeepPlum
)

@Composable
fun FindItAITheme(
    darkTheme: Boolean = true,
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) {
        DarkColorScheme
    } else {
        LightColorScheme
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
