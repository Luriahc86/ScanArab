package com.example.siarab.data.remote

import com.example.siarab.BuildConfig
import com.example.siarab.data.local.TokenStore
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

// =============================================================
// API CLIENT
// =============================================================

object ApiClient {

    fun create(tokenStore: TokenStore): SiarabApi {

        val logging = HttpLoggingInterceptor().apply {
            level =
                if (BuildConfig.DEBUG) HttpLoggingInterceptor.Level.BASIC
                else HttpLoggingInterceptor.Level.NONE
        }

        val client = OkHttpClient.Builder()
            .addInterceptor { chain ->
                val token = tokenStore.accessToken
                val request =
                    if (token.isNullOrBlank()) chain.request()
                    else chain.request().newBuilder()
                        .header("Authorization", "Bearer $token")
                        .build()
                chain.proceed(request)
            }
            .addInterceptor(logging)
            .connectTimeout(15, TimeUnit.SECONDS)
            // Backend: OCR di GPU bisa lama, timeout minimal 40 detik.
            .readTimeout(60, TimeUnit.SECONDS)
            .writeTimeout(60, TimeUnit.SECONDS)
            .build()

        return Retrofit.Builder()
            .baseUrl(BuildConfig.API_BASE_URL)
            .client(client)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(SiarabApi::class.java)
    }
}
