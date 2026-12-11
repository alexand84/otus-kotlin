plugins {
    id("build-jvm")
    id("maven-publish")
}

val specsZip = tasks.register<Zip>("specsZip") {
    description = "Упаковка спецификаций в Zip-архив"
    archiveClassifier.set("spec")
    archiveExtension.set("zip")
    from("specs")
}

// Конфигурация для передачи архива со спецификациями другим модулям
val specsArchive = configurations.create("specsArchive") {
    isCanBeConsumed = true
    isCanBeResolved = false
    outgoing.artifact(specsZip)
}

publishing {
    publications {
        create<MavenPublication>("maven") {
            // Эти данные ДОЛЖНЫ совпадать с тем, что ты запрашиваешь в другом проекте
            groupId = project.group.toString()
            artifactId = project.name
            version = project.version.toString()

            artifact(specsZip) {
                classifier = "spec"
                extension = "zip"
            }
        }
    }
}
