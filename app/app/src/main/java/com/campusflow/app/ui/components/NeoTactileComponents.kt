package com.campusflow.app.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.*
import androidx.compose.ui.composed
import androidx.compose.ui.draw.alpha
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Paint
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

// Extension for drawing custom colored drop shadows easily
fun Modifier.coloredShadow(
    color: Color = Color.Black,
    alpha: Float = 0.7f,
    borderRadius: Dp = 0.dp,
    shadowRadius: Dp = 12.dp,
    offsetX: Dp = 24.dp, // Much stronger offset to the right
    offsetY: Dp = 32.dp  // Much stronger offset downwards
) = this.drawBehind {
    val transparentColor = android.graphics.Color.toArgb(color.copy(alpha = 0f).value.toLong())
    val shadowColor = android.graphics.Color.toArgb(color.copy(alpha = alpha.coerceIn(0f, 1f)).value.toLong())

    this.drawIntoCanvas {
        val paint = Paint()
        val frameworkPaint = paint.asFrameworkPaint()

        frameworkPaint.color = transparentColor
        frameworkPaint.setShadowLayer(
            shadowRadius.toPx(),
            offsetX.toPx(),
            offsetY.toPx(),
            shadowColor
        )
        it.drawRoundRect(
            0f, 0f, this.size.width, this.size.height,
            borderRadius.toPx(), borderRadius.toPx(), paint
        )
    }
}

val AppBgStart = Color(0xFF5B6B8A)
val AppBgEnd = Color(0xFF0A0C10)
val GlassBg = Color(0xFF8BA3B6).copy(alpha = 0.15f)
val WhiteElement = Color(0xFFF1F4F9)
val BlueElement = Color(0xFF4C70F0)
val DarkElement = Color(0xFF2C303B)
val CyanGlow = Color(0xFF00E5FF)
val TextDark = Color(0xFF1B1D22)
val TextLight = Color(0xFF8C95A8)

@Composable
fun NeoGlassStage(
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .fillMaxHeight(0.95f)
            .clip(RoundedCornerShape(36.dp))
            .background(GlassBg)
            .border(
                width = 1.dp,
                brush = Brush.verticalGradient(
                    colors = listOf(Color.White.copy(alpha = 0.6f), Color.White.copy(alpha = 0.05f))
                ),
                shape = RoundedCornerShape(36.dp)
            )
            .padding(16.dp)
    ) {
        content()
    }
}

@Composable
fun NeoTextField(
    value: String,
    onValueChange: (String) -> Unit,
    hint: String,
    isPassword: Boolean = false,
    shadowColor: Color = LocalNeoShadowColor.current,
    alphaMultiplier: Float = LocalNeoShadowAlphaMultiplier.current,
    modifier: Modifier = Modifier
) {
    val isDark = LocalNeoDarkTheme.current
    val bgColor by animateColorAsState(if (isDark) Color(0xFF1E2128) else Color(0xFFE2E8F0), tween(1200))
    val textColor by animateColorAsState(if (isDark) Color.White else TextDark, tween(1200))
    val hintColor by animateColorAsState(if (isDark) Color(0xB3FFFFFF) else Color(0xFF475569), tween(1200))

    Box(
        modifier = modifier
            .fillMaxWidth()
            .coloredShadow(shadowColor, alpha = 0.25f * alphaMultiplier, borderRadius = 16.dp, shadowRadius = 5.dp, offsetX = 10.dp, offsetY = 8.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(bgColor)
            .padding(horizontal = 16.dp, vertical = 18.dp),
        contentAlignment = Alignment.CenterStart
    ) {
        if (value.isEmpty()) {
            Text(hint, color = hintColor, fontSize = 14.sp, fontWeight = FontWeight.Medium)
        }
        BasicTextField(
            value = value,
            onValueChange = onValueChange,
            textStyle = TextStyle(color = textColor, fontSize = 14.sp, fontWeight = FontWeight.Medium),
            visualTransformation = if (isPassword) PasswordVisualTransformation() else VisualTransformation.None,
            cursorBrush = SolidColor(BlueElement),
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )
    }
}

@Composable
fun NeonButton(
    text: String,
    isPrimary: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    isEnabled: Boolean = true,
    icon: @Composable (() -> Unit)? = null,
    shadowColor: Color = LocalNeoShadowColor.current,
    alphaMultiplier: Float = LocalNeoShadowAlphaMultiplier.current,
    baseOffsetX: Dp = 10.dp,
    baseOffsetY: Dp = 8.dp,
    height: Dp = 56.dp
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val isDark = LocalNeoDarkTheme.current

    val baseColor by animateColorAsState(if (isPrimary) BlueElement else (if (isDark) DarkElement else WhiteElement), tween(1200))
    val textColor by animateColorAsState(if (isPrimary) Color.White else (if (isDark) Color.White else TextDark), tween(1200))

    // Isolate press animation to prevent double-easing lag with the theme's shadowColor
    val pressFraction by animateFloatAsState(
        targetValue = if (isPressed) 1f else 0f,
        animationSpec = tween(if (isPressed) 100 else 300),
        label = "pressFraction"
    )

    val animatedShadowColor = androidx.compose.ui.graphics.lerp(shadowColor, CyanGlow, pressFraction)
    val shadowAlpha = if (alphaMultiplier == 0f) 0f else (0.5f * alphaMultiplier) + (1.0f - (0.5f * alphaMultiplier)) * pressFraction
    val shadowRadius = androidx.compose.ui.unit.lerp(8.dp, 20.dp, pressFraction)
    val offsetX = androidx.compose.ui.unit.lerp(baseOffsetX, 0.dp, pressFraction)
    val offsetY = androidx.compose.ui.unit.lerp(baseOffsetY, 0.dp, pressFraction)
    val actualAlpha = if (isEnabled) 1f else 0.5f

    Box(
        modifier = modifier
            .height(height)
            .alpha(actualAlpha)
            .coloredShadow(
                color = animatedShadowColor,
                alpha = shadowAlpha,
                borderRadius = 20.dp,
                shadowRadius = shadowRadius,
                offsetX = offsetX,
                offsetY = offsetY
            )
            .clip(RoundedCornerShape(20.dp))
            .background(baseColor)
            .clickable(
                interactionSource = interactionSource,
                indication = null, // Remove standard ripple so the neon glow stands out!
                enabled = isEnabled,
                onClick = onClick
            ),
        contentAlignment = Alignment.Center
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
            modifier = Modifier.padding(horizontal = 16.dp)
        ) {
            if (icon != null) {
                icon()
                Spacer(modifier = Modifier.width(8.dp))
            }
            Text(
                text = text, 
                color = textColor, 
                fontWeight = FontWeight.Medium,
                textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                softWrap = true,
                maxLines = 2,
                overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis
            )
        }
    }
}

fun Modifier.tactileCastShadow(cornerRadius: androidx.compose.ui.unit.Dp) = composed {
    this.coloredShadow(
        color = LocalNeoShadowColor.current,
        alpha = 0.5f * LocalNeoShadowAlphaMultiplier.current,
        borderRadius = cornerRadius,
        shadowRadius = 8.dp,
        offsetX = 10.dp,
        offsetY = 8.dp
    )
}

fun Modifier.neonClickGlow(
    onClick: () -> Unit,
    active: Boolean = false,
    cornerRadius: androidx.compose.ui.unit.Dp = 0.dp
) = this.clickable(onClick = onClick)

@Composable
fun NeoTactileDockBar(
    shadowColor: Color = LocalNeoShadowColor.current,
    alphaMultiplier: Float = LocalNeoShadowAlphaMultiplier.current,
    content: @Composable () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .coloredShadow(shadowColor, alpha = 0.75f * alphaMultiplier, borderRadius = 24.dp, shadowRadius = 15.dp, offsetX = 10.dp, offsetY = -5.dp)
            .background(DarkElement, RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp))
            .padding(vertical = 12.dp, horizontal = 16.dp)
    ) {
        content()
    }
}

@Composable
fun NeoTactileCard(
    modifier: Modifier = Modifier,
    cyanRimGlow: Boolean = false,
    onClick: (() -> Unit)? = null,
    shadowColor: Color = LocalNeoShadowColor.current,
    alphaMultiplier: Float = LocalNeoShadowAlphaMultiplier.current,
    content: @Composable () -> Unit
) {
    val isDark = LocalNeoDarkTheme.current
    val bgColor by animateColorAsState(if (isDark) DarkElement else WhiteElement, tween(1200))

    var baseModifier = modifier
        .coloredShadow(shadowColor, alpha = 0.45f * alphaMultiplier, borderRadius = 16.dp, shadowRadius = 8.dp, offsetX = 10.dp, offsetY = 8.dp)
        .clip(RoundedCornerShape(16.dp))
        .background(bgColor)

    if (cyanRimGlow) {
        baseModifier = baseModifier.border(1.5.dp, CyanGlow, RoundedCornerShape(16.dp))
    }

    if (onClick != null) {
        baseModifier = baseModifier.clickable { onClick() }
    }

    Box(modifier = baseModifier) {
        content()
    }
}

@Composable
fun NeoTactileGlowingRing(
    progress: Float,
    modifier: Modifier = Modifier,
    isHalfCircle: Boolean = false,
    strokeWidth: androidx.compose.ui.unit.Dp = 8.dp,
    trackColor: Color = Color(0xFFE1E9F4)
) {
    androidx.compose.foundation.Canvas(modifier = modifier) {
        val sweep = if (isHalfCircle) 180f else 360f
        val startAngle = if (isHalfCircle) 180f else -90f

        // Track
        drawArc(
            color = trackColor,
            startAngle = startAngle,
            sweepAngle = sweep,
            useCenter = false,
            style = Stroke(width = strokeWidth.toPx(), cap = StrokeCap.Round)
        )

        // Progress
        drawArc(
            color = BlueElement,
            startAngle = startAngle,
            sweepAngle = sweep * progress,
            useCenter = false,
            style = Stroke(width = strokeWidth.toPx(), cap = StrokeCap.Round)
        )
    }
}

@Composable
fun NeoTactilePillButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    primary: Boolean = true,
    enabled: Boolean = true,
    shadowColor: Color = LocalNeoShadowColor.current,
    alphaMultiplier: Float = LocalNeoShadowAlphaMultiplier.current,
    icon: (@Composable () -> Unit)? = null
) {
    val isDark = LocalNeoDarkTheme.current
    val baseColor by animateColorAsState(if (primary) BlueElement else (if (isDark) DarkElement else WhiteElement), tween(1200))
    val finalTextColor by animateColorAsState(if (primary) Color.White else (if (isDark) Color.White else TextDark), tween(1200))
    val alpha = if (enabled) 1f else 0.5f

    Box(
        modifier = modifier
            .height(56.dp)
            .coloredShadow(shadowColor, alpha = 0.5f * alphaMultiplier * alpha, borderRadius = 20.dp, shadowRadius = 8.dp, offsetX = 10.dp, offsetY = 8.dp)
            .clip(RoundedCornerShape(20.dp))
            .background(baseColor.copy(alpha = alpha))
            .clickable(enabled = enabled, onClick = onClick)
            .padding(horizontal = 24.dp),
        contentAlignment = Alignment.Center
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            if (icon != null) {
                icon()
                Spacer(modifier = Modifier.width(8.dp))
            }
            Text(text, color = finalTextColor.copy(alpha = alpha), fontWeight = FontWeight.Medium)
        }
    }
}

@Composable
fun NeoTactileProgressSliderBar(
    progress: Float,
    modifier: Modifier = Modifier,
    shadowColor: Color = LocalNeoShadowColor.current,
    alphaMultiplier: Float = LocalNeoShadowAlphaMultiplier.current
) {
    Box(
        modifier = modifier
            .height(8.dp)
            .coloredShadow(shadowColor, alpha = 0.5f * alphaMultiplier, borderRadius = 4.dp, shadowRadius = 4.dp, offsetX = 2.dp, offsetY = 2.dp)
            .clip(RoundedCornerShape(4.dp))
            .background(Color.White.copy(alpha = 0.2f))
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth(progress)
                .fillMaxHeight()
                .background(Brush.horizontalGradient(listOf(CyanGlow, BlueElement)))
        )
    }
}

val LocalNeoDarkTheme = androidx.compose.runtime.compositionLocalOf { false }
val LocalNeoShadowColor = androidx.compose.runtime.compositionLocalOf { Color.Black }
val LocalNeoShadowAlphaMultiplier = androidx.compose.runtime.compositionLocalOf { 1.0f }
