package com.yourname.threeseries.api;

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
 * The public API interface for ThreeSeries.
 * Child plugins should interact with this interface exclusively.
 * <p>
 * Retrieve via:
 * <pre>
 *     ThreeSeriesAPI api = ThreeSeries.getAPI();
 *     // or via ServicesManager:
 *     ThreeSeriesAPI api = Bukkit.getServicesManager().load(ThreeSeriesAPI.class);
 * </pre>
 */
public interface ThreeSeriesAPI {

    /**
     * Gets the database manager for shared connection pool access.
     *
     * @return The DatabaseManager instance
     */
    @NotNull
    DatabaseManager getDatabaseManager();

    /**
     * Gets the player manager for accessing cached player data.
     *
     * @return The PlayerManager instance
     */
    @NotNull
    PlayerManager getPlayerManager();

    /**
     * Gets a ThreeSeriesPlayer by their UUID.
     *
     * @param uuid The player's UUID
     * @return The cached ThreeSeriesPlayer, or null if not loaded
     */
    @Nullable
    ThreeSeriesPlayer getPlayer(@NotNull UUID uuid);

    /**
     * Gets a ThreeSeriesPlayer from a Bukkit Player.
     *
     * @param player The Bukkit player
     * @return The cached ThreeSeriesPlayer, or null if not loaded
     */
    @Nullable
    ThreeSeriesPlayer getPlayer(@NotNull Player player);

    /**
     * Gets the messaging utility for sending formatted messages.
     *
     * @return The Messenger instance
     */
    @NotNull
    Messenger getMessenger();

    /**
     * Sends a formatted MiniMessage to a player using the core's configured prefix.
     *
     * @param player  The target player
     * @param message The MiniMessage-formatted string
     */
    void sendMessage(@NotNull Player player, @NotNull String message);

    /**
     * Broadcasts a formatted MiniMessage to all online players.
     *
     * @param message The MiniMessage-formatted string
     */
    void broadcastMessage(@NotNull String message);

    /**
     * Gets the configuration manager.
     *
     * @return The ConfigManager instance
     */
    @NotNull
    ConfigManager getConfigManager();

    /**
     * Reloads the core configuration.
     */
    void reloadConfig();
}
