package hsbuild;

import org.gradle.api.GradleException;
import org.gradle.api.Plugin;
import org.gradle.api.Project;
import org.gradle.api.provider.Provider;
import org.gradle.language.jvm.tasks.ProcessResources;

import java.util.List;

abstract class PlatformPlugin implements Plugin<Project> {
    @Override
    public final void apply(Project project) {
        for (PlatformPlugin existing : project.getPlugins().withType(PlatformPlugin.class)) {
            if (existing != this) {
                throw new GradleException("Select only one HSBuild platform per module in " + project.getPath()
                        + ": paper, paperweight or bungeecord.");
            }
        }
        project.getPluginManager().apply(CommonJavaPlugin.class);
        var config = project.getExtensions().getByType(MinecraftExtension.class);
        configurePlatform(project, config);
        var release = project.provider(() -> project.getVersion().toString());
        var api = apiVersion(config);
        project.getTasks().named("processResources", ProcessResources.class).configure(task -> {
            task.getInputs().property("pluginVersion", release);
            task.getInputs().property("apiVersion", api);
            task.setFilteringCharset("UTF-8");
            task.filesMatching(descriptors(), file -> file.filter(line -> line
                    .replace("${version}", release.get())
                    .replace("${apiVersion}", api.get())));
        });
    }

    abstract void configurePlatform(Project project, MinecraftExtension config);
    abstract List<String> descriptors();
    abstract Provider<String> apiVersion(MinecraftExtension config);

    static void addServerApi(Project project, Provider<String> dependency) {
        project.getDependencies().addProvider("compileOnly", dependency);
        project.getDependencies().addProvider("testImplementation", dependency);
    }
}
