# HSBuild

Gradle conventions for Minecraft plugins using JDK 25 and Gradle 9.9.4. [Nederlandse handleiding](README.nl.md)

| Plugin ID | Use |
| --- | --- |
| `io.github.tst183.hsbuild.paper` | Paper API |
| `io.github.tst183.hsbuild.paperweight` | Paper API, CraftBukkit and NMS with Mojang mappings |
| `io.github.tst183.hsbuild.java` | Java libraries such as Common and API |

## Single project

After the first Plugin Portal release, use the [standalone example](standalone) or add the following to `build.gradle.kts`. For NMS, change the ID suffix from `.paper` to `.paperweight`.

```kotlin
plugins {
    id("io.github.tst183.hsbuild.paper") version "1.0.0"
}

version = "1.2.0" // Your Minecraft plugin
minecraft {
    minecraftVersion = "26.3.build.272-stable"
    javaVersion = 25
}
```

Omit the `minecraft` block to follow the [defaults](src/main/kotlin/hsbuild/Defaults.kt). Short versions like `26.3` use dynamic resolution and may include prereleases. Both Paper variants fill in `${version}` and `${apiVersion}` in [paper-plugin.yml](standalone/src/main/resources/paper-plugin.yml) or `plugin.yml`.

Run `./gradlew clean build` (Windows: `.\gradlew.bat clean build`). The plugin jar is in `build/libs/`.

## Multiple modules

Set the HSBuild version once in [settings.gradle.kts](examples/settings.gradle.kts) and apply one ID per module without a version. See [Common](examples/common/build.gradle.kts), [Paper](examples/paper/build.gradle.kts) and [Paperweight](examples/paperweight/build.gradle.kts). Set `minecraftVersion` in the root `gradle.properties` to share a target across modules. Module settings take precedence.

All variants configure Lombok and use root and module `lib/*.jar` files for compilation and tests only. These jars are ignored by Git and must be provided separately.

## Build and publish HSBuild

1. Clone [tst183/HSBuild](https://github.com/tst183/HSBuild) and run `./gradlew clean build`. This tests both sample projects against a local publication and creates two starter zips in `build/starters/`.
2. Maintainers can run `./gradlew login`, then `./gradlew publishPlugins --validate-only`. Keep credentials outside Git.
3. Run `./gradlew publishPlugins` to submit the three IDs. Wait for [first-release approval](https://plugins.gradle.org/docs/publish-plugin#approval) before using the starters independently.

For a new release, update the HSBuild version in [gradle.properties](gradle.properties), [standalone](standalone/build.gradle.kts), [examples](examples/settings.gradle.kts) and both READMEs. Build, push and publish again.
