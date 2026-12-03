package me.alexand.gradle.plugins

import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.api.artifacts.VersionCatalogsExtension
import org.gradle.api.tasks.compile.JavaCompile
import org.gradle.kotlin.dsl.configure
import org.gradle.kotlin.dsl.getByType
import org.gradle.kotlin.dsl.repositories
import org.jetbrains.kotlin.gradle.dsl.JvmTarget
import org.jetbrains.kotlin.gradle.dsl.KotlinJvmProjectExtension

@Suppress("unused")
internal class BuildPluginJvm : Plugin<Project> {

    override fun apply(project: Project) = with(project) {
        pluginManager.apply("org.jetbrains.kotlin.jvm")
        group = rootProject.group
        version = rootProject.version

        val libs = extensions.getByType<VersionCatalogsExtension>().named("libs")
        val jvmLanguage = libs.findVersion("jvm-language").get().requiredVersion
        val jvmCompiler = libs.findVersion("jvm-compiler").get().requiredVersion

        extensions.configure<KotlinJvmProjectExtension> {
            jvmToolchain(jvmLanguage.toInt())
            compilerOptions {
                jvmTarget.set(JvmTarget.valueOf("JVM_$jvmCompiler"))
            }
        }

        tasks.withType(JavaCompile::class.java) {
            sourceCompatibility = jvmLanguage
            targetCompatibility = jvmCompiler
        }

        repositories {
            mavenCentral()
        }
    }

}
