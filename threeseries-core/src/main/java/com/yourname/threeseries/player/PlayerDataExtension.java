package com.yourname.threeseries.player;

import com.yourname.threeseries.database.DatabaseManager;
import org.jetbrains.annotations.NotNull;

import java.sql.Connection;
import java.sql.SQLException;

/**
 * Extension interface for child plugins that want to attach persistent
 * per-player data to the shared ThreeSeriesPlayer cache.
 * <p>
 * Register via {@code ThreeSeries.getAPI().registerPlayerDataExtension(this)}.
 * {@link #prepare(DatabaseManager)} is called once on registration to create
 * tables; {@link #load} / {@link #save} are called during async player load / quit.
 */
public interface PlayerDataExtension {

    /** Unique identifier for this extension (used for logging). */
    @NotNull String id();

    /**
     * Called once when the extension is registered. Use this to create any
     * SQL tables you need via {@code db.getConnection()}.
     */
    default void prepare(@NotNull DatabaseManager db) throws SQLException {}

    /**
     * Loads extension data into the given ThreeSeriesPlayer profile.
     *
     * @param player     The cached player profile (use {@code setMeta} / {@code getMeta})
     * @param connection A pooled connection (DO NOT close it)
     */
    void load(@NotNull ThreeSeriesPlayer player, @NotNull Connection connection) throws SQLException;

    /**
     * Saves extension data from the given ThreeSeriesPlayer profile to the database.
     *
     * @param player     The cached player profile
     * @param connection A pooled connection (DO NOT close it)
     */
    void save(@NotNull ThreeSeriesPlayer player, @NotNull Connection connection) throws SQLException;
}
