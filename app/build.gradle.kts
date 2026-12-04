
plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.compose)

    // Firebase
    id("com.google.gms.google-services")
}

android {
    namespace = "com.findit.ai"

    compileSdk {
        version = release(37)
    }

    defaultConfig {
        applicationId = "com.findit.ai"
        minSdk = 24
        targetSdk = 37
        versionCode = 1
        versionName = "1.0"

        testInstrumentationRunner =
            "androidx.test.runner.AndroidJUnitRunner"
    }

    buildTypes {
        release {
            optimization {
                enable = false
            }
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }

    buildFeatures {
        compose = true
    }
}

dependencies {

    // Existing Compose dependencies
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.compose.material3)
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.ui.graphics)
    implementation(libs.androidx.compose.ui.tooling.preview)
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.lifecycle.runtime.ktx)

    // Firebase BoM
    implementation(platform("com.google.firebase:firebase-bom:35.2.0"))

    // Firebase Authentication
    implementation("com.google.firebase:firebase-auth")

    // Cloud Firestore
    implementation("com.google.firebase:firebase-firestore")
    implementation(libs.androidx.tv.material)

    // Existing testing dependencies
    testImplementation(libs.junit)
    androidTestImplementation(platform(libs.androidx.compose.bom))
    androidTestImplementation(libs.androidx.compose.ui.test.junit4)
    androidTestImplementation(libs.androidx.espresso.core)
    androidTestImplementation(libs.androidx.junit)

    debugImplementation(libs.androidx.compose.ui.test.manifest)
    debugImplementation(libs.androidx.compose.ui.tooling)
    // Firebase Task support for Kotlin Coroutines
    implementation(
        "org.jetbrains.kotlinx:kotlinx-coroutines-play-services:1.10.2"
    )

// ViewModel support
    implementation(
        "androidx.lifecycle:lifecycle-viewmodel-ktx:2.9.4"
    )

// Compose integration for ViewModels
    implementation(
        "androidx.lifecycle:lifecycle-viewmodel-compose:2.9.4"
    )

// Collect StateFlow in Compose
    implementation(
        "androidx.lifecycle:lifecycle-runtime-compose:2.9.4"
    )
    // Firebase BoM
    implementation(platform("com.google.firebase:firebase-bom:35.2.0"))

// Firebase Authentication
    implementation("com.google.firebase:firebase-auth")

// Cloud Firestore
    implementation("com.google.firebase:firebase-firestore")
    implementation(libs.androidx.compose.material.icons.extended)

    // Load images from URLs in Jetpack Compose
    implementation("io.coil-kt:coil-compose:2.7.0")

// Firebase AI Logic (Gemini)
    implementation("com.google.firebase:firebase-ai")

// Firebase App Check Debug Provider
    implementation("com.google.firebase:firebase-appcheck-debug")

}
