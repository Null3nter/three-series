package com.yourname.threeseries.api.impl;

import com.yourname.threeseries.ThreeSeries;
import com.yourname.threeseries.api.ThreeSeriesAPI;
import com.yourname.threeseries.config.ConfigManager;
import com.yourname.threeseries.database.DatabaseManager;
import com.yourname.threeseries.gui.GuiManager;
import com.yourname.threeseries.player.PlayerDataExtension;
import com.yourname.threeseries.player.PlayerManager;
import com.yourname.threeseries.player.ThreeSeriesPlayer;
import com.yourname.threeseries.util.Messenger;
import com.yourname.threeseries.util.SoundManager;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.UUID;

/**
 * Implementation of the ThreeSeriesAPI interface.
 */
public class ThreeSeriesAPIImpl implements ThreeSeriesAPI {

    private final ThreeSeries plugin;
    private final DatabaseManager databaseManager;
    private final PlayerManager playerManager;
    private final Messenger messenger;
    private final ConfigManager configManager;
    private final GuiManager guiManager;
    private final SoundManager soundManager;

    public ThreeSeriesAPIImpl(
            @NotNull ThreeSeries plugin,
            @NotNull DatabaseManager databaseManager,
            @NotNull PlayerManager playerManager,
            @NotNull Messenger messenger,
            @NotNull ConfigManager configManager,
            @NotNull GuiManager guiManager,
            @NotNull SoundManager soundManager
    ) {
        this.plugin = plugin;
        this.databaseManager = databaseManager;
        this.playerManager = playerManager;
        this.messenger = messenger;
        this.configManager = configManager;
        this.guiManager = guiManager;
        this.soundManager = soundManager;
    }

    @Override public @NotNull DatabaseManager getDatabaseManager() { return databaseManager; }
    @Override public @NotNull PlayerManager getPlayerManager() { return playerManager; }
    @Override public @Nullable ThreeSeriesPlayer getPlayer(@NotNull UUID uuid) { return playerManager.getPlayer(uuid); }
    @Override public @Nullable ThreeSeriesPlayer getPlayer(@NotNull Player player) { return playerManager.getPlayer(player.getUniqueId()); }
    @Override public @NotNull Messenger getMessenger() { return messenger; }

    @Override
    public void sendMessage(@NotNull Player player, @NotNull String message) { messenger.send(player, message); }

    @Override
    public void broadcastMessage(@NotNull String message) { messenger.broadcast(message); }

    @Override public @NotNull ConfigManager getConfigManager() { return configManager; }

    @Override
    public void reloadConfig() { configManager.loadConfig(); messenger.reloadPrefix(); }

    @Override public @NotNull GuiManager getGuiManager() { return guiManager; }
    @Override public @NotNull SoundManager getSoundManager() { return soundManager; }

    @Override
    public void registerPlayerDataExtension(@NotNull PlayerDataExtension extension) {
        playerManager.registerExtension(extension);
    }
}