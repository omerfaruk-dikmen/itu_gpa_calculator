package com.example.itu_gpa_app.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.material3.Shapes
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.unit.dp

private val DarkColorScheme = darkColorScheme(
    primary = MintSoft,
    onPrimary = GreenCoal,
    background = GreenCoal,
    onBackground = MintText,
    surface = ForestCharcoal,
    onSurface = MintText,
    surfaceVariant = ForestDarkLine,
    onSurfaceVariant = SageSmoke,
    outline = ForestDarkLine,
    error = Color(0xFFFFB4AB)
)

private val LightColorScheme = lightColorScheme(
    primary = ForestGreen,
    onPrimary = PureWhite,
    background = SageLight,
    onBackground = ForestDarkText,
    surface = PureWhite,
    onSurface = ForestDarkText,
    surfaceContainer = PureWhite,
    surfaceContainerHigh = PureWhite,
    surfaceVariant = SageTint,
    onSurfaceVariant = SageGraphite,
    outline = SageLine,
    outlineVariant = Color(0xFFE7ECE8),
    primaryContainer = SageSelected,
    onPrimaryContainer = ForestDarkText,
    error = ErrorRed
)

private val AppShapes = Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(20.dp),
    large = RoundedCornerShape(28.dp)
)

@Composable
@Suppress("UNUSED_PARAMETER")
fun ITU_GPA_AppTheme(
    darkTheme: Boolean = false,
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = LightColorScheme,
        typography = Typography,
        shapes = AppShapes,
        content = content
    )
}
