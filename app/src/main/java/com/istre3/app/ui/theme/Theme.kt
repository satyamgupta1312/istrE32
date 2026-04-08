package com.istre3.app.ui.theme

import android.app.Activity
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

private val IronManColorScheme = darkColorScheme(
    primary = ArcBlue,
    onPrimary = SuitBlack,
    primaryContainer = ArcBlue.copy(alpha = 0.15f),
    onPrimaryContainer = ArcBlue,
    secondary = Gold,
    onSecondary = SuitBlack,
    secondaryContainer = Gold.copy(alpha = 0.15f),
    onSecondaryContainer = Gold,
    tertiary = AmberGlow,
    onTertiary = SuitBlack,
    error = HotRed,
    onError = SuitBlack,
    errorContainer = HotRed.copy(alpha = 0.15f),
    onErrorContainer = HotRed,
    background = SuitBlack,
    onBackground = TextPrimary,
    surface = Gunmetal,
    onSurface = TextPrimary,
    surfaceVariant = DarkPanel,
    onSurfaceVariant = TextSecondary,
    outline = DarkPanel,
    outlineVariant = ArcBlueGlow,
)

@Composable
fun IstrE3Theme(content: @Composable () -> Unit) {
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as Activity).window
            @Suppress("DEPRECATION")
            window.statusBarColor = SuitBlack.toArgb()
            @Suppress("DEPRECATION")
            window.navigationBarColor = SuitBlack.toArgb()
            WindowCompat.getInsetsController(window, view).apply {
                isAppearanceLightStatusBars = false
                isAppearanceLightNavigationBars = false
            }
        }
    }

    MaterialTheme(
        colorScheme = IronManColorScheme,
        typography = IronManTypography,
        content = content,
    )
}
