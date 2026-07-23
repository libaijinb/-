package com.example.ui.theme

import androidx.compose.ui.graphics.Color

// Locked to lifeos-full.html. These are the sRGB equivalents of the source
// OKLCH tokens, not hand-picked approximations.
val BgColor = Color(0xFFE5E8EC)          // oklch(93% 0.006 260)
val SurfaceColor = Color(0xFFFBFCFE)     // oklch(99% 0.003 260)
val SurfaceInset = Color(0xFFD4D8DD)     // oklch(88% 0.008 260)
val FgColor = Color(0xFF080B10)          // oklch(15% 0.012 260)
val Fg2Color = Color(0xFF3E434B)         // oklch(38% 0.015 260)
val MutedColor = Color(0xFF6C727B)       // oklch(55% 0.015 260)
val AccentColor = Color(0xFF009852)      // oklch(56% 0.22 165)
val AccentSoftColor = Color(0xFFBEDAD1)  // Accent at 18% over BgColor
val BorderRule = Color(0xFFC7CBD1)       // oklch(84% 0.010 260)
val HighlightEdge = Color.White
val ShadowEdge = Color.Black
val ConsoleDark = Fg2Color

// Semantic aliases retained so existing data and callbacks keep their meaning.
val EmeraldAccent = AccentColor
val PrimaryColor = AccentColor
val SignalBlue = Color(0xFF007CBD)       // oklch(56% 0.14 240)
val WarmHighlight = Color(0xFFBB8500)    // oklch(65% 0.16 85)
val DangerColor = Color(0xFFDF202E)      // oklch(58% 0.22 25)
val SuccessColor = Color(0xFF008325)     // oklch(52% 0.18 150)
val MapGlass = Color(0xEEF5F7FA)
