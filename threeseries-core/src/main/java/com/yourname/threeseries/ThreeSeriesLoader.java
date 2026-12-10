package com.yourname.threeseries;

import io.papermc.paper.plugin.loader.PluginClasspathBuilder;
import io.papermc.paper.plugin.loader.PluginLoader;
import io.papermc.paper.plugin.loader.library.impl.MavenLibraryResolver;
import org.eclipse.aether.graph.Dependency;
import org.eclipse.aether.repository.RemoteRepository;
import org.jetbrains.annotations.NotNull;

/**
 * Plugin loader for ThreeSeries.
 * Handles runtime library resolution for external dependencies.
 */
public class ThreeSeriesLoader implements PluginLoader {

    @Override
    public void classloader(@NotNull PluginClasspathBuilder classpathBuilder) {
        MavenLibraryResolver resolver = new MavenLibraryResolver();

        // Add HikariCP for database connection pooling
        resolver.addDependency(new Dependency(
                new org.eclipse.aether.artifact.DefaultArtifact(
                        "com.zaxxer:HikariCP:6.2.1"
                ),
                null
        ));

        // Add Maven Central repository
        resolver.addRepository(new RemoteRepository.Builder(
                "central",
                "default",
                "https://repo.maven.apache.org/maven2/"
        ).build());

        classpathBuilder.addLibrary(resolver);
    }
}
