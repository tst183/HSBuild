package hsbuild;

import io.papermc.paperweight.userdev.PaperweightUserDependenciesExtension;
import io.papermc.paperweight.userdev.PaperweightUserExtension;
import io.papermc.paperweight.userdev.ReobfArtifactConfiguration;
import org.gradle.api.Project;
import org.gradle.api.provider.Provider;

/** Uses a Paper development bundle to compile plugins that access server internals. */
public final class PaperweightPlugin extends AbstractPaperPlugin {
    @Override
    void addPaperDependency(Project project, Provider<String> version) {
        project.getPluginManager().apply("io.papermc.paperweight.userdev");
        project.getDependencies().getExtensions().getByType(PaperweightUserDependenciesExtension.class)
                .paperDevBundle(version);
        project.getExtensions().getByType(PaperweightUserExtension.class).getReobfArtifactConfiguration()
                .set(ReobfArtifactConfiguration.getMOJANG_PRODUCTION());
    }
}
