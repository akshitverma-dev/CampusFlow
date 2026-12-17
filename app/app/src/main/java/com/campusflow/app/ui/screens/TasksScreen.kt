package com.campusflow.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Event
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimePicker
import androidx.compose.material3.TimePickerDefaults
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.campusflow.app.data.remote.TaskDto
import com.campusflow.app.ui.components.LocalNeoDarkTheme
import com.campusflow.app.ui.components.NeoTactileCard
import com.campusflow.app.ui.components.NeonButton
import com.campusflow.app.ui.components.neonClickGlow
import com.campusflow.app.ui.theme.CobaltBluePrimary
import com.campusflow.app.ui.theme.DockContainerBackground
import com.campusflow.app.ui.theme.ElectricCyanGlow
import com.campusflow.app.ui.theme.LocalExtendedColors
import com.campusflow.app.ui.theme.StatusRoseCritical
import com.campusflow.app.ui.theme.StatusSlateLow
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import java.util.TimeZone

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TasksScreen(
    tasks: List<TaskDto>,
    isLoading: Boolean,
    onToggleTask: (TaskDto) -> Unit,
    onDeleteTask: (Int) -> Unit,
    onCreateTask: (String, String?, String?, String?, String) -> Unit,
    onScanEmails: () -> Unit
) {
    val extendedColors = LocalExtendedColors.current
    var searchQuery by remember { mutableStateOf("") }
    var selectedStatusTab by remember { mutableIntStateOf(0) } // 0 = All, 1 = Active, 2 = Done
    var selectedCourseFilter by remember { mutableStateOf("ALL") }
    var showCreateSheet by remember { mutableStateOf(false) }

    // Dynamic unique course codes
    val uniqueCourseCodes = remember(tasks) {
        listOf("ALL") + tasks.mapNotNull { it.courseCode?.uppercase() }
            .filter { it.isNotBlank() }
            .distinct()
            .sorted()
    }

    // Filter tasks
    val filteredTasks = tasks.filter { task ->
        // Status filter
        val matchesStatus = when (selectedStatusTab) {
            1 -> task.status == "pending"
            2 -> task.status == "completed"
            else -> true
        }
        // Course filter
        val matchesCourse = if (selectedCourseFilter == "ALL") true else task.courseCode?.equals(selectedCourseFilter, ignoreCase = true) == true
        // Search filter
        val matchesSearch = searchQuery.isBlank() ||
                task.title.contains(searchQuery, ignoreCase = true) ||
                (task.description?.contains(searchQuery, ignoreCase = true) == true) ||
                (task.courseCode?.contains(searchQuery, ignoreCase = true) == true)

        matchesStatus && matchesCourse && matchesSearch
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        // Header with Frosted "Add Task" pill button and Cobalt "Scan Emails" pill button
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Coursework (${filteredTasks.size})",
                style = MaterialTheme.typography.titleLarge.copy(
                    fontWeight = FontWeight.Bold,
                    fontSize = 22.sp
                ),
                color = extendedColors.stageTextPrimary
            )

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                NeonButton(
                    text = "Add Task",
                    onClick = { showCreateSheet = true },
                    isPrimary = false,
                    alphaMultiplier = 0f,
                    height = 36.dp,
                    icon = {
                        Icon(imageVector = Icons.Default.Add, contentDescription = null, tint = extendedColors.textPrimary, modifier = Modifier.size(14.dp))
                    }
                )

                NeonButton(
                    text = "Scan Emails",
                    onClick = onScanEmails,
                    isPrimary = true,
                    icon = {
                        Icon(imageVector = Icons.Default.AutoAwesome, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                    }
                )
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // Recessed Search Bar
        OutlinedTextField(
            value = searchQuery,
            onValueChange = { searchQuery = it },
            placeholder = { Text("Search by title, details, or course code...") },
            singleLine = true,
            leadingIcon = {
                Icon(imageVector = Icons.Default.Search, contentDescription = null, tint = CobaltBluePrimary)
            },
            trailingIcon = {
                if (searchQuery.isNotEmpty()) {
                    IconButton(onClick = { searchQuery = "" }) {
                        Icon(imageVector = Icons.Default.Clear, contentDescription = "Clear search", tint = extendedColors.textSecondary)
                    }
                }
            },
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(14.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedTextColor = extendedColors.textPrimary,
                unfocusedTextColor = extendedColors.textPrimary,
                focusedPlaceholderColor = extendedColors.textSecondary,
                unfocusedPlaceholderColor = extendedColors.textSecondary,
                focusedBorderColor = CobaltBluePrimary,
                unfocusedBorderColor = extendedColors.recessedBorder,
                focusedContainerColor = extendedColors.recessedWell,
                unfocusedContainerColor = extendedColors.recessedWell
            )
        )

        Spacer(modifier = Modifier.height(14.dp))

        // Cobalt/Frosted Segmented Pill Switcher Tabs (All / Active / Done)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(50))
                .background(extendedColors.recessedWell)
                .border(1.dp, extendedColors.recessedBorder, RoundedCornerShape(50))
                .padding(4.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            val pendingCount = tasks.count { it.status == "pending" }
            val completedCount = tasks.count { it.status == "completed" }

            Box(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(50))
                    .background(if (selectedStatusTab == 0) CobaltBluePrimary else Color.Transparent)
                    .neonClickGlow(
                        onClick = { selectedStatusTab = 0 },
                        active = selectedStatusTab == 0,
                        cornerRadius = 25.dp
                    )
                    .padding(vertical = 8.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "All (${tasks.size})",
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp,
                    color = if (selectedStatusTab == 0) Color.White else extendedColors.textSecondary
                )
            }

            Box(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(50))
                    .background(if (selectedStatusTab == 1) CobaltBluePrimary else Color.Transparent)
                    .neonClickGlow(
                        onClick = { selectedStatusTab = 1 },
                        active = selectedStatusTab == 1,
                        cornerRadius = 25.dp
                    )
                    .padding(vertical = 8.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "Active ($pendingCount)",
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp,
                    color = if (selectedStatusTab == 1) Color.White else extendedColors.textSecondary
                )
            }

            Box(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(50))
                    .background(if (selectedStatusTab == 2) CobaltBluePrimary else Color.Transparent)
                    .neonClickGlow(
                        onClick = { selectedStatusTab = 2 },
                        active = selectedStatusTab == 2,
                        cornerRadius = 25.dp
                    )
                    .padding(vertical = 8.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "Done ($completedCount)",
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp,
                    color = if (selectedStatusTab == 2) Color.White else extendedColors.textSecondary
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Course Code Filter Chips
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            uniqueCourseCodes.forEach { code ->
                val isSelected = selectedCourseFilter.equals(code, ignoreCase = true)
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(20.dp))
                        .background(if (isSelected) CobaltBluePrimary else extendedColors.recessedWell)
                        .border(
                            1.dp,
                            if (isSelected) ElectricCyanGlow else extendedColors.recessedBorder,
                            RoundedCornerShape(20.dp)
                        )
                        .neonClickGlow(
                            onClick = { selectedCourseFilter = code },
                            active = isSelected,
                            cornerRadius = 20.dp
                        )
                        .padding(horizontal = 14.dp, vertical = 7.dp)
                ) {
                    Text(
                        text = code,
                        style = TextStyle(
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.Bold,
                            fontSize = 11.sp
                        ),
                        color = if (isSelected) Color.White else extendedColors.textPrimary
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Task List / Empty State
        if (filteredTasks.isEmpty()) {
            NeoTactileCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.CheckCircle,
                        contentDescription = null,
                        tint = CobaltBluePrimary,
                        modifier = Modifier.size(48.dp)
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = if (searchQuery.isNotEmpty()) "No tasks match your search filter." else "No tasks found in this view.",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = extendedColors.textPrimary
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "Sync your academic email inbox to extract coursework and deadlines automatically.",
                        fontSize = 13.sp,
                        color = extendedColors.textSecondary,
                        textAlign = androidx.compose.ui.text.style.TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    NeonButton(
                        text = "Scan Academic Emails",
                        onClick = onScanEmails,
                        isPrimary = true,
                        icon = {
                            Icon(imageVector = Icons.Default.AutoAwesome, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                        }
                    )
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(filteredTasks, key = { it.id }) { task ->
                    TaskCardRow(
                        task = task,
                        onToggle = { onToggleTask(task) },
                        onDelete = { onDeleteTask(task.id) }
                    )
                }
            }
        }
    }

    // Create New Task Sheet / Dialog
    if (showCreateSheet) {
        CreateTaskBottomSheet(
            isLoading = isLoading,
            onCreateTask = { title, desc, course, due, urgency ->
                onCreateTask(title, desc, course, due, urgency)
                showCreateSheet = false
            },
            onDismiss = { showCreateSheet = false }
        )
    }
}

@Composable
private fun TaskCardRow(
    task: TaskDto,
    onToggle: () -> Unit,
    onDelete: () -> Unit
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
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.Top
        ) {
            // Tactile 3D rounded square checkbox
            Box(
                modifier = Modifier
                    .size(26.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(if (isCompleted) CobaltBluePrimary else Color.White)
                    .border(
                        1.5.dp,
                        if (isCompleted) ElectricCyanGlow else extendedColors.recessedBorder,
                        RoundedCornerShape(8.dp)
                    )
                    .neonClickGlow(
                        onClick = onToggle,
                        active = isCompleted,
                        cornerRadius = 8.dp
                    ),
                contentAlignment = Alignment.Center
            ) {
                if (isCompleted) {
                    Icon(
                        imageVector = Icons.Default.Check,
                        contentDescription = "Completed",
                        tint = Color.White,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                // Title
                Text(
                    text = task.title,
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp,
                    style = if (isCompleted) TextStyle(textDecoration = androidx.compose.ui.text.style.TextDecoration.LineThrough) else TextStyle.Default,
                    color = if (isCompleted) extendedColors.textSecondary else extendedColors.textPrimary
                )

                if (!task.description.isNullOrBlank()) {
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = task.description,
                        fontSize = 13.sp,
                        color = extendedColors.textSecondary,
                        lineHeight = 17.sp
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    if (!task.courseCode.isNullOrBlank()) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .background(extendedColors.recessedWell)
                                .border(1.dp, extendedColors.recessedBorder, RoundedCornerShape(6.dp))
                                .padding(horizontal = 8.dp, vertical = 3.dp)
                        ) {
                            Text(
                                text = task.courseCode.uppercase(),
                                style = TextStyle(
                                    fontFamily = FontFamily.Monospace,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold
                                ),
                                color = CobaltBluePrimary
                            )
                        }
                    }

                    if (!task.dueDate.isNullOrBlank()) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.Event,
                                contentDescription = null,
                                tint = extendedColors.textSecondary,
                                modifier = Modifier.size(12.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = formatDueDateLong(task.dueDate),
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
                            style = TextStyle(
                                fontFamily = FontFamily.Monospace,
                                fontSize = 9.sp,
                                fontWeight = FontWeight.Bold
                            ),
                            color = urgencyColor
                        )
                    }
                }
            }

            // Delete Button
            IconButton(
                onClick = onDelete,
                modifier = Modifier
                    .size(32.dp)
                    .neonClickGlow(onClick = onDelete, cornerRadius = 16.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Delete,
                    contentDescription = "Delete task",
                    tint = extendedColors.textSecondary,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun CreateTaskBottomSheet(
    isLoading: Boolean,
    onCreateTask: (String, String?, String?, String?, String) -> Unit,
    onDismiss: () -> Unit
) {
    val isDark = LocalNeoDarkTheme.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val darkSheetFieldColors = OutlinedTextFieldDefaults.colors(
        focusedTextColor = Color.White,
        unfocusedTextColor = Color.White,
        focusedLabelColor = ElectricCyanGlow,
        unfocusedLabelColor = Color.White.copy(alpha = 0.75f),
        focusedPlaceholderColor = Color.White.copy(alpha = 0.55f),
        unfocusedPlaceholderColor = Color.White.copy(alpha = 0.55f),
        focusedTrailingIconColor = ElectricCyanGlow,
        unfocusedTrailingIconColor = Color.White.copy(alpha = 0.75f),
        focusedBorderColor = ElectricCyanGlow,
        unfocusedBorderColor = Color.White.copy(alpha = 0.28f),
        focusedContainerColor = Color(0xFF141B26),
        unfocusedContainerColor = Color(0xFF141B26)
    )

    var title by remember { mutableStateOf("") }
    var courseCode by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var urgency by remember { mutableStateOf("normal") }
    var isUrgencyExpanded by remember { mutableStateOf(false) }

    var selectedCalendar by remember { mutableStateOf<Calendar?>(null) }
    var showDatePicker by remember { mutableStateOf(false) }
    var showTimePicker by remember { mutableStateOf(false) }

    val urgencyOptions = listOf("low", "normal", "high", "critical")

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = DockContainerBackground,
        contentColor = Color.White
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp, vertical = 12.dp)
        ) {
            Text(
                text = "Add New Coursework Task",
                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                color = Color.White
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Task Title *
            OutlinedTextField(
                value = title,
                onValueChange = { title = it },
                label = { Text("Task Title *") },
                placeholder = { Text("e.g. CS 301 Midterm Prep") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                colors = darkSheetFieldColors
            )

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Course Code (auto-uppercased)
                OutlinedTextField(
                    value = courseCode,
                    onValueChange = { courseCode = it.uppercase() },
                    label = { Text("Course Code") },
                    placeholder = { Text("CS301") },
                    singleLine = true,
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(14.dp),
                    colors = darkSheetFieldColors
                )

                // Urgency Dropdown
                ExposedDropdownMenuBox(
                    expanded = isUrgencyExpanded,
                    onExpandedChange = { isUrgencyExpanded = !isUrgencyExpanded },
                    modifier = Modifier.weight(1f)
                ) {
                    OutlinedTextField(
                        value = urgency.uppercase(),
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Urgency") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = isUrgencyExpanded) },
                        modifier = Modifier.menuAnchor(),
                        shape = RoundedCornerShape(14.dp),
                        colors = darkSheetFieldColors
                    )

                    ExposedDropdownMenu(
                        expanded = isUrgencyExpanded,
                        onDismissRequest = { isUrgencyExpanded = false }
                    ) {
                        urgencyOptions.forEach { option ->
                            DropdownMenuItem(
                                text = { Text(option.uppercase(), fontWeight = FontWeight.Bold) },
                                onClick = {
                                    urgency = option
                                    isUrgencyExpanded = false
                                }
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Due Date / Time Selector Button
            OutlinedButton(
                onClick = { showDatePicker = true },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .neonClickGlow(onClick = { showDatePicker = true }, cornerRadius = 14.dp),
                shape = RoundedCornerShape(14.dp),
                border = androidx.compose.foundation.BorderStroke(1.dp, Color.White.copy(alpha = 0.28f))
            ) {
                Icon(
                    imageVector = Icons.Default.Event,
                    contentDescription = null,
                    tint = ElectricCyanGlow,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = selectedCalendar?.let {
                        val format = SimpleDateFormat("MMM d, yyyy 'at' h:mm a", Locale.US)
                        format.format(it.time)
                    } ?: "Set Due Date & Time",
                    color = if (selectedCalendar != null) ElectricCyanGlow else Color.White,
                    fontWeight = FontWeight.SemiBold
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Notes / Details
            OutlinedTextField(
                value = description,
                onValueChange = { description = it },
                label = { Text("Notes / Assignment Details") },
                placeholder = { Text("e.g. Read Chapters 4-5 and submit on Canvas portal") },
                maxLines = 3,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                colors = darkSheetFieldColors
            )

            Spacer(modifier = Modifier.height(20.dp))

            // Submit Button
            NeonButton(
                text = if (isLoading) "Creating..." else "Create Coursework Task",
                onClick = {
                    val formattedIsoDate = selectedCalendar?.let { cal ->
                        val isoFormat = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss'Z'", Locale.US)
                        isoFormat.timeZone = TimeZone.getTimeZone("UTC")
                        isoFormat.format(cal.time)
                    }
                    onCreateTask(
                        title.trim(),
                        description.ifBlank { null },
                        courseCode.ifBlank { null },
                        formattedIsoDate,
                        urgency
                    )
                },
                isEnabled = title.isNotBlank() && !isLoading,
                isPrimary = true,
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(24.dp))
        }

        // Native Material 3 Date Picker Dialog
        if (showDatePicker) {
            val datePickerState = rememberDatePickerState()
            DatePickerDialog(
                onDismissRequest = { showDatePicker = false },
                confirmButton = {
                    TextButton(
                        onClick = {
                            datePickerState.selectedDateMillis?.let { millis ->
                                val cal = Calendar.getInstance()
                                cal.timeInMillis = millis
                                selectedCalendar = cal
                            }
                            showDatePicker = false
                            showTimePicker = true // Prompt time picker next
                        }
                    ) {
                        Text(
                            "Next: Set Time",
                            color = if (isDark) ElectricCyanGlow else CobaltBluePrimary,
                            fontWeight = FontWeight.Bold
                        )
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showDatePicker = false }) {
                        Text("Cancel")
                    }
                }
            ) {
                DatePicker(state = datePickerState)
            }
        }

        // Native Material 3 Time Picker Dialog
        if (showTimePicker) {
            val timePickerState = rememberTimePickerState(initialHour = 23, initialMinute = 59)
            Dialog(onDismissRequest = { showTimePicker = false }) {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = DockContainerBackground,
                    contentColor = Color.White,
                    modifier = Modifier.padding(16.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "Select Due Time",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = Color.White,
                            modifier = Modifier.align(Alignment.Start)
                        )
                        Spacer(modifier = Modifier.height(16.dp))

                        TimePicker(
                            state = timePickerState,
                            colors = TimePickerDefaults.colors(
                                clockDialColor = Color(0xFF141B26),
                                selectorColor = CobaltBluePrimary,
                                containerColor = DockContainerBackground,
                                periodSelectorBorderColor = Color.White.copy(alpha = 0.28f),
                                clockDialSelectedContentColor = Color.White,
                                clockDialUnselectedContentColor = Color.White.copy(alpha = 0.85f),
                                periodSelectorSelectedContainerColor = CobaltBluePrimary,
                                periodSelectorUnselectedContainerColor = Color(0xFF141B26),
                                periodSelectorSelectedContentColor = Color.White,
                                periodSelectorUnselectedContentColor = Color.White.copy(alpha = 0.8f),
                                timeSelectorSelectedContainerColor = CobaltBluePrimary,
                                timeSelectorUnselectedContainerColor = Color(0xFF141B26),
                                timeSelectorSelectedContentColor = Color.White,
                                timeSelectorUnselectedContentColor = Color.White.copy(alpha = 0.85f)
                            )
                        )

                        Spacer(modifier = Modifier.height(16.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.End
                        ) {
                            TextButton(onClick = { showTimePicker = false }) {
                                Text("Cancel", color = Color.White.copy(alpha = 0.7f))
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                            Button(
                                onClick = {
                                    val currentCal = selectedCalendar ?: Calendar.getInstance()
                                    currentCal.set(Calendar.HOUR_OF_DAY, timePickerState.hour)
                                    currentCal.set(Calendar.MINUTE, timePickerState.minute)
                                    selectedCalendar = currentCal
                                    showTimePicker = false
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = CobaltBluePrimary)
                            ) {
                                Text("Done", color = Color.White, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }
    }
}

private fun formatDueDateLong(isoDate: String): String {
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
