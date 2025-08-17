plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
    alias(libs.plugins.kotlin.compose)
    // Agregar plugin de Firebase
    id("com.google.gms.google-services")
}

android {
    namespace = "com.example.h20"
    compileSdk = 35

    defaultConfig {
        applicationId = "com.example.h20"
        minSdk = 26  // Cambié de 24 a 26 para MediaProjection
        targetSdk = 35
        versionCode = 1
        versionName = "1.0"
        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    buildTypes {
        release {
            isMinifyEnabled = false
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }

    kotlinOptions {
        jvmTarget = "11"
    }

    buildFeatures {
        compose = true
    }
}

dependencies {
    // Dependencias existentes
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation(libs.androidx.activity.compose)
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.ui)
    implementation(libs.androidx.ui.graphics)
    implementation(libs.androidx.ui.tooling.preview)
    implementation(libs.androidx.material3)
    implementation(libs.androidx.appcompat)
    //implementation(platform("androidx.navigation:navigation-bom:2.9.3")) // This line was the issue in your case

    // Ahora declara tus dependencias de Navigation SIN especificar la versión
    implementation(libs.androidx.navigation.compose)
    implementation(libs.androidx.navigation.fragment.ktx) // Si usas Fragments
    implementation(libs.androidx.navigation.ui.ktx)       // Si usas la UI tradicional con Navigation


    // También necesitas estas (probablemente ya las tienes)
    implementation(libs.androidx.lifecycle.viewmodel.compose)
    implementation(libs.androidx.activity.compose.v182)

    // 🎯 NUEVAS DEPENDENCIAS PARA CONTROL PARENTAL
    implementation(libs.androidx.material.icons.extended)
    // Navigation Compose
    implementation(libs.navigation.compose)

    // Firebase BOM y servicios
    implementation(libs.firebase.storage)
    implementation(libs.firebase.auth)

    // Permission handling para Compose
    implementation(libs.accompanist.permissions)
    implementation(libs.protolite.well.known.types)

    implementation(platform(libs.firebase.bom))
    implementation(libs.firebase.analytics)

    // Testing
    testImplementation(libs.junit)
    androidTestImplementation(libs.androidx.junit)
    androidTestImplementation(libs.androidx.espresso.core)
    androidTestImplementation(platform(libs.androidx.compose.bom))
    androidTestImplementation(libs.androidx.ui.test.junit4)
    debugImplementation(libs.androidx.ui.tooling)
    debugImplementation(libs.androidx.ui.test.manifest)
}