package com.istre3.app.ui.theme

import androidx.compose.ui.graphics.Color

// ── Iron Man / Arc Reactor core palette ────────────────
val SuitBlack = Color(0xFF0D1117)
val Gunmetal = Color(0xFF161B22)
val DarkPanel = Color(0xFF21262D)
val ArcBlue = Color(0xFF00D4FF)
val Gold = Color(0xFFFFD700)
val HotRed = Color(0xFFFF3D3D)
val AmberGlow = Color(0xFFFF9500)
val NeonGreen = Color(0xFF00FF88)

// ── Text ───────────────────────────────────────────────
// TextPrimary: ~12:1 on SuitBlack (WCAG AAA)
val TextPrimary = Color(0xFFE6EDF3)
// TextSecondary lightened from #8B949E → #A8B3BD for WCAG AA (4.5:1 contrast)
val TextSecondary = Color(0xFFA8B3BD)
// TextTertiary for truly subdued text
val TextTertiary = Color(0xFF7A8591)

// ── Glow / alpha variants ──────────────────────────────
val ArcBlueGlow = Color(0x3300D4FF)
val GoldDim = Color(0x80FFD700)

// ── Brand colors (aligned with admin panel) ────────────
// Admin uses red-600 + orange-500 gradient; these add cross-product consistency
val BrandRed = Color(0xFFDC2626)     // red-600
val BrandOrange = Color(0xFFF97316)  // orange-500

// ── Semantic aliases ───────────────────────────────────
val SurfaceCard = Gunmetal
val SurfaceElevated = DarkPanel
val BorderSubtle = Color(0xFF2D333B)
val BorderDefault = DarkPanel

// ── Theme-aware colors (switch automatically with dark/light mode) ──
// Use these via `AppTheme.background`, `AppTheme.surface`, etc.
// in places where you previously hard-coded SuitBlack / Gunmetal / TextPrimary.
object AppTheme {
    val background: Color
        @androidx.compose.runtime.Composable get() = androidx.compose.material3.MaterialTheme.colorScheme.background
    val surface: Color
        @androidx.compose.runtime.Composable get() = androidx.compose.material3.MaterialTheme.colorScheme.surface
    val surfaceVariant: Color
        @androidx.compose.runtime.Composable get() = androidx.compose.material3.MaterialTheme.colorScheme.surfaceVariant
    val textPrimary: Color
        @androidx.compose.runtime.Composable get() = androidx.compose.material3.MaterialTheme.colorScheme.onBackground
    val textSecondary: Color
        @androidx.compose.runtime.Composable get() = androidx.compose.material3.MaterialTheme.colorScheme.onSurfaceVariant
}