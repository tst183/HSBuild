import java.util.jar.JarFile
import org.gradle.plugin.compatibility.compatibility

plugins {
    `kotlin-dsl`
    id("com.gradle.plugin-publish") version "2.2.1"
}

val namespace = providers.gradleProperty("pluginNamespace").get()
val repositoryUrl = providers.gradleProperty("repositoryUrl").get().trimEnd('/')
group = namespace
version = providers.gradleProperty("releaseVersion").get()

repositories {
    gradlePluginPortal()
    mavenCentral()
}

dependencies {
    implementation("io.papermc.paperweight:paperweight-userdev:2.0.0-beta.24")
}

gradlePlugin {
    website.set(repositoryUrl)
    vcsUrl.set("$repositoryUrl.git")
    plugins {
        configureEach {
            compatibility {
                features {
                    configurationCache.set(false)
                    isolatedProjects.set(false)
                }
            }
        }
        create("commonJava") {
            id = "$namespace.java"
            displayName = "HSBuild Java conventions"
            description = "Configure Java toolchains, Lombok and shared or module-local compile-only JARs for Minecraft projects."
            implementationClass = "hsbuild.CommonJavaPlugin"
            tags.set(listOf("minecraft", "java", "lombok", "conventions"))
        }
        create("paperApi") {
            id = "$namespace.paper"
            displayName = "HSBuild Paper API conventions"
            description = "Build Paper plugins with a configurable Paper API, Java toolchain and plugin descriptor version expansion."
            implementationClass = "hsbuild.PaperPlugin"
            tags.set(listOf("minecraft", "paper", "bukkit", "conventions"))
        }
        create("paperNms") {
            id = "$namespace.paperweight"
            displayName = "HSBuild Paperweight conventions"
            description = "Build Minecraft plugins using Paperweight userdev, Mojang mappings and automatic plugin descriptor version expansion."
            implementationClass = "hsbuild.PaperweightPlugin"
            tags.set(listOf("minecraft", "paper", "paperweight", "nms"))
        }
    }
}

// Use an isolated file repository to test plugin markers without uploading anything.
publishing {
    repositories {
        maven {
            name = "test"
            url = layout.buildDirectory.dir("test-repo").get().asFile.toURI()
        }
    }
}

// Test the published plugin markers from two independent consumer builds.
for (sample in listOf("standalone", "examples")) {
    val sampleName = sample.replaceFirstChar { it.uppercase() }
    val verify = tasks.register<GradleBuild>("verify$sampleName") {
        dependsOn("publishAllPublicationsToTestRepository")
        dir = file(sample)
        tasks = listOf("clean", "build")
        startParameter.addInitScript(file("gradle/test-repo.gradle.kts"))
        val outputsToCheck = if (sample == "standalone") listOf(".") else listOf("paper", "paperweight")
        val base = file(sample)
        doLast {
            for (module in outputsToCheck) {
                val plugin = base.resolve("$module/build/libs").listFiles()!!.single { it.extension == "jar" }
                JarFile(plugin).use { jar ->
                    val descriptor = requireNotNull(jar.getEntry("paper-plugin.yml"))
                    val yaml = jar.getInputStream(descriptor).bufferedReader().use { it.readText() }
                    check("version: '1.2.0'" in yaml && "\${" !in yaml) { "Unresolved metadata in $plugin" }
                    val main = yaml.lineSequence().first { it.startsWith("main: ") }.substringAfter("main: ")
                    check(jar.getEntry(main.replace('.', '/') + ".class") != null)
                    if (sample == "examples") check(jar.getEntry("example/common/Greeting.class") != null)
                    check(jar.stream().noneMatch { it.name.endsWith(".class") && !it.name.startsWith("example/") })
                    if (module == "paperweight") {
                        check(jar.manifest.mainAttributes.getValue("paperweight-mappings-namespace") == "mojang")
                    }
                }
            }
        }
    }
    tasks.check { dependsOn(verify) }

    val starter = tasks.register<Zip>("zip$sampleName") {
        archiveFileName.set("$sample.zip")
        destinationDirectory.set(layout.buildDirectory.dir("starters"))
        includeEmptyDirs = false
        from(sample) {
            include("*.gradle.kts", "*/build.gradle.kts", "src/main/**", "*/src/main/**")
        }
        from("gradlew.bat")
        from("gradle/starter") { rename { ".$it" } }
        from("gradle/wrapper") { into("gradle/wrapper") }
        from("gradlew") { filePermissions { unix("rwxr-xr-x") } }
    }
    tasks.assemble { dependsOn(starter) }
}
