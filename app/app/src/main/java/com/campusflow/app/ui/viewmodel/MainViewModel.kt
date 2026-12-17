package com.campusflow.app.ui.viewmodel

import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.browser.customtabs.CustomTabsIntent
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.campusflow.app.data.local.SessionManager
import com.campusflow.app.data.local.ThemeMode
import com.campusflow.app.data.local.TokenStore
import com.campusflow.app.data.remote.EventDto
import com.campusflow.app.data.remote.GmailStatusDto
import com.campusflow.app.data.remote.RawEmailDto
import com.campusflow.app.data.remote.TaskDto
import com.campusflow.app.data.remote.TierStatusDto
import com.campusflow.app.data.remote.UserDto
import com.campusflow.app.data.repository.ApiResult
import com.campusflow.app.data.repository.CampusFlowRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class MainViewModel(
    private val repository: CampusFlowRepository
) : ViewModel() {

    val tokenState: StateFlow<String?> = repository.tokenFlow.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = null
    )

    val userState: StateFlow<UserDto?> = repository.userFlow.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = null
    )

    val themeModeState: StateFlow<ThemeMode> = repository.themeModeFlow.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = ThemeMode.DARK
    )

    private val _tasks = MutableStateFlow<List<TaskDto>>(emptyList())
    val tasks: StateFlow<List<TaskDto>> = _tasks.asStateFlow()

    private val _calendarEvents = MutableStateFlow<List<EventDto>>(emptyList())
    val calendarEvents: StateFlow<List<EventDto>> = _calendarEvents.asStateFlow()

    private val _gmailStatus = MutableStateFlow<GmailStatusDto?>(null)
    val gmailStatus: StateFlow<GmailStatusDto?> = _gmailStatus.asStateFlow()

    private val _tierStatus = MutableStateFlow<TierStatusDto?>(null)
    val tierStatus: StateFlow<TierStatusDto?> = _tierStatus.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _isRefreshing = MutableStateFlow(false)
    val isRefreshing: StateFlow<Boolean> = _isRefreshing.asStateFlow()

    private val _isSyncingEmails = MutableStateFlow(false)
    val isSyncingEmails: StateFlow<Boolean> = _isSyncingEmails.asStateFlow()

    private val _userMessage = MutableStateFlow<String?>(null)
    val userMessage: StateFlow<String?> = _userMessage.asStateFlow()

    init {
        // Wake up backend silently on app start
        viewModelScope.launch {
            repository.wakeUpBackend()
        }

        // Listen for 401 Session Expiry
        viewModelScope.launch {
            SessionManager.unauthorizedEvents.collect {
                _userMessage.value = "Session expired. Please sign in again."
            }
        }

        // Refresh data when user logs in
        viewModelScope.launch {
            tokenState.collect { token ->
                if (!token.isNullOrBlank()) {
                    refreshAllData()
                } else {
                    _tasks.value = emptyList()
                    _calendarEvents.value = emptyList()
                    _gmailStatus.value = null
                    _tierStatus.value = null
                }
            }
        }
    }

    fun clearUserMessage() {
        _userMessage.value = null
    }

    fun showMessage(msg: String) {
        _userMessage.value = msg
    }

    fun refreshAllData(showLoader: Boolean = false) {
        viewModelScope.launch {
            if (showLoader) _isRefreshing.value = true
            fetchTasks()
            fetchCalendarEvents()
            fetchGmailStatus()
            fetchTierStatus()
            if (showLoader) _isRefreshing.value = false
        }
    }

    // --- Authentication ---
    fun login(email: String, pass: String, onSuccess: () -> Unit = {}, onError: (String) -> Unit = {}) {
        viewModelScope.launch {
            _isLoading.value = true
            when (val res = repository.login(email, pass)) {
                is ApiResult.Success -> {
                    _userMessage.value = "Welcome back, ${res.data.user.email}!"
                    onSuccess()
                }
                is ApiResult.Error -> {
                    // Custom error requested by user
                    onError("either the mail or password is wrong")
                }
                is ApiResult.Loading -> {}
            }
            _isLoading.value = false
        }
    }

    fun register(email: String, pass: String, onSuccess: () -> Unit = {}, onError: (String) -> Unit = {}) {
        viewModelScope.launch {
            _isLoading.value = true
            when (val res = repository.register(email, pass)) {
                is ApiResult.Success -> {
                    _userMessage.value = "Account created successfully!"
                    onSuccess()
                }
                is ApiResult.Error -> {
                    // Custom error requested by user
                    onError("the user already exists")
                }
                is ApiResult.Loading -> {}
            }
            _isLoading.value = false
        }
    }

    fun demoLogin(onSuccess: () -> Unit = {}) {
        viewModelScope.launch {
            _isLoading.value = true
            when (val res = repository.loginDemoStudent()) {
                is ApiResult.Success -> {
                    _userMessage.value = "Signed into Sandbox Student Account!"
                    onSuccess()
                }
                is ApiResult.Error -> {
                    _userMessage.value = res.message
                }
                is ApiResult.Loading -> {}
            }
            _isLoading.value = false
        }
    }

    fun logout() {
        viewModelScope.launch {
            repository.clearSession()
            _userMessage.value = "Signed out."
        }
    }

    // --- Tasks ---
    fun fetchTasks() {
        viewModelScope.launch {
            when (val res = repository.getTasks()) {
                is ApiResult.Success -> {
                    _tasks.value = res.data
                }
                is ApiResult.Error -> {
                    _userMessage.value = res.message
                }
                is ApiResult.Loading -> {}
            }
        }
    }

    fun createTask(
        title: String,
        description: String?,
        courseCode: String?,
        dueDate: String?,
        urgency: String,
        onSuccess: () -> Unit = {}
    ) {
        viewModelScope.launch {
            _isLoading.value = true
            when (val res = repository.createTask(title, description, courseCode, dueDate, urgency)) {
                is ApiResult.Success -> {
                    _userMessage.value = "Task created successfully!"
                    _tasks.value = listOf(res.data) + _tasks.value
                    onSuccess()
                }
                is ApiResult.Error -> {
                    _userMessage.value = res.message
                }
                is ApiResult.Loading -> {}
            }
            _isLoading.value = false
        }
    }

    fun toggleTaskCompletion(task: TaskDto) {
        viewModelScope.launch {
            val newStatus = if (task.status == "completed") "pending" else "completed"
            // Optimistic UI update
            _tasks.value = _tasks.value.map {
                if (it.id == task.id) it.copy(status = newStatus) else it
            }
            when (val res = repository.updateTask(id = task.id, status = newStatus)) {
                is ApiResult.Success -> {
                    // Update with actual response
                    _tasks.value = _tasks.value.map {
                        if (it.id == task.id) res.data else it
                    }
                }
                is ApiResult.Error -> {
                    // Revert optimism
                    _tasks.value = _tasks.value.map {
                        if (it.id == task.id) task else it
                    }
                    _userMessage.value = res.message
                }
                is ApiResult.Loading -> {}
            }
        }
    }

    fun deleteTask(taskId: Int) {
        viewModelScope.launch {
            val originalList = _tasks.value
            // Optimistic removal
            _tasks.value = _tasks.value.filter { it.id != taskId }
            when (val res = repository.deleteTask(taskId)) {
                is ApiResult.Success -> {
                    _userMessage.value = "Task deleted."
                }
                is ApiResult.Error -> {
                    _tasks.value = originalList
                    _userMessage.value = res.message
                }
                is ApiResult.Loading -> {}
            }
        }
    }

    // --- Calendar ---
    fun fetchCalendarEvents() {
        viewModelScope.launch {
            when (val res = repository.getCalendarEvents()) {
                is ApiResult.Success -> {
                    _calendarEvents.value = res.data
                }
                is ApiResult.Error -> {}
                is ApiResult.Loading -> {}
            }
        }
    }

    // --- Gmail Integration & Scanning ---
    fun fetchGmailStatus() {
        viewModelScope.launch {
            when (val res = repository.getGmailStatus()) {
                is ApiResult.Success -> {
                    _gmailStatus.value = res.data
                }
                is ApiResult.Error -> {}
                is ApiResult.Loading -> {}
            }
        }
    }

    fun fetchTierStatus() {
        viewModelScope.launch {
            when (val res = repository.getTierStatus()) {
                is ApiResult.Success -> {
                    _tierStatus.value = res.data
                }
                is ApiResult.Error -> {}
                is ApiResult.Loading -> {}
            }
        }
    }

    fun launchGmailOAuth(context: Context) {
        viewModelScope.launch {
            _isLoading.value = true
            when (val res = repository.getGmailAuthorizeUrl()) {
                is ApiResult.Success -> {
                    try {
                        val customTabsIntent = CustomTabsIntent.Builder().build()
                        customTabsIntent.launchUrl(context, Uri.parse(res.data.authorizationUrl))
                    } catch (e: Exception) {
                        // Fallback to standard browser intent if Custom Tabs fails
                        val browserIntent = Intent(Intent.ACTION_VIEW, Uri.parse(res.data.authorizationUrl))
                        context.startActivity(browserIntent)
                    }
                }
                is ApiResult.Error -> {
                    _userMessage.value = res.message
                }
                is ApiResult.Loading -> {}
            }
            _isLoading.value = false
        }
    }

    fun syncGmail() {
        viewModelScope.launch {
            _isSyncingEmails.value = true
            when (val res = repository.syncGmail()) {
                is ApiResult.Success -> {
                    _userMessage.value = res.data.message ?: "Processed ${res.data.processed} emails! Extracted ${res.data.createdTasks.size} new tasks."
                    refreshAllData()
                }
                is ApiResult.Error -> {
                    _userMessage.value = res.message
                }
                is ApiResult.Loading -> {}
            }
            _isSyncingEmails.value = false
        }
    }

    fun disconnectGmail() {
        viewModelScope.launch {
            _isLoading.value = true
            when (val res = repository.disconnectGmail()) {
                is ApiResult.Success -> {
                    _userMessage.value = "Disconnected Personal Gmail."
                    fetchGmailStatus()
                }
                is ApiResult.Error -> {
                    _userMessage.value = res.message
                }
                is ApiResult.Loading -> {}
            }
            _isLoading.value = false
        }
    }

    fun syncEmailsManual(sender: String, rawBody: String, onSuccess: () -> Unit = {}) {
        viewModelScope.launch {
            if (rawBody.isBlank()) {
                _userMessage.value = "Please enter email body content."
                return@launch
            }
            _isSyncingEmails.value = true
            val rawEmail = RawEmailDto(rawBody = rawBody, sender = sender.ifBlank { "Professor / Dept" })
            when (val res = repository.syncEmails(listOf(rawEmail))) {
                is ApiResult.Success -> {
                    _userMessage.value = "Email parsed! Created ${res.data.createdTasks.size} tasks."
                    refreshAllData()
                    onSuccess()
                }
                is ApiResult.Error -> {
                    _userMessage.value = res.message
                }
                is ApiResult.Loading -> {}
            }
            _isSyncingEmails.value = false
        }
    }

    // --- Theme ---
    fun setThemeMode(mode: ThemeMode) {
        viewModelScope.launch {
            repository.setThemeMode(mode)
        }
    }
}

class MainViewModelFactory(
    private val repository: CampusFlowRepository
) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(MainViewModel::class.java)) {
            return MainViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
