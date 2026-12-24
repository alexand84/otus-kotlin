plugins {
    id("build-jvm")
    alias(libs.plugins.ktor)
}

group = rootProject.group
version = rootProject.version


application {
    mainClass = "io.ktor.server.netty.EngineMain"
}

dependencies {
    implementation(libs.ktor.server.core)
    implementation(libs.ktor.server.yaml)
    implementation(libs.ktor.server.netty)
    implementation(libs.ktor.server.negotiation)
    implementation(libs.ktor.serialization.jackson)
    implementation(libs.jackson.datatype)
    implementation(libs.ktor.status.pages)
    implementation(libs.logback)

    implementation(project(":ta-api-v1-mappers"))
    implementation(project(":ta-backend-api-biz"))
    implementation(project(":ta-backend-api-app-common"))
    implementation(project(":ta-backend-api-stubs"))

    testImplementation(libs.ktor.server.test.host)
    testImplementation(libs.kotlin.test)
    testImplementation(libs.kotlin.test.junit)
    testImplementation(libs.junit.jupiter)
}

tasks.test {
    useJUnitPlatform()
}