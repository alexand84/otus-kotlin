plugins {
    id("build-jvm")
}

group = rootProject.group
version = rootProject.version

dependencies {
    api(project(":ta-api-v1"))
    api(project(":ta-backend-api-common"))

    testImplementation(libs.kotlin.test)
    testImplementation(libs.kotlin.test.junit)
    testImplementation(libs.junit.jupiter)
}

tasks.test {
    useJUnitPlatform()
}
