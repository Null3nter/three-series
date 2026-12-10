package com.yourname.threeseries.player;

import org.bukkit.Bukkit;
import org.bukkit.OfflinePlayer;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.Instant;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Represents a cached player profile managed by ThreeSeries.
 * This object holds persistent player data that is loaded asynchronously on join
 * and saved/updated on quit, plus an in-memory metadata map for child plugins
 * to attach transient or persistent extension data.
 */
public class ThreeSeriesPlayer {

    private final UUID uuid;
    private String lastKnownName;
    private long firstJoinTime;
    private long lastJoinTime;
    private long lastQuitTime;
    private long playTimeMillis;
    private String serializedData; // JSON or custom format for child plugin extensions
    private boolean dirty; // Whether this profile has unsaved changes

    /** In-memory extension metadata — child plugins use {@link #setMeta}/{@link #getMeta} to store data. */
    private final Map<String, Object> metadata = new ConcurrentHashMap<>();

    public ThreeSeriesPlayer(@NotNull UUID uuid, @NotNull String name) {
        this.uuid = uuid;
        this.lastKnownName = name;
        this.firstJoinTime = Instant.now().toEpochMilli();
        this.lastJoinTime = this.firstJoinTime;
        this.lastQuitTime = 0;
        this.playTimeMillis = 0;
        this.serializedData = "{}";
        this.dirty = true;
    }

    /**
     * Constructs a ThreeSeriesPlayer from a database result set.
     */
    public ThreeSeriesPlayer(@NotNull ResultSet rs) throws SQLException {
        this.uuid = UUID.fromString(rs.getString("uuid"));
        this.lastKnownName = rs.getString("last_name");
        this.firstJoinTime = rs.getLong("first_join");
        this.lastJoinTime = rs.getLong("last_join");
        this.lastQuitTime = rs.getLong("last_quit");
        this.playTimeMillis = rs.getLong("playtime");
        this.serializedData = rs.getString("data");
        this.dirty = false;
    }

    @NotNull public UUID getUuid() { return uuid; }

    @NotNull public String getLastKnownName() { return lastKnownName; }
    public void setLastKnownName(@NotNull String lastKnownName) { this.lastKnownName = lastKnownName; markDirty(); }

    public long getFirstJoinTime() { return firstJoinTime; }

    public long getLastJoinTime() { return lastJoinTime; }
    public void setLastJoinTime(long lastJoinTime) { this.lastJoinTime = lastJoinTime; markDirty(); }

    public long getLastQuitTime() { return lastQuitTime; }
    public void setLastQuitTime(long lastQuitTime) { this.lastQuitTime = lastQuitTime; markDirty(); }

    public long getPlayTimeMillis() { return playTimeMillis; }
    public void addPlayTime(long millis) { this.playTimeMillis += millis; markDirty(); }
    public void setPlayTimeMillis(long playTimeMillis) { this.playTimeMillis = playTimeMillis; markDirty(); }

    @NotNull public String getSerializedData() { return serializedData; }
    public void setSerializedData(@NotNull String serializedData) { this.serializedData = serializedData; markDirty(); }

    public boolean isDirty() { return dirty; }
    public void markDirty() { this.dirty = true; }
    public void markClean() { this.dirty = false; }

    // ── Metadata (extension data) API ────────────────────────────────────

    /**
     * Sets a metadata value on this player profile. Any non-null value
     * triggers {@link #markDirty()} so it gets persisted by the owning
     * {@link PlayerDataExtension} on quit.
     */
    public void setMeta(@NotNull String key, @Nullable Object value) {
        if (value == null) metadata.remove(key);
        else metadata.put(key, value);
        markDirty();
    }

    /** Gets a metadata value, cast to the expected type. Returns null if absent. */
    @SuppressWarnings("unchecked")
    public <T> @Nullable T getMeta(@NotNull String key) {
        return (T) metadata.get(key);
    }

    /** Gets a metadata value, or the supplied default if absent. */
    @SuppressWarnings("unchecked")
    public <T> T getMeta(@NotNull String key, @NotNull T def) {
        Object v = metadata.get(key);
        return v == null ? def : (T) v;
    }

    public boolean hasMeta(@NotNull String key) { return metadata.containsKey(key); }
    public void removeMeta(@NotNull String key) { metadata.remove(key); markDirty(); }

    /** Live view of all metadata entries (for extensions that serialize everything). */
    @NotNull public Map<String, Object> getMetadata() { return metadata; }

    // ── Bukkit helpers ───────────────────────────────────────────────────

    /** Gets the online Bukkit Player if they are currently online. */
    @Nullable public Player getOnlinePlayer() { return Bukkit.getPlayer(uuid); }

    /** Gets the Bukkit OfflinePlayer for this profile. */
    @NotNull public OfflinePlayer getOfflinePlayer() { return Bukkit.getOfflinePlayer(uuid); }

    /** Checks if this player is currently online. */
    public boolean isOnline() { Player p = getOnlinePlayer(); return p != null && p.isOnline(); }

    @Override
    public String toString() { return "ThreeSeriesPlayer{uuid=" + uuid + ", name='" + lastKnownName + "'}"; }
}