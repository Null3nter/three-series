package com.yourname.gui;

import com.yourname.threeseries.ThreeSeries;
import com.yourname.threeseries.api.ThreeSeriesAPI;
import com.yourname.threeseries.gui.GuiManager;
import com.yourname.threeseries.gui.Menu;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.plugin.ServicePriority;
import org.bukkit.plugin.java.JavaPlugin;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Function;

/**
 * Menu engine plugin. Holds a registry of named menu factories and exposes
 * {@link GuiEngineAPI} so other child plugins can register/open menus
 * without depending on this plugin's classes at compile time (soft-dep).
 */
public final class GuiEnginePlugin extends JavaPlugin implements GuiEngineAPI {

    private static GuiEnginePlugin instance;
    private final Map<String, Function<Player, Menu>> registry = new ConcurrentHashMap<>();
    private ThreeSeriesAPI core;
    private GuiManager guiManager;

    @Override
    public void onEnable() {
        instance = this;
        core = Bukkit.getServicesManager().load(ThreeSeriesAPI.class);
        if (core == null) {
            getLogger().severe("ThreeSeries core not found — disabling.");
            Bukkit.getPluginManager().disablePlugin(this);
            return;
        }
        this.guiManager = core.getGuiManager();

        Bukkit.getServicesManager().register(GuiEngineAPI.class, this, this, ServicePriority.Normal);
        getLogger().info("3Series-GUI engine enabled. " + registry.size() + " menus pre-registered.");
    }

    @Override
    public void onDisable() {
        Bukkit.getServicesManager().unregisterAll(this);
        registry.clear();
        instance = null;
    }

    public static @NotNull GuiEnginePlugin getInstance() {
        if (instance == null) throw new IllegalStateException("GuiEnginePlugin not loaded");
        return instance;
    }

    public static @Nullable GuiEngineAPI api() {
        return Bukkit.getServicesManager().load(GuiEngineAPI.class);
    }

    @Override
    public void register(@NotNull String id, @NotNull Function<Player, Menu> factory) {
        registry.put(id, factory);
        getLogger().info("Registered menu: " + id);
    }

    @Override
    public void unregister(@NotNull String id) { registry.remove(id); }

    @Override
    public boolean open(@NotNull Player player, @NotNull String id) {
        Function<Player, Menu> factory = registry.get(id);
        if (factory == null) return false;
        Menu menu = factory.apply(player);
        if (menu == null) return false;
        guiManager.open(player, menu);
        return true;
    }

    @Override
    public boolean isRegistered(@NotNull String id) { return registry.containsKey(id); }

    @Override
    public @Nullable Function<Player, Menu> getFactory(@NotNull String id) { return registry.get(id); }

    public @NotNull GuiManager getGuiManager() { return guiManager; }
}
