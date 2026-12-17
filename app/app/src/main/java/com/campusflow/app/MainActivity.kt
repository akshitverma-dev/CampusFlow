package com.campusflow.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.campusflow.app.data.local.TokenStore
import com.campusflow.app.data.repository.CampusFlowRepository
import com.campusflow.app.ui.components.AlertsBottomSheet
import com.campusflow.app.ui.components.CampusFlowBottomBar
import com.campusflow.app.ui.components.CampusFlowTopBar
import com.campusflow.app.ui.components.NavScreen
import com.campusflow.app.ui.components.NeoGlassStage
import com.campusflow.app.ui.components.coloredShadow
import com.campusflow.app.ui.screens.CalendarScreen
import com.campusflow.app.ui.screens.DashboardScreen
import com.campusflow.app.ui.screens.LandingScreen
import com.campusflow.app.ui.screens.SettingsScreen
import com.campusflow.app.ui.screens.TasksScreen
import com.campusflow.app.ui.theme.CampusFlowTheme

class MainActivity : ComponentActivity() {

    private val tokenStore by lazy { TokenStore(applicationContext) }
    private val repository by lazy { CampusFlowRepository(tokenStore) }
    private val viewModel by viewModels<com.campusflow.app.ui.viewmodel.MainViewModel> {
        com.campusflow.app.ui.viewmodel.MainViewModelFactory(repository)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            CampusFlowApp(viewModel = viewModel)
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CampusFlowApp(viewModel: com.campusflow.app.ui.viewmodel.MainViewModel) {
    val token by viewModel.tokenState.collectAsStateWithLifecycle()
    val user by viewModel.userState.collectAsStateWithLifecycle()
    val tasks by viewModel.tasks.collectAsStateWithLifecycle()
    val calendarEvents by viewModel.calendarEvents.collectAsStateWithLifecycle()
    val gmailStatus by viewModel.gmailStatus.collectAsStateWithLifecycle()
    val tierStatus by viewModel.tierStatus.collectAsStateWithLifecycle()
    val isLoading by viewModel.isLoading.collectAsStateWithLifecycle()
    val isRefreshing by viewModel.isRefreshing.collectAsStateWithLifecycle()
    val isSyncingEmails by viewModel.isSyncingEmails.collectAsStateWithLifecycle()
    val userMessage by viewModel.userMessage.collectAsStateWithLifecycle()

    val snackbarHostState = remember { SnackbarHostState() }
    var currentScreen by remember { mutableStateOf(NavScreen.OVERVIEW) }
    var showAlertsSheet by remember { mutableStateOf(false) }
    val alertsSheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    val pendingTasksCount = remember(tasks) { tasks.count { it.status == "pending" } }
    val urgentTasksCount = remember(tasks) { tasks.count { it.status == "pending" && (it.urgency == "high" || it.urgency == "critical") } }

    LaunchedEffect(userMessage) {
        userMessage?.let { msg ->
            snackbarHostState.showSnackbar(msg)
            viewModel.clearUserMessage()
        }
    }

    // --- Theme State & Transitions ---
    var isDarkMode by remember { mutableStateOf(false) }
    val colorTransitionSpec = tween<Color>(durationMillis = 1200)
    val floatTransitionSpec = tween<Float>(durationMillis = 1200)

    val currentBgStart by animateColorAsState(
        targetValue = if (isDarkMode) Color(0xFF1E2128) else Color(0xFF5B6B8A),
        animationSpec = colorTransitionSpec,
        label = "bgStart"
    )
    val currentBgEnd by animateColorAsState(
        targetValue = if (isDarkMode) Color(0xFF050608) else Color(0xFF0A0C10),
        animationSpec = colorTransitionSpec,
        label = "bgEnd"
    )
    val currentShadowColor by animateColorAsState(
        targetValue = if (isDarkMode) Color.White else Color.Black,
        animationSpec = colorTransitionSpec,
        label = "shadowColor"
    )
    val alphaMultiplier by animateFloatAsState(
        targetValue = if (isDarkMode) 0.45f else 1.0f,
        animationSpec = floatTransitionSpec,
        label = "alphaMultiplier"
    )

    CompositionLocalProvider(
        com.campusflow.app.ui.components.LocalNeoDarkTheme provides isDarkMode,
        com.campusflow.app.ui.components.LocalNeoShadowColor provides currentShadowColor,
        com.campusflow.app.ui.components.LocalNeoShadowAlphaMultiplier provides (alphaMultiplier * 2.0f) // Double clarity for main app screens!
    ) {
        CampusFlowTheme {
            Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Brush.radialGradient(
                    colors = listOf(currentBgStart, currentBgEnd),
                    center = Offset(0f, 0f),
                    radius = 3500f
                )),
            contentAlignment = Alignment.Center
        ) {
            // Theme Toggle at Top Left
            Row(
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .zIndex(10f)
                    .statusBarsPadding()
                    .padding(start = 16.dp, top = 12.dp, bottom = 12.dp, end = 16.dp)
                    .clip(RoundedCornerShape(20.dp))
                    .clickable { isDarkMode = !isDarkMode }
                    .padding(horizontal = 8.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(Icons.Default.LightMode, contentDescription = "Light Mode", tint = Color.White.copy(alpha = 0.8f), modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(10.dp))

                Box(
                    modifier = Modifier
                        .width(48.dp)
                        .height(26.dp)
                        .coloredShadow(currentShadowColor, alpha = 0.5f * alphaMultiplier, borderRadius = 13.dp, shadowRadius = 4.dp, offsetX = 4.dp, offsetY = 4.dp)
                        .clip(RoundedCornerShape(13.dp))
                        .background(if (isDarkMode) Color(0xFF4C70F0) else Color(0xFFF1F4F9))
                        .padding(3.dp),
                    contentAlignment = if (isDarkMode) Alignment.CenterEnd else Alignment.CenterStart
                ) {
                    Box(
                        modifier = Modifier
                            .size(20.dp)
                            .coloredShadow(currentShadowColor, alpha = 0.3f * alphaMultiplier, borderRadius = 10.dp, shadowRadius = 2.dp, offsetX = 2.dp, offsetY = 2.dp)
                            .clip(CircleShape)
                            .background(if (isDarkMode) Color.White else Color(0xFF2C303B))
                    )
                }
                Spacer(modifier = Modifier.width(10.dp))
                Icon(Icons.Default.DarkMode, contentDescription = "Dark Mode", tint = Color.White.copy(alpha = 0.8f), modifier = Modifier.size(18.dp))
            }

            if (token.isNullOrBlank()) {
                NeoGlassStage(modifier = Modifier.width(340.dp)) {
                    LandingScreen(
                        isLoading = isLoading,
                        errorMessage = userMessage,
                        onLogin = { email, pass -> viewModel.login(email, pass, onError = { msg -> viewModel.showMessage(msg) }) },
                        onRegister = { email, pass -> viewModel.register(email, pass, onError = { msg -> viewModel.showMessage(msg) }) },
                        onDemoLogin = { viewModel.demoLogin() },
                        shadowColor = currentShadowColor,
                        alphaMultiplier = alphaMultiplier
                    )
                }
            } else {
                // Authenticated -> Main Workspace Shell
                Scaffold(
                    containerColor = Color.Transparent,
                    snackbarHost = { SnackbarHost(snackbarHostState) },
                    topBar = {
                        CampusFlowTopBar(
                            currentScreen = currentScreen,
                            isSyncingEmails = isSyncingEmails,
                            urgentTasksCount = urgentTasksCount,
                            onSyncEmails = { viewModel.syncGmail() },
                            onOpenAlerts = { showAlertsSheet = true },
                            onSignOut = { viewModel.logout() }
                        )
                    },
                    bottomBar = {
                        CampusFlowBottomBar(
                            currentScreen = currentScreen,
                            pendingTasksCount = pendingTasksCount,
                            onNavigate = { screen -> currentScreen = screen }
                        )
                    }
                ) { innerPadding ->
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding)
                            .padding(horizontal = 16.dp, vertical = 8.dp)
                    ) {
                        NeoGlassStage(modifier = Modifier.fillMaxSize()) {
                            when (currentScreen) {
                                NavScreen.OVERVIEW -> {
                                    DashboardScreen(
                                        tasks = tasks,
                                        currentUser = user,
                                        isRefreshing = isRefreshing,
                                        onRefresh = { viewModel.refreshAllData(showLoader = true) },
                                        onToggleTask = { task -> viewModel.toggleTaskCompletion(task) },
                                        onNavigateToTasks = { currentScreen = NavScreen.TASKS },
                                        onScanEmails = { viewModel.syncGmail() }
                                    )
                                }
                                NavScreen.TASKS -> {
                                    TasksScreen(
                                        tasks = tasks,
                                        isLoading = isLoading,
                                        onToggleTask = { task -> viewModel.toggleTaskCompletion(task) },
                                        onDeleteTask = { taskId -> viewModel.deleteTask(taskId) },
                                        onCreateTask = { title, desc, course, due, urgency ->
                                            viewModel.createTask(title, desc, course, due, urgency)
                                        },
                                        onScanEmails = { viewModel.syncGmail() }
                                    )
                                }
                                NavScreen.CALENDAR -> {
                                    CalendarScreen(
                                        tasks = tasks,
                                        events = calendarEvents,
                                        onToggleTask = { task -> viewModel.toggleTaskCompletion(task) }
                                    )
                                }
                                NavScreen.SETTINGS -> {
                                    SettingsScreen(
                                        user = user,
                                        gmailStatus = gmailStatus,
                                        tierStatus = tierStatus,
                                        isLoading = isLoading,
                                        isSyncingEmails = isSyncingEmails,
                                        onFetchGmailStatus = { viewModel.fetchGmailStatus() },
                                        onFetchTierStatus = { viewModel.fetchTierStatus() },
                                        onLaunchGmailOAuth = { context -> viewModel.launchGmailOAuth(context) },
                                        onSyncGmail = { viewModel.syncGmail() },
                                        onDisconnectGmail = { viewModel.disconnectGmail() },
                                        onManualScan = { sender, body -> viewModel.syncEmailsManual(sender, body) }
                                    )
                                }
                            }
                        }
                    }
                }

                // Alerts & Courses Modal Bottom Sheet
                if (showAlertsSheet) {
                    AlertsBottomSheet(
                        sheetState = alertsSheetState,
                        tasks = tasks,
                        onDismiss = { showAlertsSheet = false }
                    )
                }
            }
        }
    }
}
}
