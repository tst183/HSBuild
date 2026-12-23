// Explicitly opt into the local publication when testing the two sample builds.
beforeSettings {
    val base = settingsDir.parentFile
    val metadata = java.util.Properties().apply {
        base.resolve("gradle.properties").inputStream().use { load(it) }
    }
    val prefix = metadata.getProperty("pluginNamespace")
    pluginManagement.repositories {
        exclusiveContent {
            forRepository { maven { url = base.resolve("build/test-repo").toURI() } }
            filter { includeGroupAndSubgroups(prefix) }
        }
        gradlePluginPortal()
    }
}
