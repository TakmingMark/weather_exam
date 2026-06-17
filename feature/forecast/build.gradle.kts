plugins {
    alias(libs.plugins.weather.android.feature)
}

android {
    namespace = "com.weather.feature.forecast"
}

dependencies {
    implementation(project(":core:domain"))
    implementation(project(":core:designsystem"))
    implementation(project(":core:navigation"))
    implementation(project(":core:ui"))

    testImplementation(project(":core:testing"))
}

tasks.withType<Test>().configureEach {
    useJUnitPlatform()
}
