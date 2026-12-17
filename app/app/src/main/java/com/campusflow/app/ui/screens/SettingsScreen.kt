package com.campusflow.app.ui.screens

import android.content.Context
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Link
import androidx.compose.material.icons.filled.LinkOff
import androidx.compose.material.icons.filled.Mail
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import com.campusflow.app.data.remote.GmailStatusDto
import com.campusflow.app.data.remote.TierStatusDto
import com.campusflow.app.data.remote.UserDto
import com.campusflow.app.ui.components.NeoTactileCard
import com.campusflow.app.ui.components.NeonButton
import com.campusflow.app.ui.components.NeoTactileProgressSliderBar
import com.campusflow.app.ui.theme.CobaltBluePrimary
import com.campusflow.app.ui.theme.ElectricCyanGlow
import com.campusflow.app.ui.theme.LocalExtendedColors
import com.campusflow.app.ui.theme.StatusEmeraldSuccess
import com.campusflow.app.ui.theme.StatusRoseCritical

@Composable
fun SettingsScreen(
    user: UserDto?,
    gmailStatus: GmailStatusDto?,
    tierStatus: TierStatusDto?,
    isLoading: Boolean,
    isSyncingEmails: Boolean,
    onFetchGmailStatus: () -> Unit,
    onFetchTierStatus: () -> Unit,
    onLaunchGmailOAuth: (Context) -> Unit,
    onSyncGmail: () -> Unit,
    onDisconnectGmail: () -> Unit,
    onManualScan: (String, String) -> Unit
) {
    val extendedColors = LocalExtendedColors.current
    val context = LocalContext.current

    var manualSender by remember { mutableStateOf("") }
    var manualBody by remember { mutableStateOf("") }

    // Auto refresh Gmail and Tier status when returning from Chrome Custom Tab OAuth flow
    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) {
        onFetchGmailStatus()
        onFetchTierStatus()
    }

    val isConnected = gmailStatus?.connected == true
    val userEmail = user?.email ?: "student@campusflow.edu"
    val firstInitial = userEmail.take(1).uppercase()
    val isPro = (tierStatus?.tier ?: user?.tier)?.lowercase() == "pro"

    val dailyLimit = tierStatus?.dailyLimit ?: user?.dailyLimit ?: 5
    val dailyScanCount = tierStatus?.dailyScanCount ?: user?.dailyScanCount ?: 0
    val remainingScans = tierStatus?.remainingScans ?: user?.remainingScans ?: 5
    val quotaProgress = if (dailyLimit > 0) (dailyScanCount.toFloat() / dailyLimit.toFloat()) else 0f

    // Pulsing animation for active connected status
    val infiniteTransition = rememberInfiniteTransition(label = "pulse")
    val alphaAnim by infiniteTransition.animateFloat(
        initialValue = 0.4f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(1000),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulseAlpha"
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        Text(
            text = "Settings & Email Ingestion",
            style = MaterialTheme.typography.titleLarge.copy(
                fontWeight = FontWeight.Bold,
                fontSize = 22.sp
            ),
            color = extendedColors.stageTextPrimary
        )

        Spacer(modifier = Modifier.height(16.dp))

        // 1. Academic Email Ingestion Card (OAuth) with cyanRimGlow when connected
        NeoTactileCard(
            modifier = Modifier.fillMaxWidth(),
            cyanRimGlow = isConnected
        ) {
            Column(modifier = Modifier.padding(20.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "ACADEMIC EMAIL INGESTION",
                        style = TextStyle(fontFamily = FontFamily.Monospace, fontSize = 11.sp, fontWeight = FontWeight.Bold),
                        color = extendedColors.textSecondary
                    )

                    // Live Connection Indicator Badge
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .clip(RoundedCornerShape(20.dp))
                            .background(
                                if (isConnected) StatusEmeraldSuccess.copy(alpha = 0.15f)
                                else extendedColors.recessedWell
                            )
                            .padding(horizontal = 10.dp, vertical = 5.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(8.dp)
                                .clip(CircleShape)
                                .background(if (isConnected) StatusEmeraldSuccess else extendedColors.textSecondary)
                                .alpha(if (isConnected) alphaAnim else 1f)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = if (isConnected) "Gmail Connected" else "Gmail Not Connected",
                            style = TextStyle(
                                fontFamily = FontFamily.Monospace,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold
                            ),
                            color = if (isConnected) StatusEmeraldSuccess else extendedColors.textSecondary
                        )
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                if (isConnected) {
                    Text(
                        text = "Personal Gmail Connected via OAuth",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = extendedColors.textPrimary
                    )
                    if (!gmailStatus?.email.isNullOrBlank()) {
                        Text(
                            text = gmailStatus.email,
                            fontSize = 13.sp,
                            color = CobaltBluePrimary,
                            fontFamily = FontFamily.Monospace
                        )
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "CampusFlow continuously parses incoming professor announcements and syllabi in read-only mode to extract deadlines automatically.",
                        fontSize = 13.sp,
                        color = extendedColors.textSecondary,
                        lineHeight = 18.sp
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        NeonButton(
                            text = if (isSyncingEmails) "Scanning..." else "Scan",
                            onClick = onSyncGmail,
                            isEnabled = !isSyncingEmails,
                            isPrimary = true,
                            modifier = Modifier.weight(1f),
                            icon = {
                                Icon(imageVector = Icons.Default.AutoAwesome, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                            }
                        )

                        NeonButton(
                            text = "Disconnect",
                            onClick = onDisconnectGmail,
                            isEnabled = !isLoading,
                            isPrimary = false,
                            icon = {
                                Icon(imageVector = Icons.Default.LinkOff, contentDescription = null, tint = StatusRoseCritical, modifier = Modifier.size(16.dp))
                            }
                        )
                    }
                } else {
                    Text(
                        text = "Link Personal Student Gmail via OAuth",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = extendedColors.textPrimary
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "Securely authorize read-only access to your student inbox using official Google OAuth consent (never in disallowed webviews).",
                        fontSize = 13.sp,
                        color = extendedColors.textSecondary,
                        lineHeight = 18.sp
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    NeonButton(
                        text = "Link Personal Gmail via OAuth",
                        onClick = { onLaunchGmailOAuth(context) },
                        isEnabled = !isLoading,
                        isPrimary = true,
                        modifier = Modifier.fillMaxWidth(),
                        icon = {
                            Icon(imageVector = Icons.Default.Link, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
                        }
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // 2. Manual Single Email Scan Card
        NeoTactileCard(
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(20.dp)) {
                Text(
                    text = "MANUAL SINGLE EMAIL PARSER",
                    style = TextStyle(fontFamily = FontFamily.Monospace, fontSize = 11.sp, fontWeight = FontWeight.Bold),
                    color = extendedColors.textSecondary
                )

                Spacer(modifier = Modifier.height(6.dp))

                Text(
                    text = "Paste any professor's email or announcement below to extract deadlines and course codes directly using Gemini AI.",
                    fontSize = 13.sp,
                    color = extendedColors.textSecondary,
                    lineHeight = 18.sp
                )

                Spacer(modifier = Modifier.height(14.dp))

                // Sender Field
                OutlinedTextField(
                    value = manualSender,
                    onValueChange = { manualSender = it },
                    label = { Text("Sender (Professor / Dept / Course)") },
                    placeholder = { Text("e.g. Prof. Smith <smith@university.edu>") },
                    singleLine = true,
                    leadingIcon = {
                        Icon(imageVector = Icons.Default.Person, contentDescription = null, tint = CobaltBluePrimary)
                    },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = extendedColors.textPrimary,
                        unfocusedTextColor = extendedColors.textPrimary,
                        focusedLabelColor = CobaltBluePrimary,
                        unfocusedLabelColor = extendedColors.textSecondary,
                        focusedPlaceholderColor = extendedColors.textSecondary,
                        unfocusedPlaceholderColor = extendedColors.textSecondary,
                        focusedBorderColor = CobaltBluePrimary,
                        unfocusedBorderColor = extendedColors.recessedBorder,
                        focusedContainerColor = extendedColors.recessedWell,
                        unfocusedContainerColor = extendedColors.recessedWell
                    )
                )

                Spacer(modifier = Modifier.height(12.dp))

                // Email Body Field
                OutlinedTextField(
                    value = manualBody,
                    onValueChange = { manualBody = it },
                    label = { Text("Email Body Content *") },
                    placeholder = { Text("Paste syllabus snippet or email content here...") },
                    minLines = 4,
                    maxLines = 6,
                    leadingIcon = {
                        Icon(imageVector = Icons.Default.Mail, contentDescription = null, tint = CobaltBluePrimary)
                    },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = extendedColors.textPrimary,
                        unfocusedTextColor = extendedColors.textPrimary,
                        focusedLabelColor = CobaltBluePrimary,
                        unfocusedLabelColor = extendedColors.textSecondary,
                        focusedPlaceholderColor = extendedColors.textSecondary,
                        unfocusedPlaceholderColor = extendedColors.textSecondary,
                        focusedBorderColor = CobaltBluePrimary,
                        unfocusedBorderColor = extendedColors.recessedBorder,
                        focusedContainerColor = extendedColors.recessedWell,
                        unfocusedContainerColor = extendedColors.recessedWell
                    )
                )

                Spacer(modifier = Modifier.height(16.dp))

                NeonButton(
                    text = if (isSyncingEmails) "Parsing Email with Gemini..." else "Parse This Email",
                    onClick = {
                        onManualScan(manualSender, manualBody)
                        manualSender = ""
                        manualBody = ""
                    },
                    isEnabled = manualBody.isNotBlank() && !isSyncingEmails,
                    isPrimary = true,
                    modifier = Modifier.fillMaxWidth(),
                    icon = {
                        Icon(imageVector = Icons.Default.AutoAwesome, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
                    }
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // 3. Account Profile & Live Quota Card
        NeoTactileCard(
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(20.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Circular Avatar with First Initial
                    Box(
                        modifier = Modifier
                            .size(52.dp)
                            .clip(CircleShape)
                            .background(CobaltBluePrimary)
                            .border(2.dp, ElectricCyanGlow, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = firstInitial,
                            style = MaterialTheme.typography.titleLarge.copy(
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 24.sp
                            ),
                            color = Color.White
                        )
                    }

                    Spacer(modifier = Modifier.width(14.dp))

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = userEmail,
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = extendedColors.textPrimary
                        )

                        Spacer(modifier = Modifier.height(2.dp))

                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .background(if (isPro) CobaltBluePrimary else extendedColors.recessedWell)
                                .padding(horizontal = 8.dp, vertical = 3.dp)
                        ) {
                            Text(
                                text = if (isPro) "PRO TIER MEMBER" else "FREE STUDENT PLAN",
                                style = TextStyle(
                                    fontFamily = FontFamily.Monospace,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold
                                ),
                                color = if (isPro) Color.White else CobaltBluePrimary
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(20.dp))

                // Daily Scan Quota Progress
                Text(
                    text = "DAILY SCAN QUOTA",
                    style = TextStyle(fontFamily = FontFamily.Monospace, fontSize = 11.sp, fontWeight = FontWeight.Bold),
                    color = extendedColors.textSecondary
                )

                Spacer(modifier = Modifier.height(8.dp))

                NeoTactileProgressSliderBar(
                    progress = quotaProgress,
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = "$dailyScanCount / $dailyLimit scans used today · $remainingScans remaining · Resets 00:00 UTC",
                    fontSize = 12.sp,
                    color = extendedColors.textSecondary
                )

                Spacer(modifier = Modifier.height(16.dp))

                // Security & Privacy Footer
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .background(extendedColors.recessedWell)
                        .border(1.dp, extendedColors.recessedBorder, RoundedCornerShape(10.dp))
                        .padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.Shield,
                        contentDescription = null,
                        tint = StatusEmeraldSuccess,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = "Read-only OAuth permissions & Fernet encrypted token storage",
                        fontSize = 11.sp,
                        color = extendedColors.textSecondary
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))
    }
}
