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
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.logging.Level;

/**
 * Manages player data caching, loading, and saving.
 * Automatically loads player profiles asynchronously on join and saves on quit.
 * Child plugins may attach extra per-player data via {@link PlayerDataExtension}.
 */
public class PlayerManager implements Listener {

    private final ThreeSeries plugin;
    private final DatabaseManager databaseManager;
    private final Map<UUID, ThreeSeriesPlayer> playerCache;
    private final List<PlayerDataExtension> extensions = new CopyOnWriteArrayList<>();

    public PlayerManager(@NotNull ThreeSeries plugin, @NotNull DatabaseManager databaseManager) {
        this.plugin = plugin;
        this.databaseManager = databaseManager;
        this.playerCache = new ConcurrentHashMap<>();
    }

    public void initialize() {
        createTables();
        Bukkit.getPluginManager().registerEvents(this, plugin);
        plugin.getLogger().info("PlayerManager initialized.");
    }

    public void shutdown() {
        for (ThreeSeriesPlayer profile : playerCache.values()) {
            if (profile.isDirty()) savePlayerSync(profile);
        }
        playerCache.clear();
        plugin.getLogger().info("PlayerManager shut down, all profiles saved.");
    }

    /**
     * Registers an extension that wants to persist per-player data.
     * {@link PlayerDataExtension#prepare(DatabaseManager)} is called once to create tables;
     * load/save are invoked during async load and quit.
     */
    public void registerExtension(@NotNull PlayerDataExtension ext) {
        try {
            ext.prepare(databaseManager);
            extensions.add(ext);
            plugin.getLogger().info("Registered player data extension: " + ext.id());
        } catch (SQLException e) {
            plugin.getLogger().log(Level.SEVERE, "Failed to prepare extension " + ext.id(), e);
        }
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

    public @NotNull CompletableFuture<ThreeSeriesPlayer> loadPlayerAsync(@NotNull Player player) {
        return CompletableFuture.supplyAsync(() -> {
            try (Connection conn = databaseManager.getConnection();
                 PreparedStatement ps = conn.prepareStatement(
                         "SELECT * FROM threeseries_players WHERE uuid = ?"
                 )) {
                ps.setString(1, player.getUniqueId().toString());
                try (ResultSet rs = ps.executeQuery()) {
                    ThreeSeriesPlayer profile;
                    if (rs.next()) {
                        profile = new ThreeSeriesPlayer(rs);
                        profile.setLastKnownName(player.getName());
                        profile.setLastJoinTime(Instant.now().toEpochMilli());
                        profile.markDirty();
                    } else {
                        profile = new ThreeSeriesPlayer(player.getUniqueId(), player.getName());
                        profile.setLastJoinTime(Instant.now().toEpochMilli());
                        savePlayerSync(profile);
                    }
                    // Load extensions
                    for (PlayerDataExtension ext : extensions) {
                        try { ext.load(profile, conn); }
                        catch (SQLException e) { plugin.getLogger().log(Level.WARNING, "Extension " + ext.id() + " load failed for " + player.getName(), e); }
                    }
                    return profile;
                }
            } catch (SQLException e) {
                plugin.getLogger().log(Level.SEVERE, "Failed to load player " + player.getName(), e);
                return null;
            }
        });
    }

    public @NotNull CompletableFuture<Void> savePlayerAsync(@NotNull ThreeSeriesPlayer profile) {
        if (!profile.isDirty()) return CompletableFuture.completedFuture(null);
        return CompletableFuture.runAsync(() -> savePlayerSync(profile));
    }

    public void savePlayerSync(@NotNull ThreeSeriesPlayer profile) {
        if (!profile.isDirty()) return;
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
            // Save extensions with their own connections
            for (PlayerDataExtension ext : extensions) {
                try (Connection c = databaseManager.getConnection()) {
                    ext.save(profile, c);
                } catch (SQLException e) {
                    plugin.getLogger().log(Level.WARNING, "Extension " + ext.id() + " save failed for " + profile.getUuid(), e);
                }
            }
            profile.markClean();
        } catch (SQLException e) {
            plugin.getLogger().log(Level.SEVERE, "Failed to save player " + profile.getUuid(), e);
        }
    }

    @Nullable public ThreeSeriesPlayer getPlayer(@NotNull UUID uuid) { return playerCache.get(uuid); }
    public int getCacheSize() { return playerCache.size(); }
    @NotNull public Map<UUID, ThreeSeriesPlayer> getCachedPlayers() { return Map.copyOf(playerCache); }
}