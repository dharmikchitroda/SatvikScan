plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.compose)
    id("com.google.devtools.ksp")
    id("com.google.gms.google-services")
}

android {

    namespace = "com.satvikscan.app"
    compileSdk = 36

    defaultConfig {
        applicationId = "com.satvikscan.app"
        minSdk = 26
        targetSdk = 36
        versionCode = 6
        versionName = "1.4"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    buildTypes {
        release {
            isMinifyEnabled = true
            isShrinkResources = true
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

    buildFeatures {
        compose = true
    }

    bundle {
        language {
            enableSplit = false
        }
    }
}

dependencies {
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation(libs.androidx.activity.compose)
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.ui.graphics)
    implementation(libs.androidx.compose.ui.tooling.preview)
    implementation(libs.androidx.compose.material3)
    implementation(libs.androidx.compose.foundation.layout)
    implementation(libs.androidx.compose.ui.text)
    implementation(libs.foundation.layout)
    testImplementation(libs.junit)
    androidTestImplementation(libs.androidx.junit)
    androidTestImplementation(libs.androidx.espresso.core)
    androidTestImplementation(platform(libs.androidx.compose.bom))
    androidTestImplementation(libs.androidx.compose.ui.test.junit4)
    debugImplementation(libs.androidx.compose.ui.tooling)
    debugImplementation(libs.androidx.compose.ui.test.manifest)

    //for navigation
    implementation(libs.androidx.navigation.compose)
    
    //camerax
    implementation(libs.androidx.camera.camera2) // camera logic actual
    implementation(libs.androidx.camera.lifecycle) // start or stop
    implementation(libs.androidx.camera.view) // PreviewView

    // viewmodel library
    implementation("androidx.lifecycle:lifecycle-viewmodel-ktx:2.10.0") // ViewModel
    implementation("androidx.lifecycle:lifecycle-runtime-ktx:2.10.0")  // Lifecycles only (without ViewModel or LiveData)
    implementation("androidx.lifecycle:lifecycle-viewmodel-compose:2.10.0") // use compose

    // ML kit library
    implementation("com.google.mlkit:barcode-scanning:17.3.0") // this dependency to bundle the model with your app not a playstore

    // Retrofit
    implementation("com.squareup.retrofit2:retrofit:2.11.0")
    implementation("com.squareup.retrofit2:converter-gson:2.11.0")   // Gson converter (JSON parse karne ke liye)

    // Room
    implementation(libs.androidx.room.runtime)
    implementation(libs.androidx.room.ktx)
    ksp(libs.androidx.room.compiler)

    // coil - load image in our app from api
    implementation("io.coil-kt:coil-compose:2.6.0")
    implementation("io.coil-kt:coil-gif:2.6.0")

    // text recognizaion Ml kit
    implementation("com.google.mlkit:text-recognition:16.0.1")

    // use for AppCompat - setApplicationLocales
    implementation("androidx.appcompat:appcompat:1.7.0")

    // Firebase BoM (Bill of Materials) - version management
    implementation(platform("com.google.firebase:firebase-bom:34.0.0"))

    // Firebase Firestore - Verified Products Database
    implementation("com.google.firebase:firebase-firestore")

    // Firebase Storage - Product Images
    implementation("com.google.firebase:firebase-storage")

    // Splash api
    implementation("androidx.core:core-splashscreen:1.0.1")

}
