package com.astronex.app.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ProvideTextStyle
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

private val AstroRashiColorScheme = darkColorScheme(
    primary = AstroPrimary,
    onPrimary = AstroTextPrimary,
    primaryContainer = AstroSurface,
    onPrimaryContainer = AstroTextPrimary,
    secondary = MysticOrange,
    onSecondary = AstroTextPrimary,
    tertiary = MysticViolet,
    onTertiary = AstroTextPrimary,
    background = AstroBackground,
    onBackground = AstroTextPrimary,
    surface = AstroSurface,
    onSurface = AstroTextPrimary,
    surfaceVariant = AstroCard,
    onSurfaceVariant = AstroTextSecondary,
    outline = AstroBorder
)

@Composable
fun AstroRashiTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = AstroRashiColorScheme,
        typography = Typography
    ) {
        ProvideTextStyle(
            value = AstroTextStyles.body,
            content = content
        )
    }
}
