package com.yourname.threeseries.config;

import com.yourname.threeseries.ThreeSeries;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.io.File;
import java.io.IOException;
import java.util.logging.Level;

/**
 * Manages YAML configuration files for ThreeSeries and child plugins.
 * Provides a clean API for loading, saving, and reloading configuration.
 */
public class ConfigManager {

    private final ThreeSeries plugin;
    private FileConfiguration config;
    private File configFile;

    public ConfigManager(@NotNull ThreeSeries plugin) {
        this.plugin = plugin;
        this.configFile = new File(plugin.getDataFolder(), "config.yml");
    }

    public void saveDefaultConfig() {
        if (!configFile.exists()) {
            plugin.saveDefaultConfig();
            plugin.getLogger().info("Default config.yml saved.");
        }
    }

    public void loadConfig() {
        config = YamlConfiguration.loadConfiguration(configFile);
        plugin.getLogger().info("Configuration loaded.");
    }

    public void saveConfig() {
        if (config == null) return;
        try { config.save(configFile); }
        catch (IOException e) { plugin.getLogger().log(Level.SEVERE, "Failed to save config.yml!", e); }
    }

    @NotNull public FileConfiguration getConfig() {
        if (config == null) loadConfig();
        return config;
    }

    @NotNull public String getString(@NotNull String path, @NotNull String def) { return getConfig().getString(path, def); }
    @Nullable public String getString(@NotNull String path) { return getConfig().getString(path); }
    public int getInt(@NotNull String path, int def) { return getConfig().getInt(path, def); }
    public long getLong(@NotNull String path, long def) { return getConfig().getLong(path, def); }
    public double getDouble(@NotNull String path, double def) { return getConfig().getDouble(path, def); }
    public boolean getBoolean(@NotNull String path, boolean def) { return getConfig().getBoolean(path, def); }

    public void set(@NotNull String path, @Nullable Object value) { getConfig().set(path, value); }
    public boolean contains(@NotNull String path) { return getConfig().contains(path); }
}