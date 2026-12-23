package hsbuild;

import org.gradle.api.Project;
import org.gradle.api.provider.Provider;

import java.util.List;

abstract class AbstractPaperPlugin extends PlatformPlugin {
    @Override
    final List<String> descriptors() {
        return List.of("paper-plugin.yml", "plugin.yml");
    }

    @Override
    final Provider<String> apiVersion(MinecraftExtension config) {
        return config.getApiVersion();
    }

    @Override
    final void configurePlatform(Project project, MinecraftExtension config) {
        project.getRepositories().maven(repo -> repo.setUrl("https://repo.papermc.io/repository/maven-public/"));
        addPaperDependency(project, config.getMinecraftVersion().map(AbstractPaperPlugin::resolveVersion));
    }

    abstract void addPaperDependency(Project project, Provider<String> version);

    private static String resolveVersion(String version) {
        if (version.startsWith("1.")) {
            return version.contains("-R") ? version : version + "-R0.1-SNAPSHOT";
        }
        return version.contains(".build.") ? version : version + ".build.+";
    }
}
