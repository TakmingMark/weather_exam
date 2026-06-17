plugins {
    alias(libs.plugins.weather.android.library)
    alias(libs.plugins.weather.hilt)
    alias(libs.plugins.kotlin.serialization)
}

android {
    namespace = "com.weather.core.navigation"
}

dependencies {
    api(libs.androidx.navigation.compose)
    implementation(libs.kotlinx.coroutines.core)
}
