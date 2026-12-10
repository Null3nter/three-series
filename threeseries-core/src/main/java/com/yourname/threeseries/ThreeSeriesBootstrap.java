package com.yourname.threeseries;

import io.papermc.paper.plugin.lifecycle.event.LifecycleEventManager;
import io.papermc.paper.plugin.lifecycle.event.types.LifecycleEvents;
import io.papermc.paper.plugin.bootstrap.BootstrapContext;
import io.papermc.paper.plugin.bootstrap.PluginBootstrap;
import io.papermc.paper.plugin.bootstrap.PluginProviderContext;
import org.bukkit.plugin.java.JavaPlugin;
import org.jetbrains.annotations.NotNull;

/**
 * Bootstrap class for ThreeSeries.
 * Handles early lifecycle events before the plugin is fully loaded.
 */
public class ThreeSeriesBootstrap implements PluginBootstrap {

    @Override
    public void bootstrap(@NotNull BootstrapContext context) {
        // Register any early lifecycle events here if needed
        // For example, early command registration or custom registries
        LifecycleEventManager<BootstrapContext> manager = context.getLifecycleManager();

        // No early lifecycle events registered for core yet
    }

    @Override
    public @NotNull JavaPlugin createPlugin(@NotNull PluginProviderContext context) {
        return PluginBootstrap.super.createPlugin(context);
    }
}
