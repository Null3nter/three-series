package com.yourname.threeseries;

import com.yourname.threeseries.api.ThreeSeriesAPI;
import com.yourname.threeseries.api.impl.ThreeSeriesAPIImpl;
import com.yourname.threeseries.database.DatabaseManager;
import com.yourname.threeseries.gui.GuiManager;
import com.yourname.threeseries.player.PlayerManager;
import com.yourname.threeseries.config.ConfigManager;
import com.yourname.threeseries.util.Messenger;
import com.yourname.threeseries.util.SoundManager;
import org.bukkit.Bukkit;
import org.bukkit.plugin.ServicePriority;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.logging.Level;

/**
 * Main plugin class for ThreeSeries core.
 * This plugin loads first and provides shared utilities to all child plugins.
 */
public final class ThreeSeries extends JavaPlugin {

    private static ThreeSeries instance;
    private ThreeSeriesAPI api;
    private DatabaseManager databaseManager;
    private PlayerManager playerManager;
    private ConfigManager configManager;
    private Messenger messenger;
    private GuiManager guiManager;
    private SoundManager soundManager;

    @Override
    public void onEnable() {
        instance = this;
        long startTime = System.currentTimeMillis();

        getLogger().info("Initializing ThreeSeries Core...");

        // Initialize configuration
        this.configManager = new ConfigManager(this);
        configManager.saveDefaultConfig();
        configManager.loadConfig();

        // Initialize messaging utility
        this.messenger = new Messenger(this);

        // Initialize database
        try {
            this.databaseManager = new DatabaseManager(this, configManager);
            databaseManager.initialize();
            getLogger().info("Database connection pool initialized.");
        } catch (Exception e) {
            getLogger().log(Level.SEVERE, "Failed to initialize database!", e);
            Bukkit.getPluginManager().disablePlugin(this);
            return;
        }

        // Initialize player manager
        this.playerManager = new PlayerManager(this, databaseManager);
        playerManager.initialize();

        // Initialize GUI and Sound managers
        this.guiManager = new GuiManager(this);
        this.soundManager = new SoundManager(this);

        // Initialize and register the API
        this.api = new ThreeSeriesAPIImpl(this, databaseManager, playerManager, messenger, configManager, guiManager, soundManager);
        Bukkit.getServicesManager().register(
                ThreeSeriesAPI.class,
                api,
                this,
                ServicePriority.Normal
        );

        long elapsed = System.currentTimeMillis() - startTime;
        messenger.broadcast("<green>ThreeSeries Core loaded successfully in " + elapsed + "ms.");
        getLogger().info("ThreeSeries Core enabled in " + elapsed + "ms");
    }

    @Override
    public void onDisable() {
        getLogger().info("Shutting down ThreeSeries Core...");

        if (playerManager != null) playerManager.shutdown();
        if (databaseManager != null) databaseManager.shutdown();

        Bukkit.getServicesManager().unregisterAll(this);

        getLogger().info("ThreeSeries Core disabled.");
        instance = null;
    }

    public static ThreeSeries getInstance() { return instance; }

    public static ThreeSeriesAPI getAPI() {
        if (instance == null) throw new IllegalStateException("ThreeSeries is not loaded yet!");
        return instance.api;
    }

    public DatabaseManager getDatabaseManager() { return databaseManager; }
    public PlayerManager getPlayerManager() { return playerManager; }
    public ConfigManager getConfigManager() { return configManager; }
    public Messenger getMessenger() { return messenger; }
    public GuiManager getGuiManager() { return guiManager; }
    public SoundManager getSoundManager() { return soundManager; }
}