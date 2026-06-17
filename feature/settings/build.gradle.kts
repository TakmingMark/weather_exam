plugins {
    alias(libs.plugins.weather.android.feature)
}

android {
    namespace = "com.weather.feature.settings"
}

dependencies {
    implementation(project(":core:domain"))
    implementation(project(":core:designsystem"))

    testImplementation(project(":core:testing"))
}

tasks.withType<Test>().configureEach {
    useJUnitPlatform()
}
