plugins {
    alias(libs.plugins.weather.jvm.library)
}

dependencies {
    api(libs.junit.jupiter.api)
    api(libs.junit.jupiter.params)
    api(libs.mockk)
    api(libs.kotlinx.coroutines.test)
    api(libs.turbine)
    api(libs.junit.jupiter.engine)
    api(libs.junit.platform.launcher)
}
