pluginManagement {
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

dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        google()
        mavenCentral()
    }
}

rootProject.name = "Scrollbane"

include(":app")
include(":core:designsystem")
include(":core:domain")
include(":core:data")
include(":core:database")
include(":blocker:engine")
include(":feature:onboarding")
include(":feature:home")
include(":feature:schedules")
include(":feature:leaderboard")
include(":feature:screentime")
include(":baselineprofile")
include(":benchmark")
