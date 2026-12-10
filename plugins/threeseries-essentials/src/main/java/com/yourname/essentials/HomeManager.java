package com.yourname.essentials;

import com.yourname.threeseries.api.ThreeSeriesAPI;
import com.yourname.threeseries.database.DatabaseManager;
import com.yourname.threeseries.player.PlayerDataExtension;
import com.yourname.threeseries.player.ThreeSeriesPlayer;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;
import org.jetbrains.annotations.NotNull;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/** Manages per-player homes via a PlayerDataExtension + SQL table. */
public class HomeManager implements Listener {

    private final EssentialsPlugin plugin;
    private final ThreeSeriesAPI core;
    private final Map<UUID, Map<String, Location>> cache = new java.util.concurrent.ConcurrentHashMap<>();

    public HomeManager(EssentialsPlugin plugin, ThreeSeriesAPI core) {
        this.plugin = plugin;
        this.core = core;
        core.registerPlayerDataExtension(new PlayerDataExtension() {
            @Override public @NotNull String id() { return "homes"; }
            @Override public void prepare(@NotNull DatabaseManager db) throws SQLException {
                try (Connection c = db.getConnection(); Statement s = c.createStatement()) {
                    s.executeUpdate("""
                        CREATE TABLE IF NOT EXISTS threeseries_homes (
                            uuid VARCHAR(36) NOT NULL,
                            name VARCHAR(32) NOT NULL,
                            world VARCHAR(64) NOT NULL,
                            x DOUBLE NOT NULL, y DOUBLE NOT NULL, z DOUBLE NOT NULL,
                            yaw FLOAT NOT NULL, pitch FLOAT NOT NULL,
                            PRIMARY KEY (uuid, name)
                        )
                    """);
                }
            }
            @Override public void load(@NotNull ThreeSeriesPlayer p, @NotNull Connection c) throws SQLException {
                Map<String, Location> homes = new HashMap<>();
                try (PreparedStatement ps = c.prepareStatement("SELECT * FROM threeseries_homes WHERE uuid = ?")) {
                    ps.setString(1, p.getUuid().toString());
                    try (ResultSet rs = ps.executeQuery()) {
                        while (rs.next()) {
                            var world = Bukkit.getWorld(rs.getString("world"));
                            if (world != null) homes.put(rs.getString("name"),
                                    new Location(world, rs.getDouble("x"), rs.getDouble("y"), rs.getDouble("z"), rs.getFloat("yaw"), rs.getFloat("pitch")));
                        }
                    }
                }
                cache.put(p.getUuid(), homes);
            }
            @Override public void save(@NotNull ThreeSeriesPlayer p, @NotNull Connection c) throws SQLException {
                Map<String, Location> homes = cache.get(p.getUuid());
                if (homes == null) return;
                try (PreparedStatement del = c.prepareStatement("DELETE FROM threeseries_homes WHERE uuid = ?");
                     PreparedStatement ins = c.prepareStatement("INSERT INTO threeseries_homes VALUES (?,?,?,?,?,?,?)")) {
                    del.setString(1, p.getUuid().toString()); del.executeUpdate();
                    for (var e : homes.entrySet()) {
                        ins.setString(1, p.getUuid().toString());
                        ins.setString(2, e.getKey());
                        ins.setString(3, e.getValue().getWorld().getName());
                        ins.setDouble(4, e.getValue().getX()); ins.setDouble(5, e.getValue().getY()); ins.setDouble(6, e.getValue().getZ());
                        ins.setFloat(7, e.getValue().getYaw()); ins.setFloat(8, e.getValue().getPitch());
                        ins.executeUpdate();
                    }
                }
            }
        });
    }

    @EventHandler
    public void onJoin(PlayerJoinEvent event) { cache.computeIfAbsent(event.getPlayer().getUniqueId(), u -> new HashMap<>()); }

    public @NotNull Map<String, Location> getHomes(Player player) { return cache.computeIfAbsent(player.getUniqueId(), u -> new HashMap<>()); }

    public boolean setHome(Player player, String name) {
        int max = player.hasPermission("threeseries.homes.vip")
                ? plugin.getConfig().getInt("essentials.homes.vip-max", 10)
                : plugin.getConfig().getInt("essentials.homes.max", 5);
        Map<String, Location> homes = getHomes(player);
        if (!homes.containsKey(name) && homes.size() >= max) return false;
        homes.put(name, player.getLocation());
        core.getPlayer(player).markDirty();
        return true;
    }

    public boolean deleteHome(Player player, String name) {
        if (getHomes(player).remove(name) != null) {
            core.getPlayer(player).markDirty();
            return true;
        }
        return false;
    }
}
