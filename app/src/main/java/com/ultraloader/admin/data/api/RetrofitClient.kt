package com.ultraloader.admin.data.api

import com.ultraloader.admin.BuildConfig
import com.ultraloader.admin.security.SessionManager
import okhttp3.Interceptor
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

class RetrofitClient(private val sessionManager: SessionManager) {

    @Volatile
    private var cachedBaseUrl: String = ""

    @Volatile
    private var cachedService: UltraLoaderApiService? = null

    private val authInterceptor = Interceptor { chain ->
        val token = sessionManager.currentToken()
        val original = chain.request()
        val builder = original.newBuilder()
            .header("Accept", "application/json")
        if (token.isNotBlank() &&
            !original.url.encodedPath.endsWith("/login")
        ) {
            builder.header("Authorization", "Bearer $token")
        }
        chain.proceed(builder.build())
    }

    private val okHttpClient: OkHttpClient by lazy {
        val logger = HttpLoggingInterceptor().apply {
            level = if (BuildConfig.DEBUG) {
                HttpLoggingInterceptor.Level.BASIC
            } else {
                HttpLoggingInterceptor.Level.NONE
            }
        }
        OkHttpClient.Builder()
            .addInterceptor(authInterceptor)
            .addInterceptor(logger)
            .connectTimeout(20, TimeUnit.SECONDS)
            .readTimeout(30, TimeUnit.SECONDS)
            .writeTimeout(60, TimeUnit.SECONDS)
            .build()
    }

    fun api(): UltraLoaderApiService {
        val baseUrl = sessionManager.currentBaseUrl().ifBlank { BuildConfig.BASE_URL }
        val normalized = if (baseUrl.endsWith("/")) baseUrl else "$baseUrl/"
        val existing = cachedService
        if (existing != null && cachedBaseUrl == normalized) {
            return existing
        }
        synchronized(this) {
            val recheck = cachedService
            if (recheck != null && cachedBaseUrl == normalized) {
                return recheck
            }
            val retrofit = Retrofit.Builder()
                .baseUrl(normalized)
                .client(okHttpClient)
                .addConverterFactory(GsonConverterFactory.create())
                .build()
            val created = retrofit.create(UltraLoaderApiService::class.java)
            cachedBaseUrl = normalized
            cachedService = created
            return created
        }
    }
}
