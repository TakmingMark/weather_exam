plugins {
    alias(libs.plugins.weather.android.library)
    alias(libs.plugins.weather.android.library.compose)
}

android {
    namespace = "com.weather.core.ui"
}

dependencies {
    implementation(project(":core:domain"))
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.activity.compose)
}
