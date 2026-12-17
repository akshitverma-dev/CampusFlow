package com.campusflow.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Event
import androidx.compose.material.icons.filled.Today
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.campusflow.app.data.remote.EventDto
import com.campusflow.app.data.remote.TaskDto
import com.campusflow.app.ui.components.NeoTactileCard
import com.campusflow.app.ui.components.NeonButton
import com.campusflow.app.ui.components.neonClickGlow
import com.campusflow.app.ui.theme.CobaltBluePrimary
import com.campusflow.app.ui.theme.ElectricCyanGlow
import com.campusflow.app.ui.theme.LocalExtendedColors
import com.campusflow.app.ui.theme.StatusRoseCritical
import com.campusflow.app.ui.theme.StatusSlateLow
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

data class CalendarDayItem(
    val date: Date,
    val dayOfMonth: Int,
    val isCurrentMonth: Boolean,
    val isToday: Boolean,
    val dateString: String // "yyyy-MM-dd"
)

sealed class UnifiedCalendarItem {
    data class TaskItem(val task: TaskDto) : UnifiedCalendarItem()
    data class EventItem(val event: EventDto) : UnifiedCalendarItem()
}

@Composable
fun CalendarScreen(
    tasks: List<TaskDto>,
    events: List<EventDto>,
    onToggleTask: (TaskDto) -> Unit
) {
    val extendedColors = LocalExtendedColors.current
    var selectedViewTab by remember { mutableIntStateOf(0) } // 0 = Month, 1 = Agenda
    var currentMonthCalendar by remember { mutableStateOf(Calendar.getInstance()) }
    var selectedDateString by remember {
        mutableStateOf(SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date()))
    }

    val monthYearTitle = remember(currentMonthCalendar) {
        val format = SimpleDateFormat("MMMM yyyy", Locale.US)
        format.format(currentMonthCalendar.time)
    }

    // Build days grid for month view
    val gridDays = remember(currentMonthCalendar) {
        buildMonthGrid(currentMonthCalendar)
    }

    // Map tasks and events by date "yyyy-MM-dd"
    val itemsByDate = remember(tasks, events) {
        val map = mutableMapOf<String, MutableList<UnifiedCalendarItem>>()

        tasks.forEach { task ->
            if (!task.dueDate.isNullOrBlank()) {
                val dateStr = task.dueDate.take(10) // "yyyy-MM-dd"
                map.getOrPut(dateStr) { mutableListOf() }.add(UnifiedCalendarItem.TaskItem(task))
            }
        }

        events.forEach { event ->
            val dateStr = event.eventDate.take(10)
            map.getOrPut(dateStr) { mutableListOf() }.add(UnifiedCalendarItem.EventItem(event))
        }

        map
    }

    val selectedDayItems = itemsByDate[selectedDateString] ?: emptyList()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        // Month / Agenda View Toggle Header
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Academic Calendar",
                style = MaterialTheme.typography.titleLarge.copy(
                    fontWeight = FontWeight.Bold,
                    fontSize = 22.sp
                ),
                color = extendedColors.stageTextPrimary
            )

            // Segmented Cobalt/Frosted Pill Switcher
            Row(
                modifier = Modifier
                    .width(180.dp)
                    .clip(RoundedCornerShape(50))
                    .background(extendedColors.recessedWell)
                    .border(1.dp, extendedColors.recessedBorder, RoundedCornerShape(50))
                    .padding(3.dp),
                horizontalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(50))
                        .background(if (selectedViewTab == 0) CobaltBluePrimary else Color.Transparent)
                        .neonClickGlow(
                            onClick = { selectedViewTab = 0 },
                            active = selectedViewTab == 0,
                            cornerRadius = 25.dp
                        )
                        .padding(vertical = 6.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text("Month", fontWeight = FontWeight.Bold, fontSize = 12.sp, color = if (selectedViewTab == 0) Color.White else extendedColors.textSecondary)
                }

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(50))
                        .background(if (selectedViewTab == 1) CobaltBluePrimary else Color.Transparent)
                        .neonClickGlow(
                            onClick = { selectedViewTab = 1 },
                            active = selectedViewTab == 1,
                            cornerRadius = 25.dp
                        )
                        .padding(vertical = 6.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text("Agenda", fontWeight = FontWeight.Bold, fontSize = 12.sp, color = if (selectedViewTab == 1) Color.White else extendedColors.textSecondary)
                }
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // Month Navigation Header & Today Button
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                modifier = Modifier.weight(1f),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = {
                        val cal = currentMonthCalendar.clone() as Calendar
                        cal.add(Calendar.MONTH, -1)
                        currentMonthCalendar = cal
                    },
                    modifier = Modifier.neonClickGlow(
                        onClick = {
                            val cal = currentMonthCalendar.clone() as Calendar
                            cal.add(Calendar.MONTH, -1)
                            currentMonthCalendar = cal
                        },
                        cornerRadius = 20.dp
                    )
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.KeyboardArrowLeft,
                        contentDescription = "Previous Month",
                        tint = extendedColors.stageAccent
                    )
                }

                Text(
                    text = monthYearTitle,
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold, fontSize = 18.sp),
                    color = extendedColors.stageTextPrimary
                )

                IconButton(
                    onClick = {
                        val cal = currentMonthCalendar.clone() as Calendar
                        cal.add(Calendar.MONTH, 1)
                        currentMonthCalendar = cal
                    },
                    modifier = Modifier.neonClickGlow(
                        onClick = {
                            val cal = currentMonthCalendar.clone() as Calendar
                            cal.add(Calendar.MONTH, 1)
                            currentMonthCalendar = cal
                        },
                        cornerRadius = 20.dp
                    )
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                        contentDescription = "Next Month",
                        tint = extendedColors.stageAccent
                    )
                }
            }

            NeonButton(
                text = "Today",
                onClick = {
                    currentMonthCalendar = Calendar.getInstance()
                    selectedDateString = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())
                },
                isPrimary = false,
                icon = {
                    Icon(imageVector = Icons.Default.Today, contentDescription = null, modifier = Modifier.size(14.dp), tint = CobaltBluePrimary)
                }
            )
        }

        // Color Legend Row
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(10.dp)
                        .clip(CircleShape)
                        .background(CobaltBluePrimary)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text("Coursework Tasks", fontSize = 11.sp, color = extendedColors.stageTextSecondary)
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(10.dp)
                        .clip(CircleShape)
                        .background(ElectricCyanGlow)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text("University Events & Exams", fontSize = 11.sp, color = extendedColors.stageTextSecondary)
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        if (selectedViewTab == 0) {
            // --- Monthly Grid View inside NeoTactileCard ---
            NeoTactileCard(
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    // Day names header (Sun, Mon, Tue, ...)
                    Row(modifier = Modifier.fillMaxWidth()) {
                        listOf("Sun", "Mon", "Tue", "Wed", "Thu", "Fri", "Sat").forEach { dayName ->
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .padding(vertical = 4.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = dayName,
                                    style = TextStyle(fontFamily = FontFamily.Monospace, fontSize = 11.sp, fontWeight = FontWeight.Bold),
                                    color = extendedColors.textSecondary
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(6.dp))

                    // 7-column calendar grid
                    val rows = gridDays.chunked(7)
                    rows.forEach { week ->
                        Row(modifier = Modifier.fillMaxWidth()) {
                            week.forEach { dayItem ->
                                val isSelected = dayItem.dateString == selectedDateString
                                val dayItems = itemsByDate[dayItem.dateString] ?: emptyList()
                                val hasTasks = dayItems.any { it is UnifiedCalendarItem.TaskItem }
                                val hasEvents = dayItems.any { it is UnifiedCalendarItem.EventItem }

                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .aspectRatio(1f)
                                        .padding(2.dp)
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(
                                            when {
                                                isSelected -> CobaltBluePrimary
                                                dayItem.isToday -> ElectricCyanGlow.copy(alpha = 0.20f)
                                                !dayItem.isCurrentMonth -> Color.Transparent
                                                else -> extendedColors.recessedWell
                                            }
                                        )
                                        .then(
                                            if (isSelected) {
                                                Modifier.shadow(6.dp, RoundedCornerShape(10.dp), ambientColor = CobaltBluePrimary)
                                            } else Modifier
                                        )
                                        .border(
                                            1.5.dp,
                                            when {
                                                isSelected -> ElectricCyanGlow
                                                dayItem.isToday -> ElectricCyanGlow // Luminous Cyan ring highlight for today!
                                                else -> Color.Transparent
                                            },
                                            RoundedCornerShape(10.dp)
                                        )
                                        .neonClickGlow(
                                            onClick = { selectedDateString = dayItem.dateString },
                                            active = isSelected,
                                            cornerRadius = 10.dp
                                        ),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                        Text(
                                            text = "${dayItem.dayOfMonth}",
                                            fontWeight = if (dayItem.isToday || isSelected) FontWeight.Bold else FontWeight.Normal,
                                            fontSize = 12.sp,
                                            color = when {
                                                isSelected -> Color.White
                                                !dayItem.isCurrentMonth -> extendedColors.textSecondary.copy(alpha = 0.4f)
                                                else -> extendedColors.textPrimary
                                            }
                                        )

                                        if (hasTasks || hasEvents) {
                                            Spacer(modifier = Modifier.height(2.dp))
                                            Row(horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                                                if (hasTasks) {
                                                    Box(
                                                        modifier = Modifier
                                                            .size(5.dp)
                                                            .clip(CircleShape)
                                                            .background(if (isSelected) Color.White else CobaltBluePrimary)
                                                    )
                                                }
                                                if (hasEvents) {
                                                    Box(
                                                        modifier = Modifier
                                                            .size(5.dp)
                                                            .clip(CircleShape)
                                                            .background(if (isSelected) Color.White else ElectricCyanGlow)
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Selected Day Agenda List Header
            Text(
                text = "AGENDA FOR $selectedDateString (${selectedDayItems.size})",
                style = TextStyle(fontFamily = FontFamily.Monospace, fontSize = 11.sp, fontWeight = FontWeight.Bold),
                color = extendedColors.stageTextSecondary
            )

            Spacer(modifier = Modifier.height(8.dp))

            if (selectedDayItems.isEmpty()) {
                NeoTactileCard(
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "No tasks or events scheduled for this date.",
                            fontSize = 13.sp,
                            color = extendedColors.textSecondary
                        )
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(selectedDayItems) { item ->
                        when (item) {
                            is UnifiedCalendarItem.TaskItem -> CalendarTaskAgendaCard(task = item.task, onToggle = { onToggleTask(item.task) })
                            is UnifiedCalendarItem.EventItem -> CalendarEventAgendaCard(event = item.event)
                        }
                    }
                }
            }
        } else {
            // --- Complete Agenda List View ---
            val allAgendaDates = itemsByDate.keys.sorted()

            if (allAgendaDates.isEmpty()) {
                NeoTactileCard(
                    modifier = Modifier.fillMaxSize()
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(24.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "No scheduled tasks or events in calendar.",
                            fontSize = 14.sp,
                            color = extendedColors.textSecondary
                        )
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    allAgendaDates.forEach { dateStr ->
                        val dayItems = itemsByDate[dateStr] ?: emptyList()
                        item {
                            Text(
                                text = dateStr,
                                style = TextStyle(fontFamily = FontFamily.Monospace, fontSize = 12.sp, fontWeight = FontWeight.Bold),
                                color = extendedColors.stageAccent
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                dayItems.forEach { item ->
                                    when (item) {
                                        is UnifiedCalendarItem.TaskItem -> CalendarTaskAgendaCard(task = item.task, onToggle = { onToggleTask(item.task) })
                                        is UnifiedCalendarItem.EventItem -> CalendarEventAgendaCard(event = item.event)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CalendarTaskAgendaCard(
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

    NeoTactileCard(
        modifier = Modifier.fillMaxWidth(),
        onClick = onToggle
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Tactile 3D rounded square checkbox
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
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                    style = if (isCompleted) TextStyle(textDecoration = androidx.compose.ui.text.style.TextDecoration.LineThrough) else TextStyle.Default,
                    color = if (isCompleted) extendedColors.textSecondary else extendedColors.textPrimary
                )

                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    if (!task.courseCode.isNullOrBlank()) {
                        Text(
                            text = task.courseCode.uppercase(),
                            fontSize = 11.sp,
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.Bold,
                            color = CobaltBluePrimary
                        )
                    }
                    Text(
                        text = "Coursework Task",
                        fontSize = 11.sp,
                        color = extendedColors.textSecondary
                    )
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
}

@Composable
private fun CalendarEventAgendaCard(
    event: EventDto
) {
    val extendedColors = LocalExtendedColors.current

    NeoTactileCard(
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(32.dp)
                    .clip(CircleShape)
                    .background(ElectricCyanGlow.copy(alpha = 0.15f))
                    .border(1.dp, ElectricCyanGlow.copy(alpha = 0.4f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Event,
                    contentDescription = null,
                    tint = CobaltBluePrimary,
                    modifier = Modifier.size(16.dp)
                )
            }

            Spacer(modifier = Modifier.width(10.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = event.eventName,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                    color = extendedColors.textPrimary
                )

                Text(
                    text = if (!event.location.isNullOrBlank()) "📍 ${event.location}" else "University Calendar Event",
                    fontSize = 11.sp,
                    color = extendedColors.textSecondary
                )
            }
        }
    }
}

private fun buildMonthGrid(monthCalendar: Calendar): List<CalendarDayItem> {
    val days = mutableListOf<CalendarDayItem>()
    val cal = monthCalendar.clone() as Calendar
    cal.set(Calendar.DAY_OF_MONTH, 1)

    val currentMonth = cal.get(Calendar.MONTH)
    val dayOfWeek = cal.get(Calendar.DAY_OF_WEEK) // 1 = Sun, 2 = Mon, ...

    // Trailing days from previous month
    cal.add(Calendar.DAY_OF_MONTH, -(dayOfWeek - 1))

    val todayStr = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())
    val dateFormat = SimpleDateFormat("yyyy-MM-dd", Locale.US)

    repeat(35) { // 5 weeks grid
        val date = cal.time
        val dateStr = dateFormat.format(date)
        val isCurMonth = cal.get(Calendar.MONTH) == currentMonth

        days.add(
            CalendarDayItem(
                date = date,
                dayOfMonth = cal.get(Calendar.DAY_OF_MONTH),
                isCurrentMonth = isCurMonth,
                isToday = dateStr == todayStr,
                dateString = dateStr
            )
        )
        cal.add(Calendar.DAY_OF_MONTH, 1)
    }

    return days
}
