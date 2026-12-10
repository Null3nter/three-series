package com.yourname.economy;

import com.yourname.threeseries.api.ThreeSeriesAPI;
import com.yourname.threeseries.database.DatabaseManager;
import com.yourname.threeseries.player.PlayerDataExtension;
import com.yourname.threeseries.player.ThreeSeriesPlayer;
import org.jetbrains.annotations.NotNull;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.UUID;

public class EconomyManager {

    public static final String META_KEY = "economy.balance";
    private final EconomyPlugin plugin;
    private final ThreeSeriesAPI core;

    public EconomyManager(EconomyPlugin plugin, ThreeSeriesAPI core) {
        this.plugin = plugin;
        this.core = core;
    }

    public double getBalance(UUID uuid) {
        ThreeSeriesPlayer p = core.getPlayerManager().getPlayer(uuid);
        if (p == null) return plugin.getConfig().getDouble("economy.starting-balance", 100.0);
        Double bal = p.getMeta(META_KEY);
        return bal != null ? bal : plugin.getConfig().getDouble("economy.starting-balance", 100.0);
    }

    public void setBalance(UUID uuid, double amount) {
        ThreeSeriesPlayer p = core.getPlayerManager().getPlayer(uuid);
        if (p != null) p.setMeta(META_KEY, amount);
    }

    public boolean has(UUID uuid, double amount) { return getBalance(uuid) >= amount; }

    public boolean withdraw(UUID uuid, double amount) {
        if (!has(uuid, amount)) return false;
        setBalance(uuid, getBalance(uuid) - amount);
        return true;
    }

    public void deposit(UUID uuid, double amount) {
        setBalance(uuid, getBalance(uuid) + amount);
    }

    public PlayerDataExtension extension() {
        return new PlayerDataExtension() {
            @Override public @NotNull String id() { return "economy"; }

            @Override
            public void prepare(@NotNull DatabaseManager db) throws SQLException {
                try (Connection c = db.getConnection(); Statement s = c.createStatement()) {
                    s.executeUpdate("""
                        CREATE TABLE IF NOT EXISTS threeseries_economy (
                            uuid VARCHAR(36) PRIMARY KEY,
                            balance DOUBLE NOT NULL DEFAULT 0
                        )
                    """);
                }
            }

            @Override
            public void load(@NotNull ThreeSeriesPlayer player, @NotNull Connection c) throws SQLException {
                try (PreparedStatement ps = c.prepareStatement("SELECT balance FROM threeseries_economy WHERE uuid = ?")) {
                    ps.setString(1, player.getUuid().toString());
                    try (ResultSet rs = ps.executeQuery()) {
                        double bal = rs.next() ? rs.getDouble("balance")
                                : plugin.getConfig().getDouble("economy.starting-balance", 100.0);
                        player.setMeta(META_KEY, bal);
                    }
                }
            }

            @Override
            public void save(@NotNull ThreeSeriesPlayer player, @NotNull Connection c) throws SQLException {
                Double bal = player.getMeta(META_KEY);
                if (bal == null) return;
                try (PreparedStatement ps = c.prepareStatement("""
                    INSERT INTO threeseries_economy (uuid, balance) VALUES (?, ?)
                    ON CONFLICT(uuid) DO UPDATE SET balance = excluded.balance
                """)) {
                    ps.setString(1, player.getUuid().toString());
                    ps.setDouble(2, bal);
                    ps.executeUpdate();
                }
            }
        };
    }
}
