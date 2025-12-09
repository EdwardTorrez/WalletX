plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.jetbrains.kotlin.android)
    id("kotlin-kapt")
}

android {
    namespace = "com.ia.walletx"
    compileSdk = 36

    defaultConfig {
        applicationId = "com.ia.walletx"
        minSdk = 29
        targetSdk = 34
        versionCode = 1
        versionName = "1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"


//        val geminiApiKey: String = rootProject.findProperty("GEMINI_API_KEY") as String
//        buildConfigField("String", "GEMINI_API_KEY", "\"$geminiApiKey\"")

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
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    kotlinOptions {
        jvmTarget = "17"
    }
    buildFeatures {
        viewBinding = true
    }
}

configurations.all {
    resolutionStrategy {
        force("androidx.lifecycle:lifecycle-runtime-compose-android:2.8.0")
        force("io.ktor:ktor-client-core:2.3.9")
        force("io.ktor:ktor-client-okhttp:2.3.9")
        force("io.ktor:ktor-client-logging:2.3.9")
        force("io.ktor:ktor-client-content-negotiation:2.3.9")
        force("io.ktor:ktor-serialization-gson:2.3.9")
    }
}

dependencies {

    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.appcompat)
    implementation(libs.material)
    implementation(libs.androidx.constraintlayout)
    implementation(libs.androidx.lifecycle.livedata.ktx)
    implementation(libs.androidx.lifecycle.viewmodel.ktx)
    implementation(libs.androidx.navigation.fragment.ktx)
    implementation(libs.androidx.navigation.ui.ktx)
    implementation(libs.androidx.material3.android)
//    implementation(libs.firebase.ai)
    implementation(libs.androidx.room.common.jvm)
    implementation(libs.androidx.room.runtime.android)
    testImplementation(libs.junit)
    androidTestImplementation(libs.androidx.junit)
    androidTestImplementation(libs.androidx.espresso.core)
    implementation(libs.androidx.lifecycle.runtime.compose.android)
    implementation(libs.speeddial)
    implementation(libs.glide)

    implementation(libs.google.ai.client.generativeai)

    implementation(libs.gson)

//    implementation(libs.google.ai.client)

    implementation(libs.ktor.client.core)
    implementation(libs.ktor.client.okhttp)
    implementation(libs.ktor.client.logging)
    implementation(libs.ktor.client.content.negotiation)
    implementation(libs.ktor.serialization.gson)
    kapt(libs.androidx.room.compiler)
    kapt(libs.glide.compiler)
//
//    implementation("io.ktor:ktor-client-core:2.3.9")
//    implementation("io.ktor:ktor-client-okhttp:2.3.9")

}