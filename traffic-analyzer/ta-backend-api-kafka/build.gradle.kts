plugins {
    id("build-jvm")
    alias(libs.plugins.kotlin.spring)
    alias(libs.plugins.spring.boot)
}

group = rootProject.group
version = rootProject.version

dependencies {
    implementation(platform(libs.spring.boot.dependencies))

    implementation(libs.spring.boot.starter.kafka)
    implementation(libs.spring.boot.starter.jackson)
    implementation(libs.jackson3.kotlin)
    implementation(libs.kotlinx.coroutines.core)

    implementation(project(":ta-api-v1-mappers"))
    implementation(project(":ta-backend-api-app-common"))
    implementation(project(":ta-backend-api-biz"))
    implementation(project(":ta-backend-api-stubs"))

    testImplementation(libs.spring.boot.starter.test)
    testImplementation(libs.testcontainers.kafka)
}

tasks.test {
    useJUnitPlatform()
}

springBoot {
    mainClass.set("me.alexand.traffic.analyzer.backend.app.kafka.KafkaApplicationKt")
}
