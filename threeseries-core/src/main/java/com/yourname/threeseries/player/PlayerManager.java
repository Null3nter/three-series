package com.yourname.threeseries.player;

import com.yourname.threeseries.ThreeSeries;
import com.yourname.threeseries.database.DatabaseManager;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.Instant;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentHashMap;
import java.util.logging.Level;

/**
 * Manages player data caching, loading, and saving.
 * Automatically loads player profiles asynchronously on join and saves on quit.
 */
public class PlayerManager implements Listener {

    private final ThreeSeries plugin;
    private final DatabaseManager databaseManager;
    private final Map<UUID, ThreeSeriesPlayer> playerCache;

    public PlayerManager(@NotNull ThreeSeries plugin, @NotNull DatabaseManager databaseManager) {
        this.plugin = plugin;
        this.databaseManager = databaseManager;
        this.playerCache = new ConcurrentHashMap<>();
    }

    /**
     * Initializes the player manager: creates tables and registers event listeners.
     */
    public void initialize() {
        createTables();
        Bukkit.getPluginManager().registerEvents(this, plugin);
        plugin.getLogger().info("PlayerManager initialized.");
    }

    /**
     * Shuts down the player manager, saving all dirty profiles.
     */
    public void shutdown() {
        // Save all dirty profiles synchronously on shutdown
        for (ThreeSeriesPlayer profile : playerCache.values()) {
            if (profile.isDirty()) {
                savePlayerSync(profile);
            }
        }
        playerCache.clear();
        plugin.getLogger().info("PlayerManager shut down, all profiles saved.");
    }

    private void createTables() {
        try (Connection conn = databaseManager.getConnection();
             Statement stmt = conn.createStatement()) {
            stmt.executeUpdate("""
                CREATE TABLE IF NOT EXISTS threeseries_players (
                    uuid VARCHAR(36) PRIMARY KEY,
                    last_name VARCHAR(32) NOT NULL,
                    first_join BIGINT NOT NULL,
                    last_join BIGINT NOT NULL,
                    last_quit BIGINT DEFAULT 0,
                    playtime BIGINT DEFAULT 0,
                    data TEXT DEFAULT '{}'
                )
            """);
            plugin.getLogger().info("Player data table ready.");
        } catch (SQLException e) {
            plugin.getLogger().log(Level.SEVERE, "Failed to create player table!", e);
        }
    }

    @EventHandler(priority = EventPriority.HIGHEST)
    public void onPlayerJoin(@NotNull PlayerJoinEvent event) {
        Player player = event.getPlayer();
        loadPlayerAsync(player).thenAccept(profile -> {
            if (profile != null) {
                playerCache.put(player.getUniqueId(), profile);
                plugin.getMessenger().send(player, "<green>Your profile has been loaded.");
            }
        });
    }

    @EventHandler(priority = EventPriority.HIGHEST)
    public void onPlayerQuit(@NotNull PlayerQuitEvent event) {
        Player player = event.getPlayer();
        UUID uuid = player.getUniqueId();
        ThreeSeriesPlayer profile = playerCache.remove(uuid);
        if (profile != null) {
            profile.setLastQuitTime(Instant.now().toEpochMilli());
            profile.markDirty();
            savePlayerAsync(profile);
        }
    }

    /**
     * Loads a player's profile asynchronously from the database.
     *
     * @param player The player to load
     * @return A CompletableFuture that completes with the loaded profile
     */
    public @NotNull CompletableFuture<ThreeSeriesPlayer> loadPlayerAsync(@NotNull Player player) {
        return CompletableFuture.supplyAsync(() -> {
            try (Connection conn = databaseManager.getConnection();
                 PreparedStatement ps = conn.prepareStatement(
                         "SELECT * FROM threeseries_players WHERE uuid = ?"
                 )) {
                ps.setString(1, player.getUniqueId().toString());
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        ThreeSeriesPlayer profile = new ThreeSeriesPlayer(rs);
                        profile.setLastKnownName(player.getName());
                        profile.setLastJoinTime(Instant.now().toEpochMilli());
                        profile.markDirty();
                        return profile;
                    } else {
                        // New player - create profile
                        ThreeSeriesPlayer profile = new ThreeSeriesPlayer(player.getUniqueId(), player.getName());
                        profile.setLastJoinTime(Instant.now().toEpochMilli());
                        savePlayerSync(profile);
                        return profile;
                    }
                }
            } catch (SQLException e) {
                plugin.getLogger().log(Level.SEVERE, "Failed to load player " + player.getName(), e);
                return null;
            }
        });
    }

    /**
     * Saves a player's profile asynchronously to the database.
     *
     * @param profile The profile to save
     * @return A CompletableFuture that completes when the save is done
     */
    public @NotNull CompletableFuture<Void> savePlayerAsync(@NotNull ThreeSeriesPlayer profile) {
        if (!profile.isDirty()) {
            return CompletableFuture.completedFuture(null);
        }
        return CompletableFuture.runAsync(() -> savePlayerSync(profile));
    }

    /**
     * Saves a player's profile synchronously to the database.
     *
     * @param profile The profile to save
     */
    public void savePlayerSync(@NotNull ThreeSeriesPlayer profile) {
        if (!profile.isDirty()) {
            return;
        }
        try (Connection conn = databaseManager.getConnection();
             PreparedStatement ps = conn.prepareStatement("""
                 INSERT INTO threeseries_players (uuid, last_name, first_join, last_join, last_quit, playtime, data)
                 VALUES (?, ?, ?, ?, ?, ?, ?)
                 ON CONFLICT(uuid) DO UPDATE SET
                     last_name = excluded.last_name,
                     last_join = excluded.last_join,
                     last_quit = excluded.last_quit,
                     playtime = excluded.playtime,
                     data = excluded.data
             """)) {
            ps.setString(1, profile.getUuid().toString());
            ps.setString(2, profile.getLastKnownName());
            ps.setLong(3, profile.getFirstJoinTime());
            ps.setLong(4, profile.getLastJoinTime());
            ps.setLong(5, profile.getLastQuitTime());
            ps.setLong(6, profile.getPlayTimeMillis());
            ps.setString(7, profile.getSerializedData());
            ps.executeUpdate();
            profile.markClean();
        } catch (SQLException e) {
            plugin.getLogger().log(Level.SEVERE, "Failed to save player " + profile.getUuid(), e);
        }
    }

    /**
     * Gets a cached player profile by UUID.
     *
     * @param uuid The player's UUID
     * @return The cached ThreeSeriesPlayer, or null if not cached
     */
    @Nullable
    public ThreeSeriesPlayer getPlayer(@NotNull UUID uuid) {
        return playerCache.get(uuid);
    }

    /**
     * Gets the number of cached player profiles.
     *
     * @return The cache size
     */
    public int getCacheSize() {
        return playerCache.size();
    }

    /**
     * Gets an unmodifiable view of the player cache.
     *
     * @return Map of cached players
     */
    @NotNull
    public Map<UUID, ThreeSeriesPlayer> getCachedPlayers() {
        return Map.copyOf(playerCache);
    }
}
