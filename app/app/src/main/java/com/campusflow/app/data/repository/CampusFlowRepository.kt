package com.campusflow.app.data.repository

import com.campusflow.app.data.local.SessionManager
import com.campusflow.app.data.local.ThemeMode
import com.campusflow.app.data.local.TokenStore
import com.campusflow.app.data.remote.AuthRequestDto
import com.campusflow.app.data.remote.AuthorizeUrlDto
import com.campusflow.app.data.remote.CampusFlowApi
import com.campusflow.app.data.remote.DisconnectResponseDto
import com.campusflow.app.data.remote.EmailSyncRequestDto
import com.campusflow.app.data.remote.EventDto
import com.campusflow.app.data.remote.GmailStatusDto
import com.campusflow.app.data.remote.HealthResponseDto
import com.campusflow.app.data.remote.NetworkModule
import com.campusflow.app.data.remote.RawEmailDto
import com.campusflow.app.data.remote.SyncResponseDto
import com.campusflow.app.data.remote.TaskCreateDto
import com.campusflow.app.data.remote.TaskDto
import com.campusflow.app.data.remote.TaskUpdateDto
import com.campusflow.app.data.remote.TierStatusDto
import com.campusflow.app.data.remote.TokenResponseDto
import com.campusflow.app.data.remote.UserDto
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withContext
import retrofit2.HttpException
import java.io.IOException

sealed class ApiResult<out T> {
    data class Success<out T>(val data: T) : ApiResult<T>()
    data class Error(val message: String, val code: Int? = null) : ApiResult<Nothing>()
    object Loading : ApiResult<Nothing>()
}

class CampusFlowRepository(private val tokenStore: TokenStore) {

    @Volatile
    private var cachedToken: String? = null

    val tokenFlow: Flow<String?> = tokenStore.tokenFlow
    val userFlow: Flow<UserDto?> = tokenStore.userFlow
    val themeModeFlow: Flow<ThemeMode> = tokenStore.themeModeFlow

    private val api: CampusFlowApi

    init {
        // Initialize in-memory token cache
        runBlocking {
            cachedToken = tokenStore.getToken()
        }

        tokenFlow.onEach { token ->
            cachedToken = token
        }.launchIn(CoroutineScope(Dispatchers.IO))

        val okHttpClient = NetworkModule.createOkHttpClient { cachedToken }
        val retrofit = NetworkModule.createRetrofit(okHttpClient)
        api = NetworkModule.createCampusFlowApi(retrofit)

        // Observe session expiry events
        SessionManager.unauthorizedEvents.onEach {
            clearSession()
        }.launchIn(CoroutineScope(Dispatchers.IO))
    }

    private suspend fun <T> safeApiCall(apiCall: suspend () -> T): ApiResult<T> {
        return withContext(Dispatchers.IO) {
            try {
                ApiResult.Success(apiCall())
            } catch (e: HttpException) {
                val errorBody = e.response()?.errorBody()?.string()
                val parsedMsg = NetworkModule.parseApiError(errorBody)
                ApiResult.Error(parsedMsg, e.code())
            } catch (e: IOException) {
                ApiResult.Error("Network error. The server may be waking up, please try again. (${e.localizedMessage})")
            } catch (e: Exception) {
                ApiResult.Error(e.localizedMessage ?: "An unexpected error occurred.")
            }
        }
    }

    // 1. Health check to wake Render server up silently
    suspend fun wakeUpBackend(): ApiResult<HealthResponseDto> {
        return safeApiCall { api.getHealth() }
    }

    // 2. Auth: Register
    suspend fun register(email: String, pass: String): ApiResult<TokenResponseDto> {
        val result = safeApiCall { api.register(AuthRequestDto(email, pass)) }
        if (result is ApiResult.Success) {
            tokenStore.saveToken(result.data.accessToken)
            tokenStore.saveUser(result.data.user)
            cachedToken = result.data.accessToken
        }
        return result
    }

    // 3. Auth: Login
    suspend fun login(email: String, pass: String): ApiResult<TokenResponseDto> {
        val result = safeApiCall { api.login(AuthRequestDto(email, pass)) }
        if (result is ApiResult.Success) {
            tokenStore.saveToken(result.data.accessToken)
            tokenStore.saveUser(result.data.user)
            cachedToken = result.data.accessToken
        }
        return result
    }

    // 4. Auth: Sandbox Student Demo Login (tries login first, falls back to register)
    suspend fun loginDemoStudent(): ApiResult<TokenResponseDto> {
        val demoEmail = "demo.student@campusflow.edu"
        val demoPass = "demo12345"
        val loginResult = login(demoEmail, demoPass)
        if (loginResult is ApiResult.Success) {
            return loginResult
        }
        // Fallback to register
        return register(demoEmail, demoPass)
    }

    // 5. Tasks: Get list
    suspend fun getTasks(courseCode: String? = null, status: String? = null): ApiResult<List<TaskDto>> {
        return safeApiCall { api.getTasks(courseCode, status) }
    }

    // 6. Tasks: Create
    suspend fun createTask(
        title: String,
        description: String? = null,
        courseCode: String? = null,
        dueDate: String? = null,
        urgency: String = "normal"
    ): ApiResult<TaskDto> {
        return safeApiCall {
            api.createTask(
                TaskCreateDto(
                    title = title,
                    description = description,
                    courseCode = courseCode,
                    dueDate = dueDate,
                    status = "pending",
                    urgency = urgency
                )
            )
        }
    }

    // 7. Tasks: Update (PATCH)
    suspend fun updateTask(
        id: Int,
        title: String? = null,
        description: String? = null,
        courseCode: String? = null,
        dueDate: String? = null,
        status: String? = null,
        urgency: String? = null
    ): ApiResult<TaskDto> {
        return safeApiCall {
            api.updateTask(
                id = id,
                request = TaskUpdateDto(
                    title = title,
                    description = description,
                    courseCode = courseCode,
                    dueDate = dueDate,
                    status = status,
                    urgency = urgency
                )
            )
        }
    }

    // 8. Tasks: Delete
    suspend fun deleteTask(id: Int): ApiResult<Unit> {
        return safeApiCall {
            val response = api.deleteTask(id)
            if (!response.isSuccessful) {
                throw HttpException(response)
            }
        }
    }

    // 9. Calendar: Get events
    suspend fun getCalendarEvents(): ApiResult<List<EventDto>> {
        return safeApiCall { api.getCalendarEvents() }
    }

    // 10. Email: Manual Sync
    suspend fun syncEmails(emails: List<RawEmailDto>): ApiResult<SyncResponseDto> {
        val result = safeApiCall { api.syncEmails(EmailSyncRequestDto(emails)) }
        if (result is ApiResult.Success) {
            val currentUser = tokenStore.getUser()
            if (currentUser != null) {
                val updatedUser = currentUser.copy(
                    dailyScanCount = result.data.dailyScanCount,
                    dailyLimit = result.data.dailyLimit,
                    remainingScans = result.data.remainingScans,
                    tier = result.data.tier
                )
                tokenStore.saveUser(updatedUser)
            }
        }
        return result
    }

    // 11. Gmail: Integration Status
    suspend fun getGmailStatus(): ApiResult<GmailStatusDto> {
        return safeApiCall { api.getGmailStatus() }
    }

    // 12. Gmail: Get Authorize URL
    suspend fun getGmailAuthorizeUrl(): ApiResult<AuthorizeUrlDto> {
        return safeApiCall { api.getGmailAuthorizeUrl() }
    }

    // 13. Gmail: Trigger Gmail Sync
    suspend fun syncGmail(): ApiResult<SyncResponseDto> {
        val result = safeApiCall { api.syncGmail() }
        if (result is ApiResult.Success) {
            val currentUser = tokenStore.getUser()
            if (currentUser != null) {
                val updatedUser = currentUser.copy(
                    dailyScanCount = result.data.dailyScanCount,
                    dailyLimit = result.data.dailyLimit,
                    remainingScans = result.data.remainingScans,
                    tier = result.data.tier
                )
                tokenStore.saveUser(updatedUser)
            }
        }
        return result
    }

    // 14. Gmail: Disconnect
    suspend fun disconnectGmail(): ApiResult<DisconnectResponseDto> {
        return safeApiCall { api.disconnectGmail() }
    }

    // 15. Tier: Status
    suspend fun getTierStatus(): ApiResult<TierStatusDto> {
        return safeApiCall { api.getTierStatus() }
    }

    // Theme Management
    suspend fun setThemeMode(mode: ThemeMode) {
        tokenStore.setThemeMode(mode)
    }

    // Clear Session
    suspend fun clearSession() {
        cachedToken = null
        tokenStore.clearSession()
    }
}
