plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
}
android {
    namespace = "com.snakearena.game"
    compileSdk = 35
    defaultConfig {
        applicationId = "com.snakearena.game"
        minSdk = 26
        targetSdk = 35
        versionCode = 8
        versionName = "0.9.9"
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    kotlinOptions { jvmTarget = "17" }
}

dependencies {
    testImplementation("junit:junit:4.13.2")
    testImplementation("org.json:json:20240303")
}
