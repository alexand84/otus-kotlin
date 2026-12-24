pluginManagement {
    includeBuild("../build-plugin")
    repositories {
        mavenCentral()
        gradlePluginPortal()
    }
}

dependencyResolutionManagement {
    versionCatalogs {
        create("libs") {
            from(files("../gradle/libs.versions.toml"))
        }
    }
}

rootProject.name = "traffic-analyzer"

include(":ta-api-specs")
include(":ta-api-v1")
include(":ta-api-v1-mappers")
include(":ta-backend-api-common")
include(":ta-backend-api-biz")
include(":ta-backend-api-app-common")
include(":ta-backend-api-stubs")
include(":ta-backend-api-ktor")
include(":ta-backend-api-kafka")