plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
}

android {
    namespace = "com.patlu43patlu.ujicoba"
    compileSdk = 35

    defaultConfig {
        applicationId = "com.patlu43patlu.ujicoba"
        minSdk = 23
        targetSdk = 35
        versionCode = 1
        versionName = "0.1.0"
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

    buildFeatures {
        buildConfig = true
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    kotlinOptions {
        jvmTarget = "17"
    }
}

dependencies {
    implementation("androidx.appcompat:appcompat:1.7.0")
    implementation("live.100ms:room-kit:2.9.88")
}
