plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
}
android {
    namespace = "pk.lockbizz.helper"
    compileSdk = 34
    defaultConfig {
        applicationId = "pk.lockbizz.tvhelper"
        minSdk = 26; targetSdk = 34
        versionCode = 1; versionName = "1.0.0"
    }
    compileOptions { sourceCompatibility = JavaVersion.VERSION_17; targetCompatibility = JavaVersion.VERSION_17 }
    kotlinOptions { jvmTarget = "17" }
    // Not minified: the TV connection library must stay exactly as shipped.
    buildTypes { release { isMinifyEnabled = false } }
    packaging { resources { excludes += setOf("META-INF/*.kotlin_module", "META-INF/versions/**") } }
}
dependencies {
    // Speaks the TV's debugging protocol over Wi-Fi, with no computer and no adb program.
    implementation("dev.mobile:dadb:1.2.10")
    testImplementation("junit:junit:4.13.2")
}
