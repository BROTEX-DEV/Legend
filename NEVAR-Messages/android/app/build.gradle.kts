plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
}

android {
    namespace = "ir.nevar.messages"
    compileSdk = 35

    defaultConfig {
        applicationId = "ir.nevar.messages"
        minSdk = 26
        targetSdk = 32
        versionCode = 1
        versionName = "1.0.0"
    }
}

kotlin { jvmToolchain(17) }
