package com.campusflow.app.ui.theme

import android.app.Activity
import androidx.compose.runtime.getValue
import com.campusflow.app.ui.components.DarkElement
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.view.WindowCompat

data class ExtendedColors(
    val cardBackground: Color,
    val cardSurfaceStart: Color,
    val cardSurfaceEnd: Color,
    val innerPillBackground: Color,
    val recessedWell: Color,
    val recessedBorder: Color,
    val border: Color,
    val textPrimary: Color,
    val textSecondary: Color,
    val stageTextPrimary: Color = StageTextPrimary,
    val stageTextSecondary: Color = StageTextSecondary,
    val stageAccent: Color = StageAccent,
    val cobaltPrimary: Color = CobaltBluePrimary,
    val cobaltHover: Color = CobaltBlueHover,
    val onCobalt: Color = OnCobaltBlue,
    val electricCyan: Color = ElectricCyanGlow,
    val brandLime: Color = CobaltBluePrimary,
    val brandLimePressed: Color = CobaltBlueHover,
    val onBrandLime: Color = OnCobaltBlue,
    val emerald: Color = StatusEmeraldSuccess,
    val teal: Color = ElectricCyanSecondary,
    val cyan: Color = ElectricCyanGlow,
    val criticalRose: Color = StatusRoseCritical,
    val highAmber: Color = StatusAmberHigh,
    val normalLime: Color = CobaltBluePrimary,
    val lowBlue: Color = StatusSlateLow,
    val dockBackground: Color = DockContainerBackground,
    val dockBorder: Color = DockContainerBorder
)

val LocalExtendedColors = staticCompositionLocalOf {
    ExtendedColors(
        cardBackground = FrostedPorcelainTopLeft,
        cardSurfaceStart = FrostedPorcelainTopLeft,
        cardSurfaceEnd = FrostedIceBottomRight,
        innerPillBackground = LightRecessedWell,
        recessedWell = LightRecessedWell,
        recessedBorder = LightRecessedBorder,
        border = LightRecessedBorder,
        textPrimary = LightTextPrimary,
        textSecondary = LightTextSecondary
    )
}

object CampusFlowThemeValues {
    val extendedColors: ExtendedColors
        @Composable
        @ReadOnlyComposable
        get() = LocalExtendedColors.current
}

private val NeoTactileLightColorScheme = lightColorScheme(
    primary = CobaltBluePrimary,
    onPrimary = OnCobaltBlue,
    primaryContainer = LightRecessedWell,
    onPrimaryContainer = LightTextPrimary,
    secondary = ElectricCyanGlow,
    onSecondary = LightTextPrimary,
    tertiary = StatusEmeraldSuccess,
    onTertiary = LightTextPrimary,
    background = GlassSpotlightTopLeft,
    onBackground = LightTextPrimary,
    surface = FrostedPorcelainTopLeft,
    onSurface = LightTextPrimary,
    surfaceVariant = LightRecessedWell,
    onSurfaceVariant = LightTextSecondary,
    outline = LightRecessedBorder
)

private val NeoTactileDarkColorScheme = darkColorScheme(
    primary = CobaltBluePrimary,
    onPrimary = Color.White,
    primaryContainer = DarkElement,
    onPrimaryContainer = Color.White,
    secondary = ElectricCyanGlow,
    onSecondary = Color.White,
    tertiary = StatusEmeraldSuccess,
    onTertiary = Color.White,
    background = Color(0xFF050608),
    onBackground = Color.White,
    surface = DarkElement,
    onSurface = Color.White,
    surfaceVariant = Color(0xFF1E2128),
    onSurfaceVariant = Color.White.copy(alpha = 0.7f),
    outline = Color(0xFF2C303B)
)

@Composable
fun CampusFlowTheme(
    content: @Composable () -> Unit
) {
    val isDark = com.campusflow.app.ui.components.LocalNeoDarkTheme.current
    val colorScheme = if (isDark) NeoTactileDarkColorScheme else NeoTactileLightColorScheme

    val animatedTextPrimary by animateColorAsState(if (isDark) DarkTextPrimary else LightTextPrimary, tween(600))
    val animatedTextSecondary by animateColorAsState(if (isDark) DarkTextSecondary else LightTextSecondary, tween(600))
    val animatedCardBg by animateColorAsState(if (isDark) DarkElement else FrostedPorcelainTopLeft, tween(600))
    val animatedRecessedWell by animateColorAsState(if (isDark) Color(0xFF1E2128) else LightRecessedWell, tween(600))
    val animatedRecessedBorder by animateColorAsState(if (isDark) Color(0xFF2C303B) else LightRecessedBorder, tween(600))

    val extendedColors = ExtendedColors(
        cardBackground = animatedCardBg,
        cardSurfaceStart = animatedCardBg,
        cardSurfaceEnd = animatedCardBg,
        innerPillBackground = animatedRecessedWell,
        recessedWell = animatedRecessedWell,
        recessedBorder = animatedRecessedBorder,
        border = animatedRecessedBorder,
        textPrimary = animatedTextPrimary,
        textSecondary = animatedTextSecondary
    )

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as Activity).window
            window.statusBarColor = Color.Transparent.toArgb()
            window.navigationBarColor = Color.Transparent.toArgb()
            WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = !isDark
            WindowCompat.getInsetsController(window, view).isAppearanceLightNavigationBars = !isDark
        }
    }

    CompositionLocalProvider(
        LocalExtendedColors provides extendedColors
    ) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = Typography,
            content = content
        )
    }
}

/**
 * CampusFlow Neo-Tactile 3-Dot Logo Composable
 * 3 overlapping 12.dp circles in Cobalt Blue (#3B6EF6), Electric Cyan (#2CE6FF), Emerald (#10B981)
 */
@Composable
fun CampusFlowLogo(
    modifier: Modifier = Modifier,
    showSublabel: Boolean = true
) {
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        // 3 overlapping circles
        Box(
            modifier = Modifier.size(width = 30.dp, height = 18.dp),
            contentAlignment = Alignment.CenterStart
        ) {
            Box(
                modifier = Modifier
                    .offset(x = 0.dp)
                    .size(12.dp)
                    .clip(CircleShape)
                    .background(CobaltBluePrimary)
            )
            Box(
                modifier = Modifier
                    .offset(x = 7.dp)
                    .size(12.dp)
                    .clip(CircleShape)
                    .background(ElectricCyanGlow)
            )
            Box(
                modifier = Modifier
                    .offset(x = 14.dp)
                    .size(12.dp)
                    .clip(CircleShape)
                    .background(StatusEmeraldSuccess)
            )
        }

        Column {
            Text(
                text = "CampusFlow",
                style = MaterialTheme.typography.titleMedium.copy(
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 18.sp,
                    letterSpacing = (-0.5).sp
                ),
                color = Color.White
            )
            if (showSublabel) {
                Text(
                    text = "ACADEMIC FLOW",
                    style = TextStyle(
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.Bold,
                        fontSize = 9.sp,
                        letterSpacing = 1.2.sp
                    ),
                    color = CobaltBluePrimary
                )
            }
        }
    }
}
