// app/src/main/java/com/bugfixagent/network/RetrofitClient.kt
package com.bugfixagent.network

import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Response
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

/**
 * Factory that builds the Retrofit + OkHttp stack.
 * Injected via Hilt from AppModule — not a singleton object.
 */
object RetrofitClient {

    fun create(baseUrl: String): BackendApi {
        val logging = HttpLoggingInterceptor().apply {
            level = HttpLoggingInterceptor.Level.BODY  // remove in release builds
        }

        val okHttp = OkHttpClient.Builder()
            .addInterceptor(logging)
            .connectTimeout(15, TimeUnit.SECONDS)
            .readTimeout(90, TimeUnit.SECONDS)  // Claude can take 30-60 s
            .writeTimeout(30, TimeUnit.SECONDS)
            .build()

        return Retrofit.Builder()
            .baseUrl(baseUrl)
            .client(okHttp)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(BackendApi::class.java)
    }
}

// ── Result wrapper ────────────────────────────────────────────────────────────

sealed class ApiResult<out T> {
    data class Success<T>(val data: T) : ApiResult<T>()
    data class Error(val code: Int = -1, val message: String) : ApiResult<Nothing>()
}

/**
 * Wraps a Retrofit suspend call in try/catch and maps it to [ApiResult].
 * Usage:
 *   val result = safeCall { api.readFile(auth, body) }
 */
suspend fun <T> safeCall(block: suspend () -> Response<T>): ApiResult<T> = try {
    val response = block()
    if (response.isSuccessful && response.body() != null) {
        ApiResult.Success(response.body()!!)
    } else {
        ApiResult.Error(
            code    = response.code(),
            message = response.errorBody()?.string() ?: "HTTP ${response.code()}"
        )
    }
} catch (e: Exception) {
    ApiResult.Error(message = e.message ?: "Network error")
}
