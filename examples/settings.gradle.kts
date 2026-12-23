pluginManagement {
    val hsBuildVersion = "1.0.0"
    plugins {
        id("io.github.tst183.hsbuild.java") version hsBuildVersion
        id("io.github.tst183.hsbuild.paper") version hsBuildVersion
        id("io.github.tst183.hsbuild.paperweight") version hsBuildVersion
    }
}

rootProject.name = "example-plugins"
include("common", "paper", "paperweight")
