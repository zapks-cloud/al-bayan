package com.zaid.albayan.ui.theme

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import kotlin.math.cos
import kotlin.math.sin

private val DarkColorScheme = darkColorScheme(
    primary = Emerald400,
    onPrimary = Slate900,
    primaryContainer = Emerald900,
    onPrimaryContainer = Emerald100,
    secondary = Teal400,
    onSecondary = Slate900,
    secondaryContainer = Teal700,
    onSecondaryContainer = Emerald50,
    tertiary = Gold400,
    onTertiary = Slate900,
    background = Slate900,
    onBackground = Slate50,
    surface = Slate800,
    onSurface = Slate50,
    surfaceVariant = Color(0xFF1E2D3D),
    onSurfaceVariant = Slate200,
    outline = Emerald700
)

private val LightColorScheme = lightColorScheme(
    primary = Emerald600,
    onPrimary = Color.White,
    primaryContainer = Emerald100,
    onPrimaryContainer = Emerald900,
    secondary = Teal600,
    onSecondary = Color.White,
    secondaryContainer = Emerald50,
    onSecondaryContainer = Teal700,
    tertiary = Gold600,
    onTertiary = Color.White,
    background = Slate50,
    onBackground = Slate900,
    surface = Color.White,
    onSurface = Slate900,
    surfaceVariant = Color(0xFFEDF7F4),
    onSurfaceVariant = Slate700,
    outline = Emerald200
)

@Composable
fun MyApplicationTheme(
    darkTheme: Boolean = false,
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = Typography,
            content = content
        )
    }
}

@Composable
fun IslamicGeometricBackground(
    isDark: Boolean,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    val bgColor = if (isDark) Slate900 else Slate50
    val patternColor = if (isDark) Emerald400.copy(alpha = 0.05f) else Emerald600.copy(alpha = 0.06f)

    Box(modifier = modifier.fillMaxSize().background(bgColor)) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val step = 130f
            val cols = (size.width / step).toInt() + 2
            val rows = (size.height / step).toInt() + 2

            for (r in 0..rows) {
                for (c in 0..cols) {
                    val cx = c * step
                    val cy = r * step
                    val outerR = 36f
                    val innerR = 16f
                    val path = Path()
                    val points = 8
                    for (i in 0 until points * 2) {
                        val angle = Math.toRadians((i * 360.0 / (points * 2)) - 90.0)
                        val rad = if (i % 2 == 0) outerR else innerR
                        val px = cx + (rad * cos(angle)).toFloat()
                        val py = cy + (rad * sin(angle)).toFloat()
                        if (i == 0) path.moveTo(px, py) else path.lineTo(px, py)
                    }
                    path.close()
                    drawPath(path = path, color = patternColor, style = Stroke(width = 1.6f))
                    drawCircle(
                        color = patternColor,
                        radius = 6f,
                        center = Offset(cx, cy),
                        style = Stroke(width = 1.2f)
                    )
                }
            }
        }
        content()
    }
}
