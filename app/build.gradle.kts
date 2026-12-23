plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
}

android {
    namespace = "com.patlu43patlu.ujicoba"
    compileSdk = 35

    defaultConfig {
        applicationId = "com.patlu43patlu.ujicoba"
        minSdk = 24
        targetSdk = 35
        versionCode = 12
        versionName = "0.2.10"
    }

    flavorDimensions += "role"
    productFlavors {
        create("parent") {
            dimension = "role"
            applicationIdSuffix = ".parent"
            versionNameSuffix = "-parent"
            buildConfigField("String", "APP_ROLE", "\"Parent\"")
        }
        create("child") {
            dimension = "role"
            applicationIdSuffix = ".child"
            versionNameSuffix = "-child"
            buildConfigField("String", "APP_ROLE", "\"Child\"")
        }
    }

    buildFeatures { buildConfig = true }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    kotlinOptions { jvmTarget = "17" }
}

dependencies {
    implementation("androidx.appcompat:appcompat:1.7.0")
    implementation("androidx.lifecycle:lifecycle-runtime-ktx:2.9.4")
    implementation("live.videosdk:rtc-android-sdk:3.0.3")
}
