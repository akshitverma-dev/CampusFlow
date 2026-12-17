package com.campusflow.app.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.Assignment
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Dashboard
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.PendingActions
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.SheetState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.campusflow.app.data.remote.TaskDto
import com.campusflow.app.ui.theme.CobaltBluePrimary
import com.campusflow.app.ui.theme.ElectricCyanGlow
import com.campusflow.app.ui.theme.LocalExtendedColors
import com.campusflow.app.ui.theme.StatusEmeraldSuccess
import com.campusflow.app.ui.theme.StatusRoseCritical

enum class NavScreen(val route: String, val title: String) {
    OVERVIEW("overview", "Overview"),
    TASKS("tasks", "My Tasks"),
    CALENDAR("calendar", "Academic Calendar"),
    SETTINGS("settings", "Settings")
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CampusFlowTopBar(
    currentScreen: NavScreen,
    isSyncingEmails: Boolean,
    urgentTasksCount: Int,
    onSyncEmails: () -> Unit,
    onOpenAlerts: () -> Unit,
    onSignOut: () -> Unit
) {
    val extendedColors = LocalExtendedColors.current
    val rotation = remember { Animatable(0f) }

    LaunchedEffect(isSyncingEmails) {
        if (isSyncingEmails) {
            rotation.animateTo(
                targetValue = 360f,
                animationSpec = infiniteRepeatable(
                    animation = tween(1000, easing = LinearEasing),
                    repeatMode = RepeatMode.Restart
                )
            )
        } else {
            rotation.snapTo(0f)
        }
    }

    // Floating Frosted Top Bar Header Sitting on Glass Stage
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .statusBarsPadding()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.End,
        verticalAlignment = Alignment.CenterVertically
    ) {

        // Right: Smoked Glass Controls Dock (Matching UI Kit)
        Box(
            modifier = Modifier
                .tactileCastShadow(
                    cornerRadius = 24.dp
                )
                .clip(RoundedCornerShape(24.dp))
                .background(Color(0xE01E2736))
                .border(
                    1.2.dp,
                    Brush.linearGradient(
                        listOf(Color.White.copy(alpha = 0.35f), Color.White.copy(alpha = 0.08f))
                    ),
                    RoundedCornerShape(24.dp)
                )
                .padding(horizontal = 10.dp, vertical = 6.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                // Sync Emails Chip with animated rotating Electric Cyan glowing ring when syncing
                Box(
                    modifier = Modifier.size(34.dp),
                    contentAlignment = Alignment.Center
                ) {
                    if (isSyncingEmails) {
                        Canvas(modifier = Modifier.size(34.dp)) {
                            drawArc(
                                color = ElectricCyanGlow,
                                startAngle = rotation.value,
                                sweepAngle = 270f,
                                useCenter = false,
                                style = Stroke(width = 2.5.dp.toPx(), cap = StrokeCap.Round)
                            )
                        }
                    }

                    Box(
                        modifier = Modifier
                            .size(28.dp)
                            .clip(CircleShape)
                            .background(if (isSyncingEmails) CobaltBluePrimary else Color.White.copy(alpha = 0.10f))
                            .neonClickGlow(
                                onClick = onSyncEmails,
                                active = isSyncingEmails,
                                cornerRadius = 14.dp
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Refresh,
                            contentDescription = "Sync Emails",
                            tint = Color.White,
                            modifier = Modifier
                                .size(15.dp)
                                .rotate(rotation.value)
                        )
                    }
                }

                // Priority Alerts Bell Chip
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.10f))
                        .neonClickGlow(
                            onClick = onOpenAlerts,
                            active = urgentTasksCount > 0,
                            cornerRadius = 17.dp
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    BadgedBox(
                        badge = {
                            if (urgentTasksCount > 0) {
                                Badge(
                                    containerColor = StatusRoseCritical,
                                    contentColor = Color.White
                                ) {
                                    Text(
                                        text = if (urgentTasksCount > 9) "9+" else urgentTasksCount.toString(),
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 10.sp
                                    )
                                }
                            }
                        }
                    ) {
                        Icon(
                            imageVector = Icons.Default.Notifications,
                            contentDescription = "Priority Alerts",
                            tint = if (urgentTasksCount > 0) StatusRoseCritical else ElectricCyanGlow,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }

                // Sign Out Chip
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.10f))
                        .neonClickGlow(
                            onClick = onSignOut,
                            cornerRadius = 17.dp
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.Logout,
                        contentDescription = "Sign Out",
                        tint = Color.White.copy(alpha = 0.85f),
                        modifier = Modifier.size(15.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun CampusFlowBottomBar(
    currentScreen: NavScreen,
    pendingTasksCount: Int,
    onNavigate: (NavScreen) -> Unit
) {
    NeoTactileDockBar {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            NavScreen.values().forEach { screen ->
                val isSelected = currentScreen == screen
                val icon = when (screen) {
                    NavScreen.OVERVIEW -> Icons.Default.Dashboard
                    NavScreen.TASKS -> Icons.Default.Assignment
                    NavScreen.CALENDAR -> Icons.Default.CalendarMonth
                    NavScreen.SETTINGS -> Icons.Default.Settings
                }

                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(20.dp))
                        .background(
                            if (isSelected) CobaltBluePrimary
                            else Color.Transparent
                        )
                        .then(
                            if (isSelected) {
                                Modifier.border(
                                    1.8.dp,
                                    ElectricCyanGlow,
                                    RoundedCornerShape(20.dp)
                                )
                            } else Modifier
                        )
                        .neonClickGlow(
                            onClick = { onNavigate(screen) },
                            active = isSelected,
                            cornerRadius = 20.dp
                        )
                        .padding(horizontal = 16.dp, vertical = 8.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        if (screen == NavScreen.TASKS && pendingTasksCount > 0) {
                            BadgedBox(
                                badge = {
                                    Badge(
                                        containerColor = ElectricCyanGlow,
                                        contentColor = Color(0xFF0F172A)
                                    ) {
                                        Text(
                                            text = if (pendingTasksCount > 99) "99+" else pendingTasksCount.toString(),
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 9.sp
                                        )
                                    }
                                }
                            ) {
                                Icon(
                                    imageVector = icon,
                                    contentDescription = screen.title,
                                    tint = if (isSelected) Color.White else Color.White.copy(alpha = 0.6f),
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        } else {
                            Icon(
                                imageVector = icon,
                                contentDescription = screen.title,
                                tint = if (isSelected) Color.White else Color.White.copy(alpha = 0.6f),
                                modifier = Modifier.size(20.dp)
                            )
                        }

                        if (isSelected) {
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = screen.title,
                                style = TextStyle(
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 12.sp
                                ),
                                color = Color.White
                            )
                        }
                    }
                }
            }
        }
    }
}

/**
 * Alerts & Courses Modal Bottom Sheet
 */
@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun AlertsBottomSheet(
    sheetState: SheetState,
    tasks: List<TaskDto>,
    onDismiss: () -> Unit
) {
    val extendedColors = LocalExtendedColors.current
    val pendingUrgentTasks = tasks.filter { it.status == "pending" && (it.urgency == "high" || it.urgency == "critical") }
    val recentTasks = tasks.take(4)
    val courseCodeCounts = tasks.mapNotNull { it.courseCode?.uppercase() }
        .filter { it.isNotBlank() }
        .groupingBy { it }
        .eachCount()

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = Color(0xE01E2736),
        contentColor = Color.White
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 12.dp)
        ) {
            Text(
                text = "Alerts & Course Hub",
                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                color = Color.White
            )

            Spacer(modifier = Modifier.height(16.dp))

            // 1. Priority Alerts
            Text(
                text = "PRIORITY ALERTS (${pendingUrgentTasks.size})",
                style = TextStyle(fontFamily = FontFamily.Monospace, fontSize = 11.sp, fontWeight = FontWeight.Bold),
                color = StatusRoseCritical
            )
            Spacer(modifier = Modifier.height(8.dp))
            if (pendingUrgentTasks.isEmpty()) {
                NeoTactileCard(
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Box(modifier = Modifier.padding(14.dp)) {
                        Text(
                            text = "🎉 All caught up! No urgent pending coursework.",
                            fontSize = 13.sp,
                            color = extendedColors.textSecondary
                        )
                    }
                }
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    pendingUrgentTasks.forEach { task ->
                        NeoTactileCard(
                            modifier = Modifier.fillMaxWidth(),
                            cyanRimGlow = true
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Default.PendingActions,
                                    contentDescription = null,
                                    tint = if (task.urgency == "critical") StatusRoseCritical else com.campusflow.app.ui.theme.StatusAmberHigh,
                                    modifier = Modifier.size(20.dp)
                                )
                                Spacer(modifier = Modifier.width(10.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = task.title,
                                        fontWeight = FontWeight.SemiBold,
                                        fontSize = 14.sp,
                                        color = extendedColors.textPrimary
                                    )
                                    if (!task.courseCode.isNullOrBlank()) {
                                        Text(
                                            text = task.courseCode.uppercase(),
                                            fontSize = 11.sp,
                                            fontFamily = FontFamily.Monospace,
                                            color = CobaltBluePrimary
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // 2. Recent Course Activity
            Text(
                text = "RECENT ACTIVITY",
                style = TextStyle(fontFamily = FontFamily.Monospace, fontSize = 11.sp, fontWeight = FontWeight.Bold),
                color = StatusEmeraldSuccess
            )
            Spacer(modifier = Modifier.height(8.dp))
            if (recentTasks.isEmpty()) {
                Text(
                    text = "No recent activity yet.",
                    fontSize = 13.sp,
                    color = Color.White.copy(alpha = 0.7f)
                )
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    recentTasks.forEach { task ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = if (task.status == "completed") Icons.Default.CheckCircle else Icons.Default.PendingActions,
                                contentDescription = null,
                                tint = if (task.status == "completed") StatusEmeraldSuccess else Color.White.copy(alpha = 0.7f),
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = task.title,
                                fontSize = 13.sp,
                                color = Color.White,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // 3. Enrolled Course Codes
            Text(
                text = "ENROLLED COURSES (${courseCodeCounts.size})",
                style = TextStyle(fontFamily = FontFamily.Monospace, fontSize = 11.sp, fontWeight = FontWeight.Bold),
                color = Color.White.copy(alpha = 0.7f)
            )
            Spacer(modifier = Modifier.height(8.dp))
            if (courseCodeCounts.isEmpty()) {
                Text(
                    text = "No courses detected yet. Scan academic emails to detect courses.",
                    fontSize = 13.sp,
                    color = Color.White.copy(alpha = 0.7f)
                )
            } else {
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    courseCodeCounts.forEach { (code, count) ->
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .background(Color.White.copy(alpha = 0.08f))
                                .border(1.dp, Color.White.copy(alpha = 0.15f), RoundedCornerShape(8.dp))
                                .padding(horizontal = 10.dp, vertical = 6.dp)
                        ) {
                            Text(
                                text = "$code ($count)",
                                fontSize = 12.sp,
                                fontFamily = FontFamily.Monospace,
                                fontWeight = FontWeight.Bold,
                                color = ElectricCyanGlow
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}

/**
 * Custom Neo-Tactile Half-Circle Gauge
 */
@Composable
fun CanvasHalfCircleGauge(
    completionRate: Float, // 0.0f to 1.0f
    modifier: Modifier = Modifier,
    trackColor: Color = Color(0xFFE1E9F4),
    gaugeColor: Color = CobaltBluePrimary,
    strokeWidth: Float = 16f
) {
    NeoTactileGlowingRing(
        progress = completionRate,
        modifier = modifier,
        isHalfCircle = true,
        strokeWidth = (strokeWidth / 2).dp,
        trackColor = trackColor
    )
}

/**
 * Custom Neo-Tactile Donut Chart
 */
@Composable
fun CanvasDonutChart(
    completionRate: Float, // 0.0f to 1.0f
    hasTasks: Boolean,
    modifier: Modifier = Modifier,
    backgroundColor: Color = Color(0xFFE1E9F4),
    progressColor: Color = CobaltBluePrimary,
    strokeWidth: Float = 22f
) {
    NeoTactileGlowingRing(
        progress = if (hasTasks) completionRate else 0f,
        modifier = modifier,
        isHalfCircle = false,
        strokeWidth = (strokeWidth / 2).dp,
        trackColor = backgroundColor
    )
}
