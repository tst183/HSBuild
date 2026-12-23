plugins {
    id("io.github.tst183.hsbuild.paperweight")
}

dependencies {
    implementation(project(":common"))
}

// Bundle only the common module. The server provides the API and local plugins.
val commonJar = project(":common").tasks.named<Jar>("jar")
tasks.jar {
    from(commonJar.map { zipTree(it.archiveFile.get()) }) {
        include("example/common/**")
    }
}
