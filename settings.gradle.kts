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

rootProject.name = "BeforeAfterReportPro"

include(":app")
include(":core:common")
include(":core:designsystem")
include(":core:database")
include(":core:camera")
include(":core:pdf")
include(":core:billing")
include(":core:analytics")
include(":feature:reports")
include(":feature:capture")
include(":feature:annotate")
include(":feature:templates")
include(":feature:paywall")
