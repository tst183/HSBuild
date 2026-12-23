package hsbuild;

import org.gradle.api.Project;
import org.gradle.api.provider.Provider;

/** Compiles plugins against the public Paper API. */
public final class PaperPlugin extends AbstractPaperPlugin {
    @Override
    void addPaperDependency(Project project, Provider<String> version) {
        addServerApi(project, version.map(v -> "io.papermc.paper:paper-api:" + v));
    }
}
