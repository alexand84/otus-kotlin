plugins {
    id("build-jvm")
}

group = rootProject.group
version = rootProject.version

dependencies {
    api(project(":ta-backend-api-biz"))
    api(libs.slf4j.api)
}
