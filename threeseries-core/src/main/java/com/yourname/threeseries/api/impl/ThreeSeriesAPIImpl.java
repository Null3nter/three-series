package com.yourname.threeseries.api.impl;

import com.yourname.threeseries.ThreeSeries;
import com.yourname.threeseries.api.ThreeSeriesAPI;
import com.yourname.threeseries.config.ConfigManager;
import com.yourname.threeseries.database.DatabaseManager;
import com.yourname.threeseries.player.PlayerManager;
import com.yourname.threeseries.player.ThreeSeriesPlayer;
import com.yourname.threeseries.util.Messenger;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.UUID;

/**
 * Implementation of the ThreeSeriesAPI interface.
 * This is the concrete API class that gets registered with Bukkit's ServicesManager.
 */
public class ThreeSeriesAPIImpl implements ThreeSeriesAPI {

    private final ThreeSeries plugin;
    private final DatabaseManager databaseManager;
    private final PlayerManager playerManager;
    private final Messenger messenger;
    private final ConfigManager configManager;

    public ThreeSeriesAPIImpl(
            @NotNull ThreeSeries plugin,
            @NotNull DatabaseManager databaseManager,
            @NotNull PlayerManager playerManager,
            @NotNull Messenger messenger,
            @NotNull ConfigManager configManager
    ) {
        this.plugin = plugin;
        this.databaseManager = databaseManager;
        this.playerManager = playerManager;
        this.messenger = messenger;
        this.configManager = configManager;
    }

    @Override
    public @NotNull DatabaseManager getDatabaseManager() {
        return databaseManager;
    }

    @Override
    public @NotNull PlayerManager getPlayerManager() {
        return playerManager;
    }

    @Override
    public @Nullable ThreeSeriesPlayer getPlayer(@NotNull UUID uuid) {
        return playerManager.getPlayer(uuid);
    }

    @Override
    public @Nullable ThreeSeriesPlayer getPlayer(@NotNull Player player) {
        return playerManager.getPlayer(player.getUniqueId());
    }

    @Override
    public @NotNull Messenger getMessenger() {
        return messenger;
    }

    @Override
    public void sendMessage(@NotNull Player player, @NotNull String message) {
        messenger.send(player, message);
    }

    @Override
    public void broadcastMessage(@NotNull String message) {
        messenger.broadcast(message);
    }

    @Override
    public @NotNull ConfigManager getConfigManager() {
        return configManager;
    }

    @Override
    public void reloadConfig() {
        configManager.loadConfig();
        messenger.reloadPrefix();
    }
}
