plugins {
    alias(libs.plugins.weather.android.feature)
}

android {
    namespace = "com.weather.feature.cities"
}

dependencies {
    implementation(project(":core:domain"))
    implementation(project(":core:designsystem"))
    implementation(project(":core:navigation"))

    testImplementation(project(":core:testing"))
}

tasks.withType<Test>().configureEach {
    useJUnitPlatform()
}
