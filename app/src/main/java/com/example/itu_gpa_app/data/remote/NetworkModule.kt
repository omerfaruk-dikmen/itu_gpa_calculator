package com.example.itu_gpa_app.data.remote

import com.example.itu_gpa_app.BuildConfig
import com.example.itu_gpa_app.data.local.SessionStore
import com.example.itu_gpa_app.data.model.RefreshTokenRequest
import kotlinx.coroutines.runBlocking
import okhttp3.Authenticator
import okhttp3.Interceptor
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.Response
import okhttp3.Route
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

class NetworkModule(private val sessionStore: SessionStore) {
    private val baseUrl = BuildConfig.SUPABASE_URL.ifBlank {
        error("SUPABASE_URL local.properties içinde tanımlanmalı")
    }
    private val apiKey = BuildConfig.SUPABASE_PUBLISHABLE_KEY.ifBlank {
        error("SUPABASE_PUBLISHABLE_KEY local.properties içinde tanımlanmalı")
    }

    private val apiKeyInterceptor = Interceptor { chain ->
        chain.proceed(chain.request().newBuilder().header("apikey", apiKey).build())
    }

    private val authClient = OkHttpClient.Builder()
        .addInterceptor(apiKeyInterceptor)
        .addInterceptor(logging())
        .build()

    val authApi: AuthApi = retrofit(authClient).create(AuthApi::class.java)

    private val databaseClient = OkHttpClient.Builder()
        .addInterceptor(apiKeyInterceptor)
        .addInterceptor { chain ->
            val token = sessionStore.get()?.accessToken
            val request = chain.request().newBuilder().apply {
                if (token != null) header("Authorization", "Bearer $token")
            }.build()
            chain.proceed(request)
        }
        .authenticator(TokenAuthenticator(sessionStore) { authApi })
        .addInterceptor(logging())
        .build()

    val databaseApi: DatabaseApi = retrofit(databaseClient).create(DatabaseApi::class.java)

    private fun retrofit(client: OkHttpClient) = Retrofit.Builder()
        .baseUrl(baseUrl)
        .client(client)
        .addConverterFactory(GsonConverterFactory.create())
        .build()

    private fun logging() = HttpLoggingInterceptor().apply {
        level = if (BuildConfig.DEBUG) HttpLoggingInterceptor.Level.BASIC else HttpLoggingInterceptor.Level.NONE
        redactHeader("apikey")
        redactHeader("Authorization")
    }
}

private class TokenAuthenticator(
    private val sessionStore: SessionStore,
    private val authApi: () -> AuthApi
) : Authenticator {
    override fun authenticate(route: Route?, response: Response): Request? {
        if (responseCount(response) >= 2) return null
        val session = sessionStore.get() ?: return null
        val refreshed = runBlocking {
            authApi().refresh(request = RefreshTokenRequest(session.refreshToken))
        }
        if (!refreshed.isSuccessful) {
            sessionStore.clear()
            return null
        }
        val body = refreshed.body() ?: return null
        val access = body.accessToken ?: return null
        val refresh = body.refreshToken ?: session.refreshToken
        sessionStore.updateTokens(access, refresh)
        return response.request.newBuilder().header("Authorization", "Bearer $access").build()
    }

    private fun responseCount(response: Response): Int {
        var current: Response? = response
        var count = 1
        while (current?.priorResponse != null) {
            count++
            current = current.priorResponse
        }
        return count
    }
}
