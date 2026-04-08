package com.istre3.app.data.remote

import com.istre3.app.data.remote.dto.RefreshRequest
import com.istre3.app.data.repository.TokenStore
import com.squareup.moshi.Moshi
import okhttp3.*
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.RequestBody.Companion.toRequestBody

/**
 * OkHttp Interceptor that:
 * 1. Attaches Authorization header on every request
 * 2. On 401, refreshes the token pair (rotation) and retries once
 * 3. If refresh fails, clears tokens (forces re-login)
 */
class AuthInterceptor(
    private val tokenStore: TokenStore,
    private val moshi: Moshi,
    private val baseUrl: String,
) : Interceptor {

    @Volatile
    private var isRefreshing = false

    override fun intercept(chain: Interceptor.Chain): Response {
        val token = tokenStore.accessToken
        val request = if (token != null) {
            chain.request().newBuilder()
                .addHeader("Authorization", "Bearer $token")
                .build()
        } else {
            chain.request()
        }

        val response = chain.proceed(request)

        if (response.code == 401 && token != null) {
            synchronized(this) {
                // Double-check: maybe another thread already refreshed
                if (tokenStore.accessToken == token) {
                    val newTokens = tryRefresh(chain)
                    if (newTokens != null) {
                        response.close()
                        val retry = chain.request().newBuilder()
                            .removeHeader("Authorization")
                            .addHeader("Authorization", "Bearer ${newTokens.first}")
                            .build()
                        return chain.proceed(retry)
                    } else {
                        tokenStore.clear()
                    }
                } else {
                    // Token was already refreshed by another thread
                    response.close()
                    val retry = chain.request().newBuilder()
                        .removeHeader("Authorization")
                        .addHeader("Authorization", "Bearer ${tokenStore.accessToken}")
                        .build()
                    return chain.proceed(retry)
                }
            }
        }

        return response
    }

    private fun tryRefresh(chain: Interceptor.Chain): Pair<String, String>? {
        val refreshToken = tokenStore.refreshToken ?: return null
        return try {
            val json = moshi.adapter(RefreshRequest::class.java)
                .toJson(RefreshRequest(refreshToken))
            val body = json.toRequestBody("application/json".toMediaType())
            val refreshRequest = Request.Builder()
                .url("${baseUrl}auth/refresh")
                .post(body)
                .build()
            val refreshResponse = chain.proceed(refreshRequest)
            if (refreshResponse.isSuccessful) {
                val responseBody = refreshResponse.body?.string() ?: return null
                val adapter = moshi.adapter(com.istre3.app.data.remote.dto.AuthResponse::class.java)
                val auth = adapter.fromJson(responseBody) ?: return null
                tokenStore.save(auth.accessToken, auth.refreshToken)
                Pair(auth.accessToken, auth.refreshToken)
            } else {
                null
            }
        } catch (e: Exception) {
            null
        }
    }
}
