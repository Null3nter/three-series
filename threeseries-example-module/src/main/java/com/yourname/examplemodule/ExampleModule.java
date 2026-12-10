package com.yourname.examplemodule;

import com.yourname.threeseries.api.ThreeSeriesAPI;
import org.bukkit.Bukkit;
import org.bukkit.plugin.java.JavaPlugin;

/**
 * Main plugin class for ExampleModule.
 * Demonstrates how a child plugin depends on and uses ThreeSeries.
 */
public final class ExampleModule extends JavaPlugin {

    private ThreeSeriesAPI threeSeriesAPI;

    @Override
    public void onEnable() {
        // Access the ThreeSeries API via ServicesManager
        threeSeriesAPI = Bukkit.getServicesManager().load(ThreeSeriesAPI.class);

        if (threeSeriesAPI == null) {
            getLogger().severe("ThreeSeries API not found! Disabling ExampleModule.");
            Bukkit.getPluginManager().disablePlugin(this);
            return;
        }

        getLogger().info("ExampleModule enabled! ThreeSeries API is available.");
        getLogger().info("Database pool active: " + threeSeriesAPI.getDatabaseManager().isActive());
        getLogger().info("Cached players: " + threeSeriesAPI.getPlayerManager().getCacheSize());

        // Example: Send a broadcast using the core's messenger
        threeSeriesAPI.broadcastMessage("<green>ExampleModule has been loaded and is ready!");
    }

    @Override
    public void onDisable() {
        getLogger().info("ExampleModule disabled.");
        threeSeriesAPI = null;
    }

    /**
     * Gets the ThreeSeries API instance.
     *
     * @return The ThreeSeriesAPI
     */
    public ThreeSeriesAPI getThreeSeriesAPI() {
        return threeSeriesAPI;
    }
}
