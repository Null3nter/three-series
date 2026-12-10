package com.yourname.threeseries.player;

import org.bukkit.Bukkit;
import org.bukkit.OfflinePlayer;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.Instant;
import java.util.UUID;

/**
 * Represents a cached player profile managed by ThreeSeries.
 * This object holds persistent player data that is loaded asynchronously on join
 * and saved/updated on quit.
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

    @NotNull
    public UUID getUuid() {
        return uuid;
    }

    @NotNull
    public String getLastKnownName() {
        return lastKnownName;
    }

    public void setLastKnownName(@NotNull String lastKnownName) {
        this.lastKnownName = lastKnownName;
        markDirty();
    }

    public long getFirstJoinTime() {
        return firstJoinTime;
    }

    public long getLastJoinTime() {
        return lastJoinTime;
    }

    public void setLastJoinTime(long lastJoinTime) {
        this.lastJoinTime = lastJoinTime;
        markDirty();
    }

    public long getLastQuitTime() {
        return lastQuitTime;
    }

    public void setLastQuitTime(long lastQuitTime) {
        this.lastQuitTime = lastQuitTime;
        markDirty();
    }

    public long getPlayTimeMillis() {
        return playTimeMillis;
    }

    public void addPlayTime(long millis) {
        this.playTimeMillis += millis;
        markDirty();
    }

    public void setPlayTimeMillis(long playTimeMillis) {
        this.playTimeMillis = playTimeMillis;
        markDirty();
    }

    @NotNull
    public String getSerializedData() {
        return serializedData;
    }

    public void setSerializedData(@NotNull String serializedData) {
        this.serializedData = serializedData;
        markDirty();
    }

    public boolean isDirty() {
        return dirty;
    }

    public void markDirty() {
        this.dirty = true;
    }

    public void markClean() {
        this.dirty = false;
    }

    /**
     * Gets the online Bukkit Player if they are currently online.
     *
     * @return The online Player, or null if offline
     */
    @Nullable
    public Player getOnlinePlayer() {
        return Bukkit.getPlayer(uuid);
    }

    /**
     * Gets the Bukkit OfflinePlayer for this profile.
     *
     * @return The OfflinePlayer
     */
    @NotNull
    public OfflinePlayer getOfflinePlayer() {
        return Bukkit.getOfflinePlayer(uuid);
    }

    /**
     * Checks if this player is currently online.
     *
     * @return true if the player is online
     */
    public boolean isOnline() {
        Player p = getOnlinePlayer();
        return p != null && p.isOnline();
    }

    @Override
    public String toString() {
        return "ThreeSeriesPlayer{uuid=" + uuid + ", name='" + lastKnownName + "'}";
    }
}
