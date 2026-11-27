package com.example.ui.theme

import androidx.compose.ui.graphics.Color

// iOS 26 Light Liquid Glass palette — luminous cool mist & translucent frosted surfaces.
val BgColor = Color(0xFFEAF2FC)          // Luminous glacier mist background
val SurfaceColor = Color(0x9CFFFFFF)     // Translucent frosted white glass (~61% so ambient orbs refract cleanly)
val SurfaceInset = Color(0x88DCE7F5)     // Soft recessed frosted glass well
val FgColor = Color(0xFF0F172A)          // Crisp slate ink for WCAG AA readability
val Fg2Color = Color(0xFF334155)         // Secondary slate text
val MutedColor = Color(0xFF64748B)       // Muted caption / metadata ink
val AccentColor = Color(0xFF059669)      // Emerald growth accent
val AccentSoftColor = Color(0x2E10B981)  // Tinted emerald glass highlight
val BorderRule = Color(0x4794A3B8)       // Subtle hairline glass divider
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
val MapGlass = Color(0xB8F4F8FD)
