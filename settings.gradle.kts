pluginManagement {
    includeBuild("build-logic")
    repositories {
        google {
            content {
                includeGroupByRegex("com\\.android.*")
                includeGroupByRegex("com\\.google.*")
                includeGroupByRegex("androidx.*")
            }
        }
        mavenCentral()
        gradlePluginPortal()
    }
}
plugins {
    id("org.gradle.toolchains.foojay-resolver-convention") version "1.0.0"
}
dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        google()
        mavenCentral()
    }
}

rootProject.name = "weather_exam"
include(":app")
include(":core:domain")
include(":core:network")
include(":core:data")
include(":core:designsystem")
include(":core:ui")
include(":core:location")
include(":core:navigation")
include(":core:testing")
include(":feature:forecast")
include(":feature:cities")
include(":feature:settings")
