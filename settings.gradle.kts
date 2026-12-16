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

dependencyResolutionManagement {
    repositoriesMode = RepositoriesMode.FAIL_ON_PROJECT_REPOS
    repositories {
        google {
            content {
                includeGroupByRegex("com\\.android.*")
                includeGroupByRegex("com\\.google.*")
                includeGroupByRegex("androidx.*")
            }
        }
        mavenCentral()
    }
}

check(JavaVersion.current().isCompatibleWith(JavaVersion.VERSION_17)) {
    """
    This project requires JDK 17+ but it is currently using JDK ${JavaVersion.current()}.
    Java Home: [${System.getProperty("java.home")}]
    https://developer.android.com/build/jdks#jdk-config-in-studio
    """.trimIndent()
}

rootProject.name = "InstoreOrdering"

enableFeaturePreview("TYPESAFE_PROJECT_ACCESSORS")
include(":app")
include(":baselineprofile")
include(":core:common")
include(":core:designsystem")
include(":core:network")
include(":core:data")
include(":core:model")
include(":core:database")
include(":core:datastore")
include(":core:datastore-proto")
include(":core:navigation")
include(":core:navigation-model")
include(":core:ui")
include(":core:domain")
include(":lint")
include(":core:hardware:scanner")
include(":feature:login:api")
include(":feature:login:impl")
include(":feature:inspector:api")
include(":feature:inspector:impl")
include(":feature:profile:impl")
include(":feature:profile:api")
include(":feature:customer:impl")
include(":feature:customer:api")
include(":feature:cart:impl")
include(":feature:cart:api")
include(":feature:receipt:impl")
include(":feature:receipt:api")
include(":feature:profile:orderdetail:impl")
