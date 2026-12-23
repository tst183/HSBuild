package hsbuild;

import org.gradle.api.Project;
import org.gradle.api.provider.Provider;

import java.util.List;

/** Adds the BungeeCord proxy API and processes the plugin descriptor. */
public final class BungeeCordPlugin extends PlatformPlugin {
    @Override
    List<String> descriptors() {
        return List.of("bungee.yml", "plugin.yml");
    }

    @Override
    Provider<String> apiVersion(MinecraftExtension config) {
        return config.getBungeeCordVersion();
    }

    @Override
    void configurePlatform(Project project, MinecraftExtension config) {
        // BungeeCord's protocol module needs Brigadier from Mojang's repository.
        project.getRepositories().maven(repo -> {
            repo.setUrl("https://libraries.minecraft.net/");
            repo.content(content -> content.includeModule("com.mojang", "brigadier"));
        });
        addServerApi(project, config.getBungeeCordVersion().map(v -> "net.md-5:bungeecord-api:" + v));
    }
}
