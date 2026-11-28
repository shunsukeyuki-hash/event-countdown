package com.example.eventcountdown.ui.theme

import android.app.Activity
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

private val LightColorScheme = lightColorScheme(
    primary = TerracottaNormal,
    onPrimary = TextWhite,
    primaryContainer = TerracottaNormal.copy(alpha = 0.15f),
    onPrimaryContainer = TextPrimary,
    secondary = TextSecondary,
    onSecondary = TextWhite,
    background = BgCream,
    onBackground = TextPrimary,
    surface = CardCream,
    onSurface = TextPrimary,
    surfaceVariant = BgCream,
    onSurfaceVariant = TextSecondary,
    outline = CardBorder
)

@Composable
fun EventCountdownTheme(
    content: @Composable () -> Unit
) {
    val colorScheme = LightColorScheme
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window
            if (window != null) {
                window.statusBarColor = BgCream.toArgb()
                window.navigationBarColor = BgCream.toArgb()
                WindowCompat.getInsetsController(window, view).apply {
                    isAppearanceLightStatusBars = true
                    isAppearanceLightNavigationBars = true
                }
            }
        }
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
