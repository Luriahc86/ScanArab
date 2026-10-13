package com.example.siarab.data

import okhttp3.Interceptor
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

// =============================================================
// PEMBUAT KLIEN HTTP
// =============================================================

object ApiClient {

    fun create(
        baseUrl: String,
        storage: SessionStorage,
        enableLogging: Boolean = false
    ): ScanArabApi {

        // Token dibaca ulang di setiap request, jadi setelah login/logout
        // tidak perlu membuat ulang klien.
        val authInterceptor = Interceptor { chain ->
            val token = storage.accessToken
            val request = if (token != null) {
                chain.request().newBuilder()
                    .header("Authorization", "Bearer $token")
                    .build()
            } else {
                chain.request()
            }
            chain.proceed(request)
        }

        val client = OkHttpClient.Builder()
            .addInterceptor(authInterceptor)
            .apply {
                if (enableLogging) {
                    addInterceptor(
                        HttpLoggingInterceptor().apply {
                            level = HttpLoggingInterceptor.Level.BASIC
                        }
                    )
                }
            }
            .connectTimeout(15, TimeUnit.SECONDS)
            // OCR di service ML bisa makan waktu, backend menyarankan minimal 40 detik.
            .readTimeout(45, TimeUnit.SECONDS)
            .writeTimeout(45, TimeUnit.SECONDS)
            .build()

        return Retrofit.Builder()
            .baseUrl(if (baseUrl.endsWith("/")) baseUrl else "$baseUrl/")
            .client(client)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(ScanArabApi::class.java)
    }
}
