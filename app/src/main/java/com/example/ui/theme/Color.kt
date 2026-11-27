package com.example.ui.theme

import androidx.compose.ui.graphics.Color

// iOS Liquid Glass design tokens — high contrast foreground over translucent frosted surfaces.
val BgColor = Color(0xFFEEF3F9)          // Cool mist canvas behind ambient orbs
val SurfaceColor = Color(0xDBFFFFFF)     // Translucent frosted white glass (~86%)
val SurfaceInset = Color(0xB8E2EAF4)     // Soft recessed frosted glass well
val FgColor = Color(0xFF0F172A)          // Crisp slate ink for WCAG AA readability
val Fg2Color = Color(0xFF334155)         // Secondary slate text
val MutedColor = Color(0xFF64748B)       // Muted caption / metadata ink
val AccentColor = Color(0xFF059669)      // Translucent emerald green accent
val AccentSoftColor = Color(0x3310B981)  // Tinted emerald glass highlight
val BorderRule = Color(0x5294A3B8)       // Subtle hairline glass divider
val HighlightEdge = Color.White
val ShadowEdge = Color(0xFF0F172A)
val ConsoleDark = Fg2Color

// Semantic aliases retained so existing data and callbacks keep their meaning.
val EmeraldAccent = AccentColor
val PrimaryColor = AccentColor
val SignalBlue = Color(0xFF0A84FF)       // iOS vibrant azure blue
val WarmHighlight = Color(0xFFD97706)    // Warm amber accent
val DangerColor = Color(0xFFDC2626)      // High-contrast crimson
val SuccessColor = Color(0xFF059669)
val MapGlass = Color(0xDDF4F8FD)
