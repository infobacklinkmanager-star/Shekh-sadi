package com.example.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext

private val DarkColorScheme =
  darkColorScheme(
    primary = DarkPrimary,
    onPrimary = Color(0xFF003827),
    primaryContainer = Color(0xFF00513B),
    onPrimaryContainer = Color(0xFFB3F0D0),
    secondary = DarkSecondary,
    onSecondary = Color(0xFFE2E4DE),
    secondaryContainer = Color(0xFF2D322E),
    onSecondaryContainer = Color(0xFFE2E4DE),
    tertiary = DarkTertiary,
    onTertiary = Color(0xFF121412),
    background = DarkBg,
    onBackground = DarkOnSurface,
    surface = DarkSurface,
    onSurface = DarkOnSurface,
    surfaceVariant = DarkSurfaceVariant,
    onSurfaceVariant = DarkOnSurface.copy(alpha = 0.7f),
    outline = Color(0xFF424943)
  )

private val LightColorScheme =
  lightColorScheme(
    primary = LightPrimary,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFD3E8D2),             // Soft mint text card
    onPrimaryContainer = Color(0xFF002114),           // Deep green text for soft container
    secondary = LightSecondary,                       // #dee5d9
    onSecondary = LightOnSurface,
    secondaryContainer = Color(0xFFDEE5D9),           // pill indicators
    onSecondaryContainer = LightOnSurface,
    tertiary = LightTertiary,                         // #72796f
    onTertiary = Color.White,
    background = LightBg,                             // #fbfdf8
    onBackground = LightOnSurface,                     // #191c19
    surface = LightSurface,
    onSurface = LightOnSurface,
    surfaceVariant = LightSurfaceVariant,             // #ecefe7
    onSurfaceVariant = LightTertiary,                 // #72796f
    outline = Color(0xFFDEE5D9)                        // Border / divider color
  )

@Composable
fun MyApplicationTheme(
  darkTheme: Boolean = isSystemInDarkTheme(),
  // Set default dynamicColor to false to maintain BD Visa Tracker branding
  dynamicColor: Boolean = false,
  content: @Composable () -> Unit,
) {
  val colorScheme =
    when {
      dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
        val context = LocalContext.current
        if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
      }

      darkTheme -> DarkColorScheme
      else -> LightColorScheme
    }

  MaterialTheme(colorScheme = colorScheme, typography = Typography, content = content)
}
