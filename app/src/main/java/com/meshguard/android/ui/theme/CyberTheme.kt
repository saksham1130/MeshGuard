package com.meshguard.android.ui.theme

import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.ui.graphics.Color

// Cyber theme colors
private val CyberPrimary = Color(0xFF00FF41)
private val CyberSecondary = Color(0xFF41FFFF)
private val CyberTertiary = Color(0xFFFF4141)
private val CyberBackground = Color(0xFF0A0A0A)
private val CyberSurface = Color(0xFF1A1A1A)
private val CyberOnPrimary = Color(0xFF000000)
private val CyberOnSecondary = Color(0xFF000000)
private val CyberOnBackground = Color(0xFF00FF41)
private val CyberOnSurface = Color(0xFF00FF41)

val CyberDarkColorScheme = darkColorScheme(
    primary = CyberPrimary,
    secondary = CyberSecondary,
    tertiary = CyberTertiary,
    background = CyberBackground,
    surface = CyberSurface,
    onPrimary = CyberOnPrimary,
    onSecondary = CyberOnSecondary,
    onBackground = CyberOnBackground,
    onSurface = CyberOnSurface,
    primaryContainer = Color(0xFF003300),
    secondaryContainer = Color(0xFF003333),
    tertiaryContainer = Color(0xFF330000),
    onPrimaryContainer = CyberPrimary,
    onSecondaryContainer = CyberSecondary,
    onTertiaryContainer = CyberTertiary,
    surfaceVariant = Color(0xFF2A2A2A),
    onSurfaceVariant = Color(0xFF00CC33)
)

val CyberLightColorScheme = lightColorScheme(
    primary = Color(0xFF00AA33),
    secondary = Color(0xFF33AAAA),
    tertiary = Color(0xFFAA3333),
    background = Color(0xFFF0F0F0),
    surface = Color(0xFFFFFFFF),
    onPrimary = Color(0xFFFFFFFF),
    onSecondary = Color(0xFFFFFFFF),
    onBackground = Color(0xFF00AA33),
    onSurface = Color(0xFF00AA33),
    primaryContainer = Color(0xFFCCFFCC),
    secondaryContainer = Color(0xFFCCFFFF),
    tertiaryContainer = Color(0xFFFFCCCC),
    onPrimaryContainer = Color(0xFF003300),
    onSecondaryContainer = Color(0xFF003333),
    onTertiaryContainer = Color(0xFF330000),
    surfaceVariant = Color(0xFFF5F5F5),
    onSurfaceVariant = Color(0xFF00AA33)
)
