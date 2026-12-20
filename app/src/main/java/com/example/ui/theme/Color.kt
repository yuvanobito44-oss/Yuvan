package com.example.ui.theme

import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color

// VIBE Obsidian Dark Palette
val VoidBlack = Color(0xFF050507)
val ObsidianSurface = Color(0xFF0C0C10)
val SurfaceElevated = Color(0xFF14141B)
val SurfaceHigh = Color(0xFF1C1C26)
val SurfaceHighest = Color(0xFF252532)
val BorderHairline = Color(0xFF242430)
val BorderSubtle = Color(0xFF191922)

// Electric Pulse Accents
val VibeMagenta = Color(0xFFFF2E7E)
val VibeViolet = Color(0xFF8B5CF6)
val VibeCyan = Color(0xFF22D3EE)
val VibeCoral = Color(0xFFFF6B4A)
val VibeMint = Color(0xFF10B981)
val VibeAmber = Color(0xFFF59E0B)

// Typography Ink
val InkPrimary = Color(0xFFF7F7FA)
val InkSecondary = Color(0xFFA1A1B5)
val InkMuted = Color(0xFF6B6B80)

// Error
val VibeError = Color(0xFFFF4D6D)
val VibeErrorContainer = Color(0xFF3A101B)

// Reusable Brand Gradients
val VibeStoryGradient = Brush.linearGradient(
    colors = listOf(VibeMagenta, VibeViolet, VibeCyan)
)

val VibeButtonGradient = Brush.horizontalGradient(
    colors = listOf(VibeMagenta, VibeViolet)
)

val VibeWordmarkGradient = Brush.horizontalGradient(
    colors = listOf(VibeMagenta, Color(0xFFC084FC), VibeCyan)
)

val VibeSeenRing = Brush.linearGradient(
    colors = listOf(Color(0xFF2F2F3D), Color(0xFF23232E))
)
