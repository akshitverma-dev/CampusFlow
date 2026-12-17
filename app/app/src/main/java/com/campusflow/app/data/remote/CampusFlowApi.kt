package com.campusflow.app.data.remote

import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.PATCH
import retrofit2.http.POST
import retrofit2.http.Path
import retrofit2.http.Query

interface CampusFlowApi {

    @GET("health")
    suspend fun getHealth(): HealthResponseDto

    @POST("auth/register")
    suspend fun register(@Body request: AuthRequestDto): TokenResponseDto

    @POST("auth/login")
    suspend fun login(@Body request: AuthRequestDto): TokenResponseDto

    @GET("tasks")
    suspend fun getTasks(
        @Query("course_code") courseCode: String? = null,
        @Query("status") status: String? = null
    ): List<TaskDto>

    @POST("tasks")
    suspend fun createTask(@Body request: TaskCreateDto): TaskDto

    @PATCH("tasks/{id}")
    suspend fun updateTask(
        @Path("id") id: Int,
        @Body request: TaskUpdateDto
    ): TaskDto

    @DELETE("tasks/{id}")
    suspend fun deleteTask(@Path("id") id: Int): Response<Unit>

    @GET("calendar")
    suspend fun getCalendarEvents(): List<EventDto>

    @POST("emails/sync")
    suspend fun syncEmails(@Body request: EmailSyncRequestDto): SyncResponseDto

    @GET("integrations/gmail/status")
    suspend fun getGmailStatus(): GmailStatusDto

    @GET("integrations/gmail/authorize")
    suspend fun getGmailAuthorizeUrl(): AuthorizeUrlDto

    @POST("integrations/gmail/sync")
    suspend fun syncGmail(): SyncResponseDto

    @POST("integrations/gmail/disconnect")
    suspend fun disconnectGmail(): DisconnectResponseDto

    @GET("tier/status")
    suspend fun getTierStatus(): TierStatusDto
}
