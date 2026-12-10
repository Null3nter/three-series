package com.yourname.discord;

import io.papermc.paper.plugin.loader.PluginClasspathBuilder;
import io.papermc.paper.plugin.loader.PluginLoader;
import io.papermc.paper.plugin.loader.library.impl.MavenLibraryResolver;
import org.eclipse.aether.graph.Dependency;
import org.eclipse.aether.repository.RemoteRepository;
import org.jetbrains.annotations.NotNull;

/**
 * Resolves JDA and log4j-core at runtime so the plugin doesn't need to shade
 * everything Paper already provides. We still shade JDA for distribution simplicity.
 */
public class DiscordLoader implements PluginLoader {
    @Override
    public void classloader(@NotNull PluginClasspathBuilder classpathBuilder) {
        MavenLibraryResolver resolver = new MavenLibraryResolver();
        resolver.addRepository(new RemoteRepository.Builder("central", "default", "https://repo.maven.apache.org/maven2/").build());
        // JDA shaded into the jar; nothing else needed at runtime from resolver
        classpathBuilder.addLibrary(resolver);
    }
}
