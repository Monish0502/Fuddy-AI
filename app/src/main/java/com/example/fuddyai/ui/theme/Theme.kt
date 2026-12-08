package com.example.fuddyai.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext

private val DarkColorScheme = darkColorScheme(
    primary = DarkTerracotta,
    onPrimary = DarkOnTerracotta,
    primaryContainer = DarkTerracottaContainer,
    onPrimaryContainer = DarkOnTerracottaContainer,
    secondary = DarkHerb,
    onSecondary = DarkOnHerb,
    secondaryContainer = DarkHerbContainer,
    onSecondaryContainer = DarkOnHerbContainer,
    tertiary = DarkSaffron,
    onTertiary = DarkOnSaffron,
    tertiaryContainer = DarkSaffronContainer,
    onTertiaryContainer = DarkOnSaffronContainer,
    background = DarkKitchenBg,
    onBackground = DarkCreamText,
    surface = DarkKitchenSurface,
    onSurface = DarkCreamText,
    surfaceVariant = DarkKitchenVariant,
    onSurfaceVariant = DarkMutedText,
    outline = WarmOutline
)

private val LightColorScheme = lightColorScheme(
    primary = TerracottaPrimary,
    onPrimary = TerracottaOnPrimary,
    primaryContainer = TerracottaContainer,
    onPrimaryContainer = TerracottaOnContainer,
    secondary = HerbSecondary,
    onSecondary = HerbOnSecondary,
    secondaryContainer = HerbContainer,
    onSecondaryContainer = HerbOnContainer,
    tertiary = SaffronTertiary,
    onTertiary = SaffronOnTertiary,
    tertiaryContainer = SaffronContainer,
    onTertiaryContainer = SaffronOnContainer,
    background = CreamBackground,
    onBackground = EspressoOnSurface,
    surface = CreamSurface,
    onSurface = EspressoOnSurface,
    surfaceVariant = WarmSurfaceVariant,
    onSurfaceVariant = CocoaOnSurfaceVariant,
    outline = WarmOutline
)

@Composable
fun FuddyAiTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }
        darkTheme -> DarkColorScheme
        else -> LightColorScheme
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
