package hsbuild;

import org.gradle.api.Plugin;
import org.gradle.api.Project;
import org.gradle.api.plugins.JavaPluginExtension;
import org.gradle.api.provider.ProviderFactory;
import org.gradle.api.tasks.compile.JavaCompile;
import org.gradle.jvm.toolchain.JavaLanguageVersion;

import java.util.List;

/** Configures the Java toolchain, Lombok and local JARs shared by all HSBuild projects. */
public final class CommonJavaPlugin implements Plugin<Project> {
    @Override
    public void apply(Project project) {
        project.getPluginManager().apply("java-library");
        var config = project.getExtensions().create("minecraft", MinecraftExtension.class);
        ProviderFactory properties = project.getProviders();
        config.getJavaVersion().convention(properties.gradleProperty("javaVersion")
                .map(Integer::parseInt).orElse(Defaults.JAVA));
        config.getLombokVersion().convention(properties.gradleProperty("lombokVersion").orElse(Defaults.LOMBOK));
        config.getMinecraftVersion().convention(properties.gradleProperty("minecraftVersion").orElse(Defaults.MINECRAFT));
        config.getBungeeCordVersion().convention(properties.gradleProperty("bungeeCordVersion").orElse(Defaults.BUNGEE_CORD));
        config.getApiVersion().convention(config.getMinecraftVersion().map(version ->
                version.split("\\.build\\.|-R", 2)[0]));

        project.getRepositories().mavenCentral();
        project.getExtensions().getByType(JavaPluginExtension.class).getToolchain()
                .getLanguageVersion().set(config.getJavaVersion().map(JavaLanguageVersion::of));
        project.getTasks().withType(JavaCompile.class).configureEach(task -> {
            task.getOptions().setEncoding("UTF-8");
            task.getOptions().getCompilerArgs().add("-parameters");
        });

        var dependencies = project.getDependencies();
        // Keep module-specific plugin APIs out of sibling classpaths.
        var localJars = project.files(project.fileTree("lib").include("*.jar"));
        if (project != project.getRootProject()) {
            localJars.from(project.fileTree(project.getRootDir().toPath().resolve("lib")).include("*.jar"));
        }
        dependencies.add("compileOnly", localJars);
        dependencies.add("testImplementation", localJars);
        var lombok = config.getLombokVersion().map(v -> "org.projectlombok:lombok:" + v);
        for (String scope : List.of("compileOnly", "annotationProcessor", "testCompileOnly", "testAnnotationProcessor")) {
            dependencies.addProvider(scope, lombok);
        }
    }
}
