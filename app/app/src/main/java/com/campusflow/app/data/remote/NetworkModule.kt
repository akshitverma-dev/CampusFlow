package com.campusflow.app.data.remote

import com.campusflow.app.data.local.SessionManager
import com.google.gson.Gson
import com.google.gson.JsonObject
import okhttp3.Interceptor
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

object NetworkModule {

    private const val BASE_URL = "https://campusflow-9bsk.onrender.com/api/"

    private val gson = Gson()

    fun createOkHttpClient(tokenProvider: () -> String?): OkHttpClient {
        val authInterceptor = Interceptor { chain ->
            val originalRequest = chain.request()
            val token = tokenProvider()

            val requestBuilder = originalRequest.newBuilder()
            if (!token.isNullOrBlank()) {
                requestBuilder.header("Authorization", "Bearer $token")
            }

            val response = chain.proceed(requestBuilder.build())

            // Response check for 401 Unauthorized (except on auth/login and auth/register)
            val path = originalRequest.url.encodedPath
            if (response.code == 401 && !path.contains("auth/login") && !path.contains("auth/register")) {
                SessionManager.notifyUnauthorized()
            }

            response
        }

        val loggingInterceptor = HttpLoggingInterceptor().apply {
            level = HttpLoggingInterceptor.Level.BODY
        }

        return OkHttpClient.Builder()
            .connectTimeout(60, TimeUnit.SECONDS)
            .readTimeout(60, TimeUnit.SECONDS)
            .writeTimeout(60, TimeUnit.SECONDS)
            .addInterceptor(authInterceptor)
            .addInterceptor(loggingInterceptor)
            .build()
    }

    fun createRetrofit(okHttpClient: OkHttpClient): Retrofit {
        return Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(okHttpClient)
            .addConverterFactory(GsonConverterFactory.create(gson))
            .build()
    }

    fun createCampusFlowApi(retrofit: Retrofit): CampusFlowApi {
        return retrofit.create(CampusFlowApi::class.java)
    }

    /**
     * Safely parses FastAPI error responses: {"detail": "..."} or {"detail": [{"msg": "..."}]}
     */
    fun parseApiError(errorBodyString: String?): String {
        if (errorBodyString.isNullOrBlank()) return "An unexpected error occurred."
        return try {
            val jsonElement = gson.fromJson(errorBodyString, JsonObject::class.java)
            if (jsonElement.has("detail")) {
                val detail = jsonElement.get("detail")
                when {
                    detail.isJsonPrimitive -> detail.asString
                    detail.isJsonArray -> {
                        val array = detail.asJsonArray
                        val messages = mutableListOf<String>()
                        for (element in array) {
                            if (element.isJsonObject) {
                                val obj = element.asJsonObject
                                if (obj.has("msg")) {
                                    messages.add(obj.get("msg").asString)
                                } else if (obj.has("message")) {
                                    messages.add(obj.get("message").asString)
                                }
                            } else if (element.isJsonPrimitive) {
                                messages.add(element.asString)
                            }
                        }
                        if (messages.isNotEmpty()) messages.joinToString(", ") else errorBodyString
                    }
                    else -> errorBodyString
                }
            } else if (jsonElement.has("message")) {
                jsonElement.get("message").asString
            } else {
                errorBodyString
            }
        } catch (e: Exception) {
            errorBodyString.takeIf { it.isNotBlank() } ?: "An error occurred."
        }
    }
}
