package hsbuild

import io.papermc.paperweight.userdev.PaperweightUserDependenciesExtension
import io.papermc.paperweight.userdev.PaperweightUserExtension
import io.papermc.paperweight.userdev.ReobfArtifactConfiguration
import org.gradle.api.GradleException
import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.api.provider.Provider
import org.gradle.kotlin.dsl.*
import org.gradle.language.jvm.tasks.ProcessResources

class PaperPlugin : Plugin<Project> {
    override fun apply(project: Project) {
        val version = project.setupPaper(PaperweightPlugin::class.java)
        val paper = version.map { "io.papermc.paper:paper-api:$it" }
        project.dependencies.add("compileOnly", paper)
        project.dependencies.add("testImplementation", paper)
    }
}

class PaperweightPlugin : Plugin<Project> {
    override fun apply(project: Project) {
        val version = project.setupPaper(PaperPlugin::class.java)
        project.pluginManager.apply("io.papermc.paperweight.userdev")
        project.dependencies.extensions.getByType<PaperweightUserDependenciesExtension>().paperDevBundle(version)
        project.extensions.getByType<PaperweightUserExtension>().reobfArtifactConfiguration
            .set(ReobfArtifactConfiguration.MOJANG_PRODUCTION)
    }
}

private fun Project.setupPaper(otherPlugin: Class<out Plugin<Project>>): Provider<String> {
    if (plugins.hasPlugin(otherPlugin)) {
        throw GradleException("Choose either Paper or Paperweight in $path.")
    }
    pluginManager.apply(CommonJavaPlugin::class.java)
    repositories.maven("https://repo.papermc.io/repository/maven-public/")
    val config = extensions.getByType<MinecraftExtension>()
    val pluginVersion = provider { version.toString() }
    val api = config.apiVersion
    tasks.named<ProcessResources>("processResources") {
        inputs.property("pluginVersion", pluginVersion)
        inputs.property("apiVersion", api)
        filteringCharset = "UTF-8"
        filesMatching(listOf("paper-plugin.yml", "plugin.yml")) {
            val release = pluginVersion.get()
            val target = api.get()
            filter { line: String ->
                line.replace("\${version}", release).replace("\${apiVersion}", target)
            }
        }
    }
    // A full coordinate pins a build. A short version opts in to Gradle's dynamic resolution.
    return config.minecraftVersion.map {
        when {
            it.startsWith("1.") && "-R" !in it -> "$it-R0.1-SNAPSHOT"
            it.startsWith("1.") || ".build." in it -> it
            else -> "$it.build.+"
        }
    }
}
