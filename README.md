# HSBuild

Gradle conventions for Java projects, Paper plugins and BungeeCord proxies. Use JDK 25 and the included Gradle 9.9.4 wrapper.

| Plugin ID | Example |
| --- | --- |
| `io.github.tst183.hsbuild.paper` | [Standalone Paper plugin](examples/standalone) |
| `io.github.tst183.hsbuild.paperweight` | [Paper with CraftBukkit and NMS](examples/multi-module/paperweight) |
| `io.github.tst183.hsbuild.bungeecord` | [Standalone BungeeCord plugin](examples/standalone-bungeecord) |
| `io.github.tst183.hsbuild.java` | [Java application](examples/standalone-java) or [library](examples/multi-module/common) |

## Single project

After the first Gradle Plugin Portal release, unpack a starter ZIP or add the matching ID to your `build.gradle`. Developers can build without cloning HSBuild.

```groovy
plugins {
    id 'io.github.tst183.hsbuild.paper' version '1.0.0'
}

version = '1.2.0' // Your plugin version
minecraft {
    javaVersion = 25
    minecraftVersion = '26.3.build.272-stable'
}
```

For BungeeCord, use the `.bungeecord` ID and replace `minecraftVersion` with `bungeeCordVersion = '1.21-R0.4'`. Plain Java needs neither API. The entire `minecraft` block is optional. See the [defaults](src/main/java/hsbuild/Defaults.java). Short Paper versions like `26.3` may select prereleases.

HSBuild replaces `${version}` and `${apiVersion}` in `paper-plugin.yml` (Paper), `bungee.yml` (BungeeCord) or `plugin.yml` (either). Run `sh gradlew clean build` on macOS/Linux or `.\gradlew.bat clean build` on Windows. Find the JAR in `build/libs/`.

## Multiple modules

Set the HSBuild version once in [settings.gradle](examples/multi-module/settings.gradle). Apply one ID per module without a version. The [multi-module example](examples/multi-module) packages Common classes into each Paper, Paperweight and BungeeCord JAR. Set `minecraftVersion` and `bungeeCordVersion` independently in the root `gradle.properties` or override them per module.

All variants configure Lombok and load root and module-local `lib/*.jar` files for compilation and tests only. Supply those JARs separately. Git ignores them.

## Build and publish HSBuild

1. Clone [HSBuild](https://github.com/tst183/HSBuild) and run `sh gradlew clean build`. This tests all four projects against a local publication and creates four ZIPs with wrappers in `build/starters/`.
2. Run `sh gradlew login`, then `sh gradlew publishPlugins --validate-only`. Keep credentials outside Git.
3. Run `sh gradlew publishPlugins` to submit the four IDs. Wait for [first-release approval](https://plugins.gradle.org/docs/publish-plugin#approval) before using the starters independently.

For a new release, update `releaseVersion` in [gradle.properties](gradle.properties), the three standalone build files, the multi-module settings and this README. Build, push and publish again.
