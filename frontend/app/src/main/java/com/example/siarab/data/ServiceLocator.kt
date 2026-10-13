package com.example.siarab.data

import android.content.Context
import android.os.Build
import com.example.siarab.BuildConfig

// =============================================================
// PENYEDIA REPOSITORY
// =============================================================
// Dibuat sekali di SiarabApp. Alamat server diatur lewat
// SCANARAB_API_URL (lihat app/build.gradle.kts).

object ServiceLocator {

    @Volatile
    private var instance: ScanArabRepository? = null

    fun init(context: Context) {
        if (instance != null) return
        val storage = PrefsSessionStorage(context)
        val api = ApiClient.create(
            baseUrl = BuildConfig.API_BASE_URL,
            storage = storage,
            enableLogging = BuildConfig.DEBUG
        )
        instance = ScanArabRepository(
            api = api,
            storage = storage,
            deviceInfo = "${Build.MANUFACTURER} ${Build.MODEL} (Android ${Build.VERSION.RELEASE})".take(255)
        )
    }

    val repository: ScanArabRepository
        get() = checkNotNull(instance) { "ServiceLocator.init() belum dipanggil" }
}
