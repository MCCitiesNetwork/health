package com.minecraftcitiesnetwork.health;

import io.papermc.paper.plugin.loader.PluginClasspathBuilder;
import io.papermc.paper.plugin.loader.PluginLoader;
import io.papermc.paper.plugin.loader.library.impl.MavenLibraryResolver;
import org.eclipse.aether.artifact.DefaultArtifact;
import org.eclipse.aether.graph.Dependency;
import org.eclipse.aether.repository.RemoteRepository;
import org.jetbrains.annotations.NotNull;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.util.List;

/**
 * Downloads the database libraries when the server starts. They are not shaded because
 * sqlite-jdbc's native code is bound to its Java package names.
 */
@SuppressWarnings("UnstableApiUsage")
public final class HealthPluginLoader implements PluginLoader {

    private static final String LIBRARIES = "/paper-libraries.txt";

    @Override
    public void classloader(@NotNull PluginClasspathBuilder classpathBuilder) {
        MavenLibraryResolver resolver = new MavenLibraryResolver();
        resolver.addRepository(new RemoteRepository.Builder("central", "default",
                MavenLibraryResolver.MAVEN_CENTRAL_DEFAULT_MIRROR).build());
        for (String library : libraries()) {
            resolver.addDependency(new Dependency(new DefaultArtifact(library), null));
        }
        classpathBuilder.addLibrary(resolver);
    }

    private static @NotNull List<String> libraries() {
        try (InputStream stream = HealthPluginLoader.class.getResourceAsStream(LIBRARIES)) {
            if (stream == null) {
                throw new IllegalStateException("No " + LIBRARIES + " in the jar");
            }
            return parse(new BufferedReader(new InputStreamReader(stream, StandardCharsets.UTF_8)));
        } catch (IOException ex) {
            throw new UncheckedIOException(ex);
        }
    }

    static @NotNull List<String> parse(@NotNull BufferedReader reader) throws IOException {
        return reader.lines()
                .map(String::strip)
                .filter(line -> !line.isEmpty() && !line.startsWith("#"))
                .toList();
    }
}
