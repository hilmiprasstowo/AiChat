plugins {
    alias(libs.plugins.android.application)
}

android {
    namespace = "com.example.chatai"
    compileSdk = 36

    defaultConfig {
        applicationId = "com.example.chatai"
        minSdk = 24
        targetSdk = 34
        versionCode = 1
        versionName = "1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
        
        ndk {
            abiFilters.add("arm64-v8a")
        }
    }
    
    // Add this block to prevent compressing the AI model
    aaptOptions {
        noCompress.add("gguf")
        noCompress.add("bin") 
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
        sourceCompatibility = JavaVersion.VERSION_1_8
        targetCompatibility = JavaVersion.VERSION_1_8
    }
}

dependencies {
    implementation(libs.appcompat)
    implementation(libs.material)
    implementation(libs.activity)
    implementation(libs.constraintlayout)
    
    // Image Loading
    implementation("com.github.bumptech.glide:glide:4.16.0")
    
    // JSON Parsing
    implementation("com.google.code.gson:gson:2.10.1")

    // MediaPipe LLM
    implementation("com.google.mediapipe:tasks-genai:0.10.14")

    testImplementation(libs.junit)
    androidTestImplementation(libs.ext.junit)
    androidTestImplementation(libs.espresso.core)
}