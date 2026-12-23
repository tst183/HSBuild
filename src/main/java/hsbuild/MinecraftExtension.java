package hsbuild;

import org.gradle.api.provider.Property;

/** Per-project overrides for the {@code minecraft} block in build.gradle. */
public interface MinecraftExtension {
    /** @return the Paper release or build used by Paper API and Paperweight */
    Property<String> getMinecraftVersion();

    /** @return the independent BungeeCord API version */
    Property<String> getBungeeCordVersion();

    /** @return the Java toolchain language version */
    Property<Integer> getJavaVersion();

    /** @return the Lombok dependency and annotation processor version */
    Property<String> getLombokVersion();

    /** @return the API version written to Paper plugin descriptors */
    Property<String> getApiVersion();
}
