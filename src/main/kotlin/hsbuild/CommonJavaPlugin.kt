package hsbuild

import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.api.plugins.JavaPluginExtension
import org.gradle.api.provider.Property
import org.gradle.api.tasks.compile.JavaCompile
import org.gradle.jvm.toolchain.JavaLanguageVersion
import org.gradle.kotlin.dsl.*

abstract class MinecraftExtension {
    abstract val minecraftVersion: Property<String>
    abstract val javaVersion: Property<Int>
    abstract val lombokVersion: Property<String>
    abstract val apiVersion: Property<String>
}

class CommonJavaPlugin : Plugin<Project> {
    override fun apply(project: Project) = with(project) {
        pluginManager.apply("java-library")
        val config = extensions.create<MinecraftExtension>("minecraft")
        config.minecraftVersion.convention(providers.gradleProperty("minecraftVersion").orElse(Defaults.MINECRAFT))
        config.javaVersion.convention(providers.gradleProperty("javaVersion").map { it.toInt() }.orElse(Defaults.JAVA))
        config.lombokVersion.convention(providers.gradleProperty("lombokVersion").orElse(Defaults.LOMBOK))
        config.apiVersion.convention(config.minecraftVersion.map { it.substringBefore(".build.").substringBefore("-R") })

        repositories.mavenCentral()
        extensions.configure<JavaPluginExtension> {
            toolchain.languageVersion.set(config.javaVersion.map { JavaLanguageVersion.of(it) })
        }
        tasks.withType<JavaCompile>().configureEach {
            options.encoding = "UTF-8"
            options.compilerArgs.add("-parameters")
        }

        // Every module sees the root lib/ and its own lib/, never its siblings' jars.
        val localJars = files(setOf(rootDir, projectDir).map { dir ->
            fileTree(dir.resolve("lib")) { include("*.jar") }
        })
        dependencies.add("compileOnly", localJars)
        dependencies.add("testImplementation", localJars)
        val lombok = config.lombokVersion.map { "org.projectlombok:lombok:$it" }
        for (scope in listOf("compileOnly", "annotationProcessor", "testCompileOnly", "testAnnotationProcessor")) {
            dependencies.add(scope, lombok)
        }
    }
}
