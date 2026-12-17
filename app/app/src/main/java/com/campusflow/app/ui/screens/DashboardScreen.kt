package com.campusflow.app.ui.screens

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.PendingActions
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.campusflow.app.data.remote.TaskDto
import com.campusflow.app.data.remote.UserDto
import com.campusflow.app.ui.components.NeoTactileCard
import com.campusflow.app.ui.components.NeoTactileGlowingRing
import com.campusflow.app.ui.components.NeonButton
import com.campusflow.app.ui.components.NeoTactileProgressSliderBar
import com.campusflow.app.ui.components.neonClickGlow
import com.campusflow.app.ui.components.LocalNeoDarkTheme
import com.campusflow.app.ui.theme.CobaltBluePrimary
import com.campusflow.app.ui.theme.ElectricCyanGlow
import com.campusflow.app.ui.theme.LocalExtendedColors
import com.campusflow.app.ui.theme.StatusEmeraldSuccess
import com.campusflow.app.ui.theme.StatusRoseCritical
import com.campusflow.app.ui.theme.StatusSlateLow
import java.text.SimpleDateFormat
import java.util.Locale
import java.util.TimeZone

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun DashboardScreen(
    tasks: List<TaskDto>,
    currentUser: UserDto?,
    isRefreshing: Boolean,
    onRefresh: () -> Unit,
    onToggleTask: (TaskDto) -> Unit,
    onNavigateToTasks: () -> Unit,
    onScanEmails: () -> Unit
) {
    val extendedColors = LocalExtendedColors.current

    val totalTasks = tasks.size
    val completedTasks = tasks.filter { it.status == "completed" }
    val pendingTasks = tasks.filter { it.status == "pending" }
    val completionRate = if (totalTasks > 0) (completedTasks.size.toFloat() / totalTasks.toFloat()) else 0f
    val completionPercent = (completionRate * 100).toInt()
    val highUrgencyCount = pendingTasks.count { it.urgency == "high" || it.urgency == "critical" }

    val courseCodeCounts = tasks.mapNotNull { it.courseCode?.uppercase() }
        .filter { it.isNotBlank() }
        .groupingBy { it }
        .eachCount()
        .toList()
        .sortedByDescending { it.second }

    PullToRefreshBox(
        isRefreshing = isRefreshing,
        onRefresh = onRefresh,
        modifier = Modifier.fillMaxSize()
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp)
        ) {
            // Hero Academic Assistant Banner
            AcademicAssistantHeroCard(
                user = currentUser,
                onScanEmails = onScanEmails
            )

            Spacer(modifier = Modifier.height(16.dp))

            Spacer(modifier = Modifier.height(16.dp))

            // Minimal Progress Grid floating directly on the Glass Stage
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    MinimalProgressKpi(
                        modifier = Modifier.weight(1f),
                        title = "PENDING",
                        value = "${pendingTasks.size}",
                        progress = if (totalTasks > 0) pendingTasks.size.toFloat() / totalTasks else 0f,
                        accentColor = extendedColors.stageAccent
                    )
                    MinimalProgressKpi(
                        modifier = Modifier.weight(1f),
                        title = "COMPLETED",
                        value = "${completedTasks.size}",
                        progress = completionRate,
                        accentColor = StatusEmeraldSuccess
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    MinimalProgressKpi(
                        modifier = Modifier.weight(1f),
                        title = "COMPLETE RATE",
                        value = "$completionPercent%",
                        progress = completionRate,
                        accentColor = extendedColors.stageAccent
                    )
                    val dueSoonProgress = if (pendingTasks.isNotEmpty()) highUrgencyCount.toFloat() / pendingTasks.size else 0f
                    MinimalProgressKpi(
                        modifier = Modifier.weight(1f),
                        title = "DUE SOON",
                        value = "$highUrgencyCount",
                        progress = dueSoonProgress,
                        accentColor = if (highUrgencyCount > 0) StatusRoseCritical else extendedColors.stageTextSecondary
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Coursework Breakdown Donut Card
            NeoTactileCard(
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Text(
                        text = "COURSEWORK BREAKDOWN",
                        style = TextStyle(fontFamily = FontFamily.Monospace, fontSize = 11.sp, fontWeight = FontWeight.Bold),
                        color = extendedColors.textSecondary
                    )
                    Spacer(modifier = Modifier.height(16.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Donut Chart
                        Box(
                            modifier = Modifier.size(120.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            NeoTactileGlowingRing(
                                progress = completionRate,
                                modifier = Modifier.size(110.dp),
                                isHalfCircle = false,
                                strokeWidth = 10.dp,
                                trackColor = extendedColors.recessedWell
                            )

                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(
                                    text = "$completionPercent%",
                                    style = MaterialTheme.typography.titleLarge.copy(
                                        fontWeight = FontWeight.ExtraBold,
                                        fontSize = 22.sp
                                    ),
                                    color = extendedColors.textPrimary
                                )
                                Text(
                                    text = when {
                                        totalTasks == 0 -> "No Tasks"
                                        completionPercent >= 70 -> "On Track"
                                        else -> "In Progress"
                                    },
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = CobaltBluePrimary
                                )
                            }
                        }

                        Spacer(modifier = Modifier.width(20.dp))

                        // Stats & Course Legend Grid
                        Column(modifier = Modifier.weight(1f)) {
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(extendedColors.recessedWell)
                                    .border(1.dp, extendedColors.recessedBorder, RoundedCornerShape(8.dp))
                                    .padding(horizontal = 10.dp, vertical = 6.dp)
                            ) {
                                Text(
                                    text = "$totalTasks Total Tasks Ingested",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = extendedColors.textPrimary
                                )
                            }

                            Spacer(modifier = Modifier.height(12.dp))

                            if (courseCodeCounts.isEmpty()) {
                                Text(
                                    text = "No course codes detected yet.",
                                    fontSize = 12.sp,
                                    color = extendedColors.textSecondary
                                )
                            } else {
                                FlowRow(
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    courseCodeCounts.take(4).forEach { (code, count) ->
                                        Box(
                                            modifier = Modifier
                                                .clip(RoundedCornerShape(6.dp))
                                                .background(extendedColors.recessedWell)
                                                .border(1.dp, extendedColors.recessedBorder, RoundedCornerShape(6.dp))
                                                .padding(horizontal = 8.dp, vertical = 4.dp)
                                        ) {
                                            Text(
                                                text = "$code: $count",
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
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Task Completion Momentum Card
            NeoTactileCard(
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "COMPLETION MOMENTUM",
                            style = TextStyle(fontFamily = FontFamily.Monospace, fontSize = 11.sp, fontWeight = FontWeight.Bold),
                            color = extendedColors.textSecondary
                        )

                        Text(
                            text = "${completedTasks.size} / $totalTasks Done",
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp,
                            color = CobaltBluePrimary
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    NeoTactileProgressSliderBar(
                        progress = completionRate,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Recent Coursework Card
            NeoTactileCard(
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "RECENT COURSEWORK",
                            style = TextStyle(fontFamily = FontFamily.Monospace, fontSize = 11.sp, fontWeight = FontWeight.Bold),
                            color = extendedColors.textSecondary
                        )

                        Row(
                            modifier = Modifier.neonClickGlow(onClick = onNavigateToTasks, cornerRadius = 12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Manage all tasks",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = CobaltBluePrimary
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                                contentDescription = null,
                                tint = CobaltBluePrimary,
                                modifier = Modifier.size(14.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    if (tasks.isEmpty()) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 16.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "No tasks yet. Sync academic emails to populate your workflow!",
                                fontSize = 13.sp,
                                color = extendedColors.textSecondary
                            )
                        }
                    } else {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            tasks.take(4).forEach { task ->
                                RecentTaskRow(
                                    task = task,
                                    onToggle = { onToggleTask(task) }
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}

@Composable
private fun AcademicAssistantHeroCard(
    user: UserDto?,
    onScanEmails: () -> Unit
) {
    val extendedColors = LocalExtendedColors.current
    val isPro = user?.tier?.lowercase() == "pro"

    NeoTactileCard(
        modifier = Modifier.fillMaxWidth(),
        cyanRimGlow = true
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.AutoAwesome,
                        contentDescription = null,
                        tint = CobaltBluePrimary,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "ACADEMIC ASSISTANT",
                        style = TextStyle(
                            fontFamily = FontFamily.Monospace,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold
                        ),
                        color = CobaltBluePrimary
                    )
                }

                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(6.dp))
                        .background(if (isPro) CobaltBluePrimary else extendedColors.recessedWell)
                        .padding(horizontal = 8.dp, vertical = 3.dp)
                ) {
                    Text(
                        text = if (isPro) "PRO MEMBER" else "STUDENT PLAN",
                        style = TextStyle(
                            fontFamily = FontFamily.Monospace,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold
                        ),
                        color = if (isPro) Color.White else CobaltBluePrimary
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = "Instant Inbox Dissection",
                style = MaterialTheme.typography.titleLarge.copy(
                    fontWeight = FontWeight.Bold,
                    fontSize = 20.sp
                ),
                color = extendedColors.textPrimary
            )

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = "Sync incoming professor emails to extract assignment deadlines, course codes, and exam dates automatically.",
                fontSize = 13.sp,
                lineHeight = 18.sp,
                color = extendedColors.textSecondary
            )

            Spacer(modifier = Modifier.height(16.dp))

            NeonButton(
                text = "Scan Academic Emails",
                onClick = onScanEmails,
                isPrimary = true,
                modifier = Modifier.fillMaxWidth(),
                icon = {
                    Icon(
                        imageVector = Icons.Default.AutoAwesome,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(16.dp)
                    )
                }
            )
        }
    }
}

@Composable
private fun MinimalProgressKpi(
    modifier: Modifier = Modifier,
    title: String,
    value: String,
    progress: Float,
    accentColor: Color
) {
    val extendedColors = LocalExtendedColors.current
    val titleTextColor = extendedColors.stageTextPrimary

    Column(
        modifier = modifier.padding(vertical = 6.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Bottom
        ) {
            Text(
                text = title,
                style = TextStyle(fontFamily = FontFamily.Monospace, fontSize = 10.sp, fontWeight = FontWeight.Bold),
                color = accentColor
            )
            Text(
                text = value,
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = titleTextColor
            )
        }
        NeoTactileProgressSliderBar(
            progress = progress,
            modifier = Modifier.fillMaxWidth()
        )
    }
}



@Composable
private fun RecentTaskRow(
    task: TaskDto,
    onToggle: () -> Unit
) {
    val extendedColors = LocalExtendedColors.current
    val isCompleted = task.status == "completed"

    val urgencyColor = when (task.urgency.lowercase()) {
        "critical" -> StatusRoseCritical
        "high" -> com.campusflow.app.ui.theme.StatusAmberHigh
        "low" -> StatusSlateLow
        else -> CobaltBluePrimary
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(extendedColors.recessedWell)
            .border(1.dp, extendedColors.recessedBorder, RoundedCornerShape(12.dp))
            .neonClickGlow(onClick = onToggle, active = isCompleted, cornerRadius = 12.dp)
            .padding(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Raised 3D checkable square
        Box(
            modifier = Modifier
                .size(24.dp)
                .clip(RoundedCornerShape(6.dp))
                .background(if (isCompleted) CobaltBluePrimary else Color.White)
                .border(
                    1.5.dp,
                    if (isCompleted) ElectricCyanGlow else extendedColors.recessedBorder,
                    RoundedCornerShape(6.dp)
                ),
            contentAlignment = Alignment.Center
        ) {
            if (isCompleted) {
                Icon(
                    imageVector = Icons.Default.Check,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(14.dp)
                )
            }
        }

        Spacer(modifier = Modifier.width(10.dp))

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = task.title,
                fontWeight = FontWeight.SemiBold,
                fontSize = 14.sp,
                style = if (isCompleted) TextStyle(textDecoration = androidx.compose.ui.text.style.TextDecoration.LineThrough) else TextStyle.Default,
                color = if (isCompleted) extendedColors.textSecondary else extendedColors.textPrimary
            )

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                if (!task.courseCode.isNullOrBlank()) {
                    Text(
                        text = task.courseCode.uppercase(),
                        fontSize = 11.sp,
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.Bold,
                        color = CobaltBluePrimary
                    )
                }

                if (!task.dueDate.isNullOrBlank()) {
                    Text(
                        text = formatDueDateShort(task.dueDate),
                        fontSize = 11.sp,
                        color = extendedColors.textSecondary
                    )
                }
            }
        }

        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(6.dp))
                .background(urgencyColor.copy(alpha = 0.15f))
                .padding(horizontal = 8.dp, vertical = 3.dp)
        ) {
            Text(
                text = task.urgency.uppercase(),
                style = TextStyle(fontFamily = FontFamily.Monospace, fontSize = 9.sp, fontWeight = FontWeight.Bold),
                color = urgencyColor
            )
        }
    }
}

private fun formatDueDateShort(isoDate: String): String {
    return try {
        val inputFormat = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss", Locale.US)
        inputFormat.timeZone = TimeZone.getTimeZone("UTC")
        val date = inputFormat.parse(isoDate.take(19)) ?: return isoDate
        val outputFormat = SimpleDateFormat("MMM d, h:mm a", Locale.US)
        outputFormat.format(date)
    } catch (e: Exception) {
        isoDate
    }
}
