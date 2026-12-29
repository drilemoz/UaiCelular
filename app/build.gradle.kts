plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
    id("org.jetbrains.kotlin.plugin.compose")
}

// Nunca incluir credenciais ou keystore no repositório. A CI injeta esses campos via ambiente.
val releaseSigningNames = listOf(
    "MONITOR_SIGNING_STORE_FILE", "MONITOR_SIGNING_STORE_PASSWORD",
    "MONITOR_SIGNING_KEY_ALIAS", "MONITOR_SIGNING_KEY_PASSWORD"
)
val hasReleaseSigning = releaseSigningNames.all { !System.getenv(it).isNullOrBlank() }

android {
    namespace = "alsistemas.uaicelular"
    compileSdk = 36
    buildFeatures { buildConfig = true; compose = true }

    defaultConfig {
        applicationId = "alsistemas.uaicelular"
        minSdk = 26
        targetSdk = 36
        versionCode = 223
        versionName = "0.1.0-alpha.223"
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    kotlinOptions { jvmTarget = "17" }
    signingConfigs {
        if (hasReleaseSigning) {
            create("privateRelease") {
                storeFile = file(System.getenv("MONITOR_SIGNING_STORE_FILE"))
                storePassword = System.getenv("MONITOR_SIGNING_STORE_PASSWORD")
                keyAlias = System.getenv("MONITOR_SIGNING_KEY_ALIAS")
                keyPassword = System.getenv("MONITOR_SIGNING_KEY_PASSWORD")
            }
        }
    }
    buildTypes {
        getByName("release") {
            isMinifyEnabled = false
            if (hasReleaseSigning) {
                signingConfig = signingConfigs.getByName("privateRelease")
            }
        }
    }
}

dependencies {
    implementation(project(":adb-core"))
    implementation(project(":alsistemas-core"))
    // Compose 1.12+ exige compileSdk 37/AGP 9; manter a linha anterior enquanto SDK 36 for obrigatório.
    implementation(platform("androidx.compose:compose-bom:2026.05.01"))
    implementation("androidx.compose.ui:ui")
    implementation("androidx.compose.foundation:foundation")
    implementation("androidx.compose.material3:material3")
    implementation("androidx.activity:activity:1.12.4")
    implementation("org.conscrypt:conscrypt-android:2.5.3")
    implementation("org.bouncycastle:bcpkix-jdk15to18:1.81")
    implementation("com.google.zxing:core:3.5.4")
    testImplementation("junit:junit:4.13.2")
}
