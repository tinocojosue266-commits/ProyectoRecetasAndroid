
plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.compose)
}

android {
    namespace = "com.example.proyectorecetas"

    compileSdk {
        version = release(37)
    }

    defaultConfig {
        applicationId = "com.example.proyectorecetas"
        minSdk = 26
        targetSdk = 37
        versionCode = 1
        versionName = "1.0"

        // Dirección de la API
        buildConfigField(
            "String",
            "BASE_URL",
            "\"http://192.168.1.243:5162/api/\""
        )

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
        buildConfig = true
    }
}

dependencies {

    // Compose
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.compose.material3)
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.ui.graphics)
    implementation(libs.androidx.compose.ui.tooling.preview)
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.lifecycle.runtime.ktx)

    // Retrofit y OkHttp
    implementation(libs.retrofitCore)
    implementation(libs.retrofitGson)
    implementation(libs.okhttpCore)
    implementation(libs.okhttpLogger)

    // Coil: visualización de imágenes
    implementation(libs.coil.compose)
    implementation(libs.coil.network.okhttp)

    // Media3: reproducción de videos
    implementation(libs.media3.exoplayer)
    implementation(libs.media3.ui)

    // Pruebas
    testImplementation(libs.junit)

    androidTestImplementation(platform(libs.androidx.compose.bom))
    androidTestImplementation(libs.androidx.compose.ui.test.junit4)
    androidTestImplementation(libs.androidx.espresso.core)
    androidTestImplementation(libs.androidx.junit)

    // Depuración
    debugImplementation(libs.androidx.compose.ui.test.manifest)
    debugImplementation(libs.androidx.compose.ui.tooling)
}
