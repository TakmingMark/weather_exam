plugins {
    alias(libs.plugins.weather.android.library)
    alias(libs.plugins.weather.hilt)
}

android {
    namespace = "com.weather.core.data"
}

dependencies {
    implementation(project(":core:domain"))
    implementation(project(":core:network"))

    // safeApiCall classifies retrofit2.HttpException; :core:network keeps Retrofit internal,
    implementation(libs.retrofit.core)

    testImplementation(libs.junit.jupiter.api)
    testImplementation(libs.junit.jupiter.params)
    testImplementation(libs.mockk)
    testImplementation(libs.kotlinx.coroutines.test)
    testImplementation(libs.okhttp.core)
    testRuntimeOnly(libs.junit.jupiter.engine)
    testRuntimeOnly(libs.junit.platform.launcher)
}

tasks.withType<Test>().configureEach {
    useJUnitPlatform()
}
