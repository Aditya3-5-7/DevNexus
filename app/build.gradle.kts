plugins {
    id("com.android.application")
    id("com.google.gms.google-services")
    // Note: Do NOT add the 'org.jetbrains.kotlin.android' plugin here
    // since your core application source files are entirely Java.
}

android {
    namespace = "com.example.b2b"
    compileSdk = 34

    defaultConfig {
        applicationId = "com.example.b2b"
        minSdk = 24
        targetSdk = 34
        versionCode = 1
        versionName = "1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    buildTypes {
        release {
            // Recommendation: Consider flipping this to 'true' for production deployments
            // to safely obfuscate secure business logic and cryptographic classes.
            isMinifyEnabled = false
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
        }
    }

    // Upgraded standard project toolchain configuration matrix from Java 11 to Java 17
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    buildFeatures {
        viewBinding = true
    }
}

dependencies {
    // ── CORE INTERFACE & MATERIAL LAYOUT RENDERING ENGINE ──
    implementation("androidx.appcompat:appcompat:1.6.1")
    implementation("com.google.android.material:material:1.11.0")
    implementation("androidx.activity:activity:1.8.0")
    implementation("androidx.constraintlayout:constraintlayout:2.1.4")
    implementation("androidx.recyclerview:recyclerview:1.3.2")

    // ── FIREBASE / GOOGLE SIGN-IN ──
    // Import the Firebase BoM — controls versions for all Firebase libraries below.
    // Don't specify versions on individual Firebase deps when using the BoM.
    implementation(platform("com.google.firebase:firebase-bom:34.15.0"))
    implementation("com.google.firebase:firebase-auth")
    implementation("com.google.android.gms:play-services-auth:21.2.0")

    // ── NATIVE UI ROUTING & NAVIGATION FRAMEWORKS ──
    implementation("androidx.navigation:navigation-fragment:2.7.6")
    implementation("androidx.navigation:navigation-ui:2.7.6")

    // ── FRAMEWORK RUNTIME TESTING ENVIRONMENT ──
    testImplementation("junit:junit:4.13.2")
    androidTestImplementation("androidx.test.ext:junit:1.1.5")
    androidTestImplementation("androidx.test.espresso:espresso-core:3.5.1")
}