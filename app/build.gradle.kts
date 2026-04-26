plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
    id("kotlin-kapt")
}

android {
    namespace   = "com.oneui.calculatorwidget"
    compileSdk  = 36  // Android 16

    defaultConfig {
        applicationId   = "com.oneui.calculatorwidget"
        minSdk          = 31  // Android 12 — VibratorManager, Material You
        targetSdk       = 36  // Android 16
        versionCode     = 1
        versionName     = "1.0.0"

        // Required for 16 KB page size (Android 15+)
        ndk {
            abiFilters += listOf("arm64-v8a", "x86_64")
        }
    }

    buildFeatures {
        compose = true
    }

    composeOptions {
        kotlinCompilerExtensionVersion = "1.5.14"
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    kotlinOptions {
        jvmTarget = "17"
    }

    // 16 KB page size alignment — Android 16 requirement
    packaging {
        jniLibs {
            useLegacyPackaging = false
        }
    }

    buildTypes {
        release {
            isMinifyEnabled   = true
            isShrinkResources = true
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
        }
        debug {
            applicationIdSuffix = ".debug"
        }
    }
}

dependencies {
    val composeBom = platform("androidx.compose:compose-bom:2024.12.01")
    implementation(composeBom)

    // ── Jetpack Compose ──────────────────────────────────────────
    implementation("androidx.compose.ui:ui")
    implementation("androidx.compose.ui:ui-tooling-preview")
    implementation("androidx.compose.material3:material3")
    implementation("androidx.compose.material3:material3-window-size-class")
    implementation("androidx.activity:activity-compose:1.9.3")

    // ── Glance (Widget) ──────────────────────────────────────────
    // Glance for AppWidgets — includes RemoteViews bridge
    implementation("androidx.glance:glance-appwidget:1.1.1")
    // Glance Material3 theme support (Material You dynamic colors in widgets)
    implementation("androidx.glance:glance-material3:1.1.1")

    // ── DataStore (widget state persistence) ─────────────────────
    implementation("androidx.datastore:datastore-preferences:1.1.1")

    // ── Lifecycle / Coroutines ───────────────────────────────────
    implementation("androidx.lifecycle:lifecycle-viewmodel-compose:2.8.7")
    implementation("androidx.lifecycle:lifecycle-runtime-compose:2.8.7")
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-android:1.8.1")

    // ── Core ─────────────────────────────────────────────────────
    implementation("androidx.core:core-ktx:1.15.0")
    implementation("androidx.core:core-splashscreen:1.0.1")

    // ── Dynamic Colors (Material You) ────────────────────────────
    implementation("com.google.android.material:material:1.12.0")

    // ── Debug ────────────────────────────────────────────────────
    debugImplementation("androidx.compose.ui:ui-tooling")
    debugImplementation("androidx.compose.ui:ui-test-manifest")

    // ── Testing ──────────────────────────────────────────────────
    testImplementation("junit:junit:4.13.2")
    testImplementation("org.jetbrains.kotlinx:kotlinx-coroutines-test:1.8.1")
    androidTestImplementation("androidx.test.ext:junit:1.2.1")
    androidTestImplementation("androidx.test.espresso:espresso-core:3.6.1")
    androidTestImplementation(composeBom)
    androidTestImplementation("androidx.compose.ui:ui-test-junit4")
}
