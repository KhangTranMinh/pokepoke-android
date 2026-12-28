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
enableFeaturePreview("TYPESAFE_PROJECT_ACCESSORS")
dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        // libs-repo/: file Maven repository committed with the app (libs-repo/README.md); the only source of these groups.
        exclusiveContent {
            forRepository { maven { url = uri("libs-repo") } }
            filter { includeGroupByRegex("com\\.khangtm\\.pokepoke(\\..+)?") }
        }
        // The Flutter engine, which the AARs of the collection page depend on; only that group comes from here.
        exclusiveContent {
            forRepository { maven { url = uri("https://storage.googleapis.com/download.flutter.io") } }
            filter { includeGroup("io.flutter") }
        }
        google()
        mavenCentral()
    }
    versionCatalogs {
        // Catalog của build-logic (SDK, Gradle plugin, thư viện convention plugin tự thêm); `libs` Gradle tự tạo từ gradle/libs.versions.toml.
        create("pokepoke") {
            from(files("gradle/pokepoke.versions.toml"))
        }
        // Thư viện ngoài của :core:* (build-logic không đọc catalog này).
        create("coreLibs") {
            from(files("gradle/core.versions.toml"))
        }
    }
}

rootProject.name = "PokePoke"
include(
    ":app",
    ":core:testing",
    ":core:common-kotlin",
    ":core:common-android",
    ":core:network",
    ":core:connectivity",
    ":core:storage:api",
    ":core:storage:impl",
    ":core:securestorage:api",
    ":core:securestorage:impl",
    ":core:navigation",
    ":core:deeplink",
    ":business:pokemon:api",
    ":business:pokemon:impl",
    ":feature:onboarding:api",
    ":feature:onboarding:impl",
    ":feature:appearance:api",
    ":feature:appearance:impl",
    ":feature:auth:api",
    ":feature:auth:impl",
    ":feature:inappmessage:api",
    ":feature:inappmessage:impl",
    ":feature:main:api",
    ":feature:main:impl",
    ":feature:home:api",
    ":feature:home:impl",
    ":feature:details:api",
    ":feature:details:impl",
    ":feature:explore:api",
    ":feature:explore:impl",
    ":feature:favourite:api",
    ":feature:favourite:impl",
    ":feature:me:api",
    ":feature:me:impl",
    ":feature:quiz:api",
    ":feature:quiz:impl",
    ":feature:payment:api",
    ":feature:payment:impl",
    ":feature:chatbot:api",
    ":feature:chatbot:impl",
    ":feature:pushnotification:api",
    ":feature:pushnotification:impl",
    ":feature:heartbeat:api",
    ":feature:heartbeat:impl",
    ":feature:appupdate:impl",
    ":feature:featureflag:api",
    ":feature:featureflag:impl",
    ":feature:credit:api",
    ":feature:credit:impl",
    ":feature:analytics:api",
    ":feature:analytics:impl",
    ":feature:crossplatform:api",
    ":feature:crossplatform:impl",
    ":ui:designsystem",
    ":ui:state",
    ":ui:translation",
    ":debugtool",
    ":konsist",
)
