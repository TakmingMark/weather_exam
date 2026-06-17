plugins {
    alias(libs.plugins.weather.android.application)
    alias(libs.plugins.weather.android.application.compose)
    alias(libs.plugins.weather.hilt)
}

android {
    namespace = "com.weather.app"

    defaultConfig {
        applicationId = "com.weather.app"
        versionCode = 1
        versionName = "1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }
}

dependencies {
    implementation(project(":core:data"))
    implementation(project(":core:designsystem"))
    implementation(project(":core:domain"))
    implementation(project(":core:location"))
    implementation(project(":core:navigation"))
    implementation(project(":core:network"))
    implementation(project(":feature:forecast"))
    implementation(project(":feature:cities"))
    implementation(project(":feature:settings"))

    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation(libs.androidx.lifecycle.runtime.compose)
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.compose.material.icons.extended)

    testImplementation(project(":core:testing"))
}

tasks.withType<Test>().configureEach {
    useJUnitPlatform()
}
