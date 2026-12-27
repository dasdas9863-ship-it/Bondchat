package com.example.ui.theme

import androidx.compose.ui.graphics.Color

// Monochrome Black & White Editorial Palette (matches all 10 new reference screens)
// Symbol names preserved so all 40+ existing screens switch cleanly with zero regressions.
val VioletPrimary = Color(0xFF18181B)       // Jet Black / Charcoal CTA (crisp white text contrast in both modes)
val VioletVibrant = Color(0xFF3F3F46)       // Graphite Accent
val VioletElectric = Color(0xFF71717A)      // Cool Slate Highlight
val VioletPrimaryLight = Color(0xFFE4E4E7)  // Crisp Silver Tint on dark surfaces
val VioletPrimaryDeep = Color(0xFF09090B)   // Pure Jet Black for light-mode text & borders
val VioletContainerDark = Color(0xFF1C1C21) // Elevated Obsidian Container
val VioletContainerLight = Color(0xFFF4F4F5)// Soft Neutral Light Container

// Surgical Semantic Accents (only for SOS, Approve/Reject, Verified, Warning, Banned, 18+)
val RoseAccent = Color(0xFFE11D48)          // SOS / 18+ Ring / Critical Alert Crimson
val RoseAccentLight = Color(0xFFFDA4AF)
val RoseContainerDark = Color(0xFF2B0E16)
val RoseContainerLight = Color(0xFFFFF1F2)

val AmberGold = Color(0xFFD97706)           // Pending / Warned / Needs Proof
val EmeraldOnline = Color(0xFF059669)       // Approve / Active / Verified / Checked
val CoralDanger = Color(0xFFDC2626)         // Reject / Banned / Emergency 112
val CyanVerified = Color(0xFF0EA5E9)        // Blue Tick (strictly Premium members)
val InkNavy = Color(0xFF111114)             // Primary Jet Black Pill & CTA
val InkNavyLight = Color(0xFF27272A)

// Pure Obsidian Black Dark Surfaces (Matches Master Admin, Evidence Locker & Live Safety Trace)
val MidnightBg = Color(0xFF09090B)
val MidnightBgTopGlow = Color(0xFF0E0E12)
val MidnightBgMid = Color(0xFF0A0A0D)
val MidnightSurface = Color(0xFF0F0F12)
val MidnightCard = Color(0xFF141418)
val MidnightCardGlass = Color(0xFF141418)
val MidnightCardElevated = Color(0xFF1E1E24)
val MidnightOutline = Color(0xFF27272A)
val GlassBorderDark = Color(0xFF27272A)
val MidnightTextPrimary = Color(0xFFFFFFFF)
val MidnightTextSecondary = Color(0xFFA1A1AA)

// Pure Studio White Light Surfaces (Matches 18+ Gate, Agreement, Privacy, Permissions, Queue & Manage Users)
val LavenderBg = Color(0xFFFAFAFB)
val LavenderSurface = Color(0xFFFFFFFF)
val LavenderCard = Color(0xFFFFFFFF)
val LavenderCardElevated = Color(0xFFF4F4F5)
val LavenderOutline = Color(0xFFE4E4E7)
val LavenderTextPrimary = Color(0xFF09090B)
val LavenderTextSecondary = Color(0xFF52525B)
