package com.example.marloncalculator.ui.theme

import android.os.Build
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color // Added this import
import androidx.compose.ui.platform.LocalContext

// Updated DarkColorScheme using our new colors
private val DarkColorScheme = darkColorScheme(
    primary = LightGray, // Primary elements, text color will be onPrimary
    onPrimary = DarkGray, // Text/icons on primary elements
    secondary = CalcOrange, // Accent color
    onSecondary = DarkGray, // Text/icons on secondary elements
    tertiary = CalcEqualsBlue, // Another accent color
    onTertiary = LightGray,    // Text/icons on tertiary elements
    background = DarkGray, // App background
    onBackground = LightGray, // Text/icons on background
    surface = MediumGray, // Surfaces like cards, sheets, menus
    onSurface = LightGray, // Text/icons on surfaces
    error = Color(0xFFCF6679), // Standard Material dark error color
    onError = Color(0xFF000000)
)

// Keeping LightColorScheme as a placeholder or for future use
private val LightColorScheme = lightColorScheme(
    primary = Purple40, // These will use the placeholder values from Color.kt
    secondary = PurpleGrey40,
    tertiary = Pink40,
    background = Color(0xFFFFFBFE),
    surface = Color(0xFFFFFBFE),
    onPrimary = Color.White,
    onSecondary = Color.White,
    onTertiary = Color.White,
    onBackground = Color(0xFF1C1B1F),
    onSurface = Color(0xFF1C1B1F),
    error = Color(0xFFB00020),
    onError = Color.White
)

@Composable
fun MarlonCalculatorTheme(
    darkTheme: Boolean = true, // Default to dark theme
    // Dynamic color is available on Android 12+
    dynamicColor: Boolean = false, // Disable dynamic color for now to ensure our theme is applied
    content: @Composable () -> Unit
) {
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            // Prioritize our dark theme if darkTheme is true, even with dynamic color
            if (darkTheme) DarkColorScheme else dynamicLightColorScheme(context) 
            // Or, if truly want dynamic to override custom dark theme:
            // if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
            // Forcing our DarkColorScheme for now when darkTheme is true:
        }
        darkTheme -> DarkColorScheme
        else -> LightColorScheme // Fallback to light theme if darkTheme is false
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}