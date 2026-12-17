package com.campusflow.app.ui.screens

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.campusflow.app.ui.components.NeoTextField
import com.campusflow.app.ui.components.NeonButton
import com.campusflow.app.ui.components.WhiteElement
import com.campusflow.app.ui.components.DarkElement
import com.campusflow.app.ui.components.LocalNeoDarkTheme
import com.campusflow.app.ui.components.coloredShadow

@Composable
fun LandingScreen(
    isLoading: Boolean,
    errorMessage: String?,
    onLogin: (String, String) -> Unit,
    onRegister: (String, String) -> Unit,
    onDemoLogin: () -> Unit,
    shadowColor: Color = Color.Black,
    alphaMultiplier: Float = 1.0f
) {
    var authAction by remember { mutableStateOf("Log in") }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    // Overriding error message from the ViewModel or internal
    var localError by remember(errorMessage) { mutableStateOf(errorMessage) }

    val isDark = LocalNeoDarkTheme.current
    val bgColor by animateColorAsState(if (isDark) DarkElement else WhiteElement, tween(1200))
    val titleTextColor by animateColorAsState(if (isDark) Color.White else Color(0xFF1B1D22), tween(1200))

    // Smooth offset transition for the big box and top buttons
    val largeOffsetX by animateDpAsState(if (isDark) 10.dp else 24.dp, tween(1200))
    val largeOffsetY by animateDpAsState(if (isDark) 8.dp else 32.dp, tween(1200))

    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(24.dp)
        ) {
            // Top Buttons
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                NeonButton(
                    text = "Log in",
                    isPrimary = authAction == "Log in",
                    onClick = {
                        localError = null
                        authAction = "Log in"
                    },
                    shadowColor = shadowColor,
                    alphaMultiplier = alphaMultiplier,
                    baseOffsetX = largeOffsetX,
                    baseOffsetY = largeOffsetY,
                    modifier = Modifier.weight(1f)
                )
                Spacer(modifier = Modifier.width(16.dp))
                NeonButton(
                    text = "Sign up",
                    isPrimary = authAction == "Sign up",
                    onClick = {
                        localError = null
                        authAction = "Sign up"
                    },
                    shadowColor = shadowColor,
                    alphaMultiplier = alphaMultiplier,
                    baseOffsetX = largeOffsetX,
                    baseOffsetY = largeOffsetY,
                    modifier = Modifier.weight(1f)
                )
            }

            // Auth Form for Email and Password
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .coloredShadow(shadowColor, alpha = 0.45f * alphaMultiplier, borderRadius = 24.dp, shadowRadius = 10.dp, offsetX = largeOffsetX, offsetY = largeOffsetY)
                    .clip(RoundedCornerShape(24.dp))
                    .background(bgColor)
                    .padding(24.dp),
                verticalArrangement = Arrangement.spacedBy(20.dp)
            ) {
                Text(
                    text = if (authAction == "Log in") "Welcome Back" else "Create Account",
                    color = titleTextColor,
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp,
                    modifier = Modifier.padding(bottom = 8.dp)
                )

                NeoTextField(
                    value = email,
                    onValueChange = { email = it },
                    hint = "Mail ID",
                    shadowColor = shadowColor,
                    alphaMultiplier = alphaMultiplier
                )

                NeoTextField(
                    value = password,
                    onValueChange = { password = it },
                    hint = "Password",
                    isPassword = true,
                    shadowColor = shadowColor,
                    alphaMultiplier = alphaMultiplier
                )

                if (localError != null) {
                    Text(
                        text = localError!!,
                        color = Color(0xFFFF5252),
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Medium,
                        modifier = Modifier.padding(top = 4.dp)
                    )
                }

                NeonButton(
                    text = if (isLoading) "Processing..." else if (authAction == "Log in") "Authenticate" else "Register",
                    isPrimary = true,
                    onClick = {
                        localError = null
                        if (authAction == "Log in") {
                            onLogin(email, password)
                        } else {
                            onRegister(email, password)
                        }
                    },
                    shadowColor = shadowColor,
                    alphaMultiplier = alphaMultiplier,
                    baseOffsetX = 10.dp,
                    baseOffsetY = 8.dp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 8.dp)
                )
            }
        }
    }
}
