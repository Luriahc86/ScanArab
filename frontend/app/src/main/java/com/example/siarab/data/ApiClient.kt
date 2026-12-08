package com.example.siarab.data

import okhttp3.Interceptor
import okhttp3.ConnectionPool
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit
import java.io.IOException

// GET bersifat baca-saja dan boleh dicoba sekali lagi setelah sambungan terputus.
internal fun OkHttpClient.Builder.resilientReads(): OkHttpClient.Builder =
    addInterceptor { chain ->
        val request = chain.request()
        try {
            chain.proceed(request)
        } catch (error: IOException) {
            if (request.method != "GET" || chain.call().isCanceled()) throw error
            chain.proceed(request)
        }
    }.connectionPool(ConnectionPool(0, 1, TimeUnit.SECONDS))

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
            val anonymous = chain.request().header("X-ScanArab-Anonymous") == "true" ||
                chain.request().url.encodedPath.contains("/guest/quiz/")
            val request = chain.request().newBuilder()
                .removeHeader("X-ScanArab-Anonymous")
                // ngrok versi gratis bisa menyisipkan halaman peringatan HTML untuk
                // pengunjung baru; header ini membuat request API selalu diteruskan.
                // Tidak berpengaruh apa pun kalau backend tidak lewat ngrok.
                .header("ngrok-skip-browser-warning", "true")
                .apply {
                    if (token != null && !anonymous) header("Authorization", "Bearer $token")
                }
                .build()
            chain.proceed(request)
        }

        val client = OkHttpClient.Builder()
            .addInterceptor(authInterceptor)
            .resilientReads()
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
            // Local CPU OCR/translation can take over a minute; allow time for inference.
            .readTimeout(180, TimeUnit.SECONDS)
            .writeTimeout(60, TimeUnit.SECONDS)
            .callTimeout(210, TimeUnit.SECONDS)
            // Tulisan tidak diulang otomatis; submit kuis dapat diulang aman secara manual.
            .retryOnConnectionFailure(false)
            .build()

        return Retrofit.Builder()
            .baseUrl(if (baseUrl.endsWith("/")) baseUrl else "$baseUrl/")
            .client(client)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(ScanArabApi::class.java)
    }
}
