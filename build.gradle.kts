plugins {
    id("com.android.application") version "9.5.0"
    kotlin("plugin.compose") version "2.4.21"
}
android {
    namespace = "io.github.ice909.microgesture"
    compileSdk = 37
    compileSdkMinor = 2
    buildToolsVersion = "37.0.0"
    defaultConfig {
        applicationId = "io.github.ice909.microgesture"
        minSdk = 26
        targetSdk = 36
        versionCode = 6
        versionName = "1.2.1"
    }
    buildFeatures { compose = true; buildConfig = true }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
}
kotlin { compilerOptions { jvmTarget.set(org.jetbrains.kotlin.gradle.dsl.JvmTarget.JVM_17) } }
dependencies {
    testImplementation("junit:junit:4.13.2")
    implementation("androidx.activity:activity-compose:1.13.0")
    implementation("androidx.compose.material3:material3-android:1.4.0")
}
