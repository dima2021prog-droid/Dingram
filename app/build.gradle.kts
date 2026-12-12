plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
}

android {
    namespace = "com.dingram.app"
    compileSdk = 35

    defaultConfig {
        applicationId = "com.dingram.app"
        minSdk = 24
        targetSdk = 35
        versionCode = 6
        versionName = "1.2.2"
        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    signingConfigs {
        create("dingram") {
            val storePath = System.getenv("DINGRAM_STORE_FILE")
            if (!storePath.isNullOrBlank()) {
                storeFile = file(storePath)
                storePassword = System.getenv("DINGRAM_STORE_PASSWORD")
                keyAlias = System.getenv("DINGRAM_KEY_ALIAS")
                keyPassword = System.getenv("DINGRAM_KEY_PASSWORD")
            }
        }
    }

    buildTypes {
        debug {
            val hasPersistentKey = !System.getenv("DINGRAM_STORE_FILE").isNullOrBlank()
            if (hasPersistentKey) signingConfig = signingConfigs.getByName("dingram")
        }
        release {
            isMinifyEnabled = false
            signingConfig = signingConfigs.getByName("dingram")
            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro")
        }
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
    implementation("androidx.core:core-ktx:1.15.0")
}
