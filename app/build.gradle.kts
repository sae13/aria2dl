plugins { id("com.android.application") }

android {
    namespace = "com.saebm.aria2dl"
    compileSdk = 35

    defaultConfig {
        applicationId = "com.saebm.aria2dl"
        minSdk = 23
        targetSdk = 35
        versionCode = (System.getenv("ANDROID_VERSION_CODE") ?: "2").toInt()
        versionName = System.getenv("ANDROID_VERSION_NAME") ?: "1.1.0"
        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    signingConfigs {
        if (!System.getenv("ANDROID_RELEASE_KEYSTORE").isNullOrBlank()) {
            create("release") {
                storeFile = file(System.getenv("ANDROID_RELEASE_KEYSTORE"))
                storePassword = System.getenv("ANDROID_RELEASE_STORE_PASSWORD")
                keyAlias = System.getenv("ANDROID_RELEASE_KEY_ALIAS")
                keyPassword = System.getenv("ANDROID_RELEASE_KEY_PASSWORD")
            }
        }
    }
    buildTypes {
        release {
            isMinifyEnabled = false
            signingConfig = signingConfigs.findByName("release")
        }
    }
    packaging { jniLibs { useLegacyPackaging = true } }
    compileOptions { sourceCompatibility = JavaVersion.VERSION_17; targetCompatibility = JavaVersion.VERSION_17 }
}

dependencies {
    testImplementation("junit:junit:4.13.2")
}
