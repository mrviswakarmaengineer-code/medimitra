package com.medicare.app.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val MediCareLightColorScheme = lightColorScheme(
    primary = MediCareBluePrimary,
    onPrimary = Color.White,
    primaryContainer = MediCareBlueLight,
    onPrimaryContainer = MediCareOnBlueContainer,
    secondary = Color(0xFF0284C7),
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFE0F2FE),
    onSecondaryContainer = Color(0xFF0C4A6E),
    background = MediCareBlueSoftBg,
    onBackground = MediCareTextPrimary,
    surface = MediCareWhite,
    onSurface = MediCareTextPrimary,
    surfaceVariant = MediCareSurfaceVariant,
    onSurfaceVariant = MediCareTextSecondary,
    outline = MediCareOutline,
    error = MediCareCrimson,
    onError = Color.White,
    errorContainer = MediCareCrimsonContainer,
    onErrorContainer = Color(0xFF881337)
)

private val MediCareShapes = Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp)
)

@Composable
fun MediCareTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = MediCareLightColorScheme,
        typography = MediCareTypography,
        shapes = MediCareShapes,
        content = content
    )
}
