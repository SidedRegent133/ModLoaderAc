// language: Kotlin DSL | file: app/build.gradle.kts | runtime: Android 8+ arm64 | target: APK with bundled injector asset
plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
}

android {
    namespace = "com.example.soinjector"
    compileSdk = 34

    defaultConfig {
        applicationId = "com.example.soinjector"
        minSdk = 26
        targetSdk = 34
        versionCode = 1
        versionName = "0.1"
        ndk { abiFilters += listOf("arm64-v8a") }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    kotlinOptions { jvmTarget = "17" }
}
