package com.campusflow.app.data.remote

import com.google.gson.annotations.SerializedName

// 1. Health check response
data class HealthResponseDto(
    val status: String? = null,
    val service: String? = null
)

// 2. Auth requests & responses
data class AuthRequestDto(
    val email: String,
    val password: String
)

data class TokenResponseDto(
    @SerializedName("access_token") val accessToken: String,
    @SerializedName("token_type") val tokenType: String? = null,
    val user: UserDto
)

data class UserDto(
    val id: Int,
    val email: String,
    @SerializedName("created_at") val createdAt: String? = null,
    val tier: String = "free",
    @SerializedName("is_admin") val isAdmin: Boolean = false,
    @SerializedName("daily_scan_count") val dailyScanCount: Int = 0,
    @SerializedName("daily_limit") val dailyLimit: Int = 5,
    @SerializedName("remaining_scans") val remainingScans: Int = 5,
    @SerializedName("subscription_status") val subscriptionStatus: String = "active",
    @SerializedName("subscription_expires_at") val subscriptionExpiresAt: String? = null
)

// 3. Tasks
data class TaskDto(
    val id: Int,
    @SerializedName("user_id") val userId: Int,
    val title: String,
    val description: String? = null,
    @SerializedName("course_code") val courseCode: String? = null,
    @SerializedName("due_date") val dueDate: String? = null,
    val status: String = "pending",
    val urgency: String = "normal"
)

data class TaskCreateDto(
    val title: String,
    val description: String? = null,
    @SerializedName("course_code") val courseCode: String? = null,
    @SerializedName("due_date") val dueDate: String? = null,
    val status: String = "pending",
    val urgency: String = "normal"
)

data class TaskUpdateDto(
    val title: String? = null,
    val description: String? = null,
    @SerializedName("course_code") val courseCode: String? = null,
    @SerializedName("due_date") val dueDate: String? = null,
    val status: String? = null,
    val urgency: String? = null
)

// 4. Calendar
data class EventDto(
    val id: Int,
    @SerializedName("user_id") val userId: Int,
    @SerializedName("event_name") val eventName: String,
    @SerializedName("event_date") val eventDate: String,
    val location: String? = null
)

// 5. Email Sync
data class EmailSyncRequestDto(
    val emails: List<RawEmailDto>
)

data class RawEmailDto(
    @SerializedName("raw_body") val rawBody: String,
    val sender: String
)

data class SyncResponseDto(
    val processed: Int = 0,
    @SerializedName("created_tasks") val createdTasks: List<TaskDto> = emptyList(),
    @SerializedName("daily_scan_count") val dailyScanCount: Int = 0,
    @SerializedName("daily_limit") val dailyLimit: Int = 0,
    @SerializedName("remaining_scans") val remainingScans: Int = 0,
    val tier: String = "free",
    val message: String? = null
)

// 6. Gmail Integration
data class GmailStatusDto(
    val connected: Boolean = false,
    @SerializedName("has_personal") val hasPersonal: Boolean = false,
    @SerializedName("is_shared") val isShared: Boolean = false,
    @SerializedName("is_simulated") val isSimulated: Boolean = false,
    @SerializedName("oauth_configured") val oauthConfigured: Boolean = false,
    val email: String? = null
)

data class AuthorizeUrlDto(
    @SerializedName("authorization_url") val authorizationUrl: String
)

data class DisconnectResponseDto(
    val status: String
)

// 7. Tier & Subscription
data class TierStatusDto(
    val tier: String,
    @SerializedName("tier_name") val tierName: String,
    @SerializedName("is_admin") val isAdmin: Boolean = false,
    @SerializedName("cost_inr") val costInr: Int = 0,
    @SerializedName("cost_display") val costDisplay: String = "Free",
    @SerializedName("daily_limit") val dailyLimit: Int = 5,
    @SerializedName("daily_scan_count") val dailyScanCount: Int = 0,
    @SerializedName("remaining_scans") val remainingScans: Int = 5,
    @SerializedName("reset_time_utc") val resetTimeUtc: String = ""
)
