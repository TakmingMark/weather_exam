plugins {
    alias(libs.plugins.weather.android.library)
    alias(libs.plugins.weather.hilt)
}

android {
    namespace = "com.weather.core.location"
}

dependencies {
    implementation(project(":core:domain"))

    implementation(libs.play.services.location)
    implementation(libs.kotlinx.coroutines.core)
}
