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

    /**
     * Saves the default configuration if it doesn't exist.
     */
    public void saveDefaultConfig() {
        if (!configFile.exists()) {
            plugin.saveDefaultConfig();
            plugin.getLogger().info("Default config.yml saved.");
        }
    }

    /**
     * Loads (or reloads) the configuration from disk.
     */
    public void loadConfig() {
        config = YamlConfiguration.loadConfiguration(configFile);
        plugin.getLogger().info("Configuration loaded.");
    }

    /**
     * Saves the current configuration to disk.
     */
    public void saveConfig() {
        if (config == null) {
            return;
        }
        try {
            config.save(configFile);
        } catch (IOException e) {
            plugin.getLogger().log(Level.SEVERE, "Failed to save config.yml!", e);
        }
    }

    /**
     * Gets the raw FileConfiguration.
     *
     * @return The configuration
     */
    @NotNull
    public FileConfiguration getConfig() {
        if (config == null) {
            loadConfig();
        }
        return config;
    }

    /**
     * Gets a string value from the configuration.
     *
     * @param path The configuration path
     * @param def  Default value if not found
     * @return The string value
     */
    @NotNull
    public String getString(@NotNull String path, @NotNull String def) {
        return getConfig().getString(path, def);
    }

    /**
     * Gets a string value from the configuration.
     *
     * @param path The configuration path
     * @return The string value, or null
     */
    @Nullable
    public String getString(@NotNull String path) {
        return getConfig().getString(path);
    }

    /**
     * Gets an integer value from the configuration.
     *
     * @param path The configuration path
     * @param def  Default value if not found
     * @return The integer value
     */
    public int getInt(@NotNull String path, int def) {
        return getConfig().getInt(path, def);
    }

    /**
     * Gets a long value from the configuration.
     *
     * @param path The configuration path
     * @param def  Default value if not found
     * @return The long value
     */
    public long getLong(@NotNull String path, long def) {
        return getConfig().getLong(path, def);
    }

    /**
     * Gets a boolean value from the configuration.
     *
     * @param path The configuration path
     * @param def  Default value if not found
     * @return The boolean value
     */
    public boolean getBoolean(@NotNull String path, boolean def) {
        return getConfig().getBoolean(path, def);
    }

    /**
     * Sets a value in the configuration.
     *
     * @param path  The configuration path
     * @param value The value to set
     */
    public void set(@NotNull String path, @Nullable Object value) {
        getConfig().set(path, value);
    }

    /**
     * Checks if a configuration path exists.
     *
     * @param path The configuration path
     * @return true if the path exists
     */
    public boolean contains(@NotNull String path) {
        return getConfig().contains(path);
    }
}
