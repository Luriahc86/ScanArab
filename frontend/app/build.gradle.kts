import java.util.Properties
import java.net.URI

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.compose)
}

val localConfig = Properties().apply {
    rootProject.file("local.properties").takeIf { it.exists() }?.inputStream()?.use { load(it) }
}
fun frontendSetting(name: String, fallback: String): String =
    providers.gradleProperty(name).orNull ?: System.getenv(name) ?: localConfig.getProperty(name) ?: fallback

android {
    namespace = "com.example.siarab"
    compileSdk {
        version = release(37)
    }

    defaultConfig {
        applicationId = "com.example.siarab"
        minSdk = 24
        targetSdk = 37
        versionCode = 16
        versionName = "1.2.12"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"

        // Alamat backend. Bawaan 10.0.2.2 = komputer host dari dalam emulator.
        // Untuk HP fisik, tambahkan di gradle.properties / local.properties:
        //   SCANARAB_API_URL=http://<ip-laptop>:8001/api/v1/
        val apiBaseUrl = frontendSetting("SCANARAB_API_URL", "http://10.0.2.2:8001/api/v1/").trim().trimEnd('/') + "/"
        val apiUri = URI(apiBaseUrl)
        require(apiUri.scheme in listOf("http", "https") && apiUri.host != null && apiUri.userInfo == null && apiUri.query == null && apiUri.fragment == null) {
            "SCANARAB_API_URL harus berupa URL HTTP(S) API tanpa kredensial, query, atau fragment."
        }
        buildConfigField("String", "API_BASE_URL", "\"$apiBaseUrl\"")
        // Hari statistik mengikuti TIMEZONE_OFFSET_HOURS server (bawaan WIB), bukan zona HP.
        val statsOffset = frontendSetting("SCANARAB_STATS_UTC_OFFSET", "7").toInt()
        require(statsOffset in -12..14)
        buildConfigField("int", "STATS_UTC_OFFSET", statsOffset.toString())
    }

    buildTypes {
        debug {
            // Pasang build lokal berdampingan dengan aplikasi yang sudah ada di HP.
            applicationIdSuffix = ".debug"
            // Backend lokal belum pakai HTTPS, jadi HTTP biasa diizinkan khusus build debug.
            manifestPlaceholders["usesCleartextTraffic"] = "true"
        }
        release {
            manifestPlaceholders["usesCleartextTraffic"] = "false"
            val releaseRequested = gradle.startParameter.taskNames.any { it.contains("release", ignoreCase = true) }
            if (releaseRequested) {
                require(frontendSetting("SCANARAB_API_URL", "").startsWith("https://")) {
                    "Build rilis membutuhkan SCANARAB_API_URL HTTPS."
                }
                val storePath = System.getenv("SCANARAB_RELEASE_STORE_FILE")
                val storePassword = System.getenv("SCANARAB_RELEASE_STORE_PASSWORD")
                val keyPasswordValue = System.getenv("SCANARAB_RELEASE_KEY_PASSWORD")
                require(!storePath.isNullOrBlank() && !storePassword.isNullOrBlank() && !keyPasswordValue.isNullOrBlank()) {
                    "Keystore rilis belum dikonfigurasi. Gunakan scripts/build_release.ps1."
                }
                signingConfig = signingConfigs.create("scanarabRelease") {
                    storeFile = file(storePath!!)
                    this.storePassword = storePassword
                    keyAlias = "scanarab"
                    keyPassword = keyPasswordValue
                }
            }
            optimization {
                enable = false
            }
        }
    }
    testOptions {
        unitTests.all {
            // Test integrasi ke backend sungguhan hanya jalan kalau alamatnya diberikan:
            //   gradlew testDebugUnitTest -PSCANARAB_TEST_API_URL=http://localhost:8001/api/v1/
            it.systemProperty(
                "scanarab.testApiUrl",
                (project.findProperty("SCANARAB_TEST_API_URL") as String?) ?: ""
            )
            it.systemProperty("scanarab.allowMutationTests", providers.gradleProperty("SCANARAB_ALLOW_MUTATION_TESTS").orNull ?: "false")
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
    buildFeatures {
        compose = true
        buildConfig = true
    }
}

dependencies {
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.compose.foundation)
    implementation(libs.androidx.compose.material3)
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.ui.graphics)
    implementation(libs.androidx.compose.ui.tooling.preview)
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    testImplementation(libs.junit)
    androidTestImplementation(platform(libs.androidx.compose.bom))
    androidTestImplementation(libs.androidx.compose.ui.test.junit4)
    androidTestImplementation(libs.androidx.espresso.core)
    androidTestImplementation(libs.androidx.junit)
    debugImplementation(libs.androidx.compose.ui.test.manifest)
    debugImplementation(libs.androidx.compose.ui.tooling)
    // Native library CameraX lama tidak selaras untuk perangkat dengan halaman 16 KB.
    val cameraxVersion = "1.6.2"
    implementation("androidx.camera:camera-core:$cameraxVersion")
    implementation("androidx.camera:camera-camera2:$cameraxVersion")
    implementation("androidx.camera:camera-lifecycle:$cameraxVersion")
    implementation("androidx.camera:camera-view:$cameraxVersion")
    implementation("androidx.graphics:graphics-path:1.1.0")
    implementation("androidx.navigation:navigation-compose:2.9.0")
    implementation("androidx.compose.material:material-icons-extended")
    implementation("androidx.core:core-splashscreen:1.0.1")
    implementation("com.squareup.retrofit2:retrofit:2.11.0")
    implementation("com.squareup.retrofit2:converter-gson:2.11.0")
    implementation("com.squareup.okhttp3:okhttp:4.12.0")
    implementation("com.squareup.okhttp3:logging-interceptor:4.12.0")
    testImplementation("com.squareup.okhttp3:mockwebserver:4.12.0")
    androidTestImplementation("com.squareup.okhttp3:mockwebserver:4.12.0")
}
