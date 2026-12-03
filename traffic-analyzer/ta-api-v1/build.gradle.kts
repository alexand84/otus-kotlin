plugins {
    id("build-jvm")
    alias(libs.plugins.openapi.generator)
}

// Конфигурация для получения zip-архива со спецификациями из проекта ta-api-specs
val specsFromLib = configurations.create("specsFromLib") {
    isCanBeResolved = true
    isCanBeConsumed = false
}

dependencies {
    specsFromLib(project(path = ":ta-api-specs", configuration = "specsArchive"))

    implementation(libs.jackson.kotlin)
    implementation(libs.jackson.datatype)
    testImplementation(libs.kotlin.test)
    testImplementation(libs.kotlin.test.junit)
    testImplementation(libs.junit.jupiter)
}

tasks.test {
    useJUnitPlatform()
}

val specDir = layout.buildDirectory.dir("specs")

// Распаковка архива со спецификациями
val extractLibSpecs = tasks.register<Sync>("extractLibSpecs") {
    description = "Извлекаем содержимое архива во временную директорию"
    dependsOn(specsFromLib)
    from(provider { specsFromLib.files.map { zipTree(it) } })
    into(specDir)
}

val generatedSources = layout.buildDirectory.dir("generate-resources/main/src/main/kotlin")

openApiGenerate {
    val openapiGroup = "${rootProject.group}.api.v1"
    generatorName.set("kotlin")
    packageName.set(openapiGroup)
    apiPackage.set("$openapiGroup.api")
    modelPackage.set("$openapiGroup.dto")

    inputSpec.set(specDir.map { it.file("spec-api-v1.yaml").asFile.absolutePath })

    globalProperties.put("models", "")

    generateModelTests.set(false)
    generateModelDocumentation.set(false)
    cleanupOutput.set(true)

    configOptions.set(
        mapOf(
            "dateLibrary" to "java",
            "enumPropertyNaming" to "UPPERCASE",
            "serializationLibrary" to "jackson",
            "collectionType" to "list"
        )
    )
}

tasks.named("openApiGenerate") {
    dependsOn(extractLibSpecs)
}

openApiValidate {
    inputSpec.set(specDir.map { it.file("spec-api-v1.yaml").asFile.absolutePath })
}

tasks.named("openApiValidate") {
    dependsOn(extractLibSpecs)
}

kotlin {
    sourceSets.getByName("main").kotlin.srcDir(generatedSources)
}

tasks.named("compileKotlin") {
    dependsOn(tasks.named("openApiGenerate"))
}

tasks.named("check") {
    dependsOn(tasks.named("openApiValidate"))
}
