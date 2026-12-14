package com.example.ui.theme

import androidx.compose.ui.graphics.Color

// Core Brand Palette — Navy, Indigo, Violet, Electric Blue
val BrandIndigo = Color(0xFF6366F1)
val BrandIndigoBright = Color(0xFF818CF8)
val BrandIndigoDeep = Color(0xFF4338CA)
val BrandViolet = Color(0xFF8B5CF6)
val BrandVioletSoft = Color(0xFFA78BFA)
val BrandBlue = Color(0xFF3B82F6)
val BrandBlueBright = Color(0xFF60A5FA)
val BrandCyan = Color(0xFF06B6D4)
val BrandCyanBright = Color(0xFF22D3EE)

// Preserved Color Aliases for backward compatibility
val PrimaryPurple = BrandViolet
val PrimaryPurpleLight = BrandVioletSoft
val PrimaryPurpleDark = Color(0xFF6D28D9)

val SecondaryBlue = BrandBlue
val SecondaryBlueLight = BrandBlueBright
val SecondaryBlueDark = Color(0xFF1D4ED8)

val AccentCyan = BrandCyan
val AccentEmerald = Color(0xFF10B981)
val AccentPink = Color(0xFFF43F5E)
val AccentAmber = Color(0xFFF59E0B)
val AccentSky = Color(0xFF38BDF8)

// Dark Mode Navy Surfaces (SaaS Dashboard Aesthetic)
val DarkBackground = Color(0xFF070B14)
val DarkSurface = Color(0xFF0E1525)
val DarkSurfaceVariant = Color(0xFF151F33)
val DarkSurfaceElevated = Color(0xFF1C2842)
val DarkCardBorder = Color(0xFF26344F)
val DarkCardBorderSubtle = Color(0xFF1E293B)

val DarkOnBackground = Color(0xFFF8FAFC)
val DarkOnSurface = Color(0xFFE2E8F0)
val DarkOnSurfaceVariant = Color(0xFF94A3B8)
val DarkTextMuted = Color(0xFF64748B)

// Light Mode Surfaces (Crisp Alabaster + Cool Slate)
val LightBackground = Color(0xFFF4F7FC)
val LightSurface = Color(0xFFFFFFFF)
val LightSurfaceVariant = Color(0xFFEEF2FA)
val LightSurfaceElevated = Color(0xFFF8FAFF)
val LightCardBorder = Color(0xFFD8E1F0)
val LightCardBorderSubtle = Color(0xFFE5ECF7)

val LightOnBackground = Color(0xFF0F172A)
val LightOnSurface = Color(0xFF1E293B)
val LightOnSurfaceVariant = Color(0xFF475569)
val LightTextMuted = Color(0xFF64748B)

// Semantic Colors
val SuccessGreen = Color(0xFF10B981)
val SuccessGreenDark = Color(0xFF059669)
val WarningAmber = Color(0xFFF59E0B)
val WarningAmberDark = Color(0xFFD97706)
val ErrorRose = Color(0xFFEF4444)
val ErrorRoseDark = Color(0xFFDC2626)
val InfoBlue = Color(0xFF38BDF8)
val InfoBlueDark = Color(0xFF0284C7)

// Curated Chart Series Palette
val ChartSeriesColors = listOf(
    BrandIndigo,
    BrandCyan,
    BrandViolet,
    AccentEmerald,
    AccentAmber,
    AccentPink,
    BrandBlue,
    Color(0xFF14B8A6)
)
