package com.yourname.menu;

import com.yourname.threeseries.ThreeSeries;
import com.yourname.threeseries.api.ThreeSeriesAPI;
import org.bukkit.Bukkit;
import org.bukkit.plugin.java.JavaPlugin;

/**
 * Main class for 3Series-Menu. Registers the /menu hub via {@link MenuHubBootstrap}
 * and exposes the {@link HubMenu} through the 3Series-GUI engine (soft-dep).
 */
public final class MenuHubPlugin extends JavaPlugin {

    private static MenuHubPlugin instance;
    private ThreeSeriesAPI core;

    @Override
    public void onEnable() {
        instance = this;
        core = Bukkit.getServicesManager().load(ThreeSeriesAPI.class);
        if (core == null) {
            getLogger().severe("ThreeSeries core not found — disabling.");
            Bukkit.getPluginManager().disablePlugin(this);
            return;
        }

        // Register with the GUI engine if present (soft-dep)
        if (Bukkit.getPluginManager().isPluginEnabled("ThreeSeriesGUI")) {
            try {
                Class<?> apiClass = Class.forName("com.yourname.gui.GuiEngineAPI");
                Object guiApi = Bukkit.getServicesManager().load(apiClass);
                if (guiApi != null) {
                    apiClass.getMethod("register", String.class, java.util.function.Function.class)
                            .invoke(guiApi, "hub", (java.util.function.Function<org.bukkit.entity.Player, com.yourname.threeseries.gui.Menu>) HubMenu::new);
                    getLogger().info("Registered 'hub' menu with 3Series-GUI engine.");
                }
            } catch (Exception e) {
                getLogger().warning("3Series-GUI engine not available; /menu still works standalone.");
            }
        }

        getLogger().info("3Series-Menu hub enabled.");
    }

    @Override public void onDisable() { instance = null; }
    public static MenuHubPlugin getInstance() { return instance; }
    public ThreeSeriesAPI getCore() { return core; }
}
