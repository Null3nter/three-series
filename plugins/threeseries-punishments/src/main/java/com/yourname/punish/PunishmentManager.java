package com.yourname.punish;

import com.yourname.threeseries.api.ThreeSeriesAPI;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class PunishmentManager {

    private final PunishPlugin plugin;
    private final ThreeSeriesAPI core;

    public PunishmentManager(PunishPlugin plugin, ThreeSeriesAPI core) {
        this.plugin = plugin;
        this.core = core;
        createTable();
    }

    private void createTable() {
        try (Connection c = core.getDatabaseManager().getConnection(); Statement s = c.createStatement()) {
            s.executeUpdate("""
                CREATE TABLE IF NOT EXISTS threeseries_punishments (
                    id INTEGER PRIMARY KEY AUTOINCREMENT,
                    target VARCHAR(36) NOT NULL,
                    issuer VARCHAR(36),
                    type VARCHAR(16) NOT NULL,
                    reason TEXT NOT NULL,
                    issued_at BIGINT NOT NULL,
                    expires_at BIGINT NOT NULL DEFAULT 0,
                    active BOOLEAN NOT NULL DEFAULT 1
                )
            """);
        } catch (SQLException e) { plugin.getLogger().severe("Failed to create punishments table: " + e.getMessage()); }
    }

    public Punishment create(@NotNull UUID target, @Nullable UUID issuer, @NotNull Punishment.Type type,
                             @NotNull String reason, @Nullable Duration duration) {
        long now = System.currentTimeMillis();
        long expires = duration == null ? 0 : now + duration.toMillis();
        try (Connection c = core.getDatabaseManager().getConnection();
             PreparedStatement ps = c.prepareStatement("INSERT INTO threeseries_punishments (target, issuer, type, reason, issued_at, expires_at, active) VALUES (?,?,?,?,?,?,1)", Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, target.toString());
            ps.setString(2, issuer == null ? null : issuer.toString());
            ps.setString(3, type.name());
            ps.setString(4, reason);
            ps.setLong(5, now);
            ps.setLong(6, expires);
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                long id = rs.next() ? rs.getLong(1) : -1;
                return new Punishment(id, target, issuer, type, reason, now, expires, true);
            }
        } catch (SQLException e) { plugin.getLogger().severe("Failed to create punishment: " + e.getMessage()); return null; }
    }

    public @Nullable Punishment getActive(@NotNull UUID target, @NotNull Punishment.Type type) {
        try (Connection c = core.getDatabaseManager().getConnection();
             PreparedStatement ps = c.prepareStatement("SELECT * FROM threeseries_punishments WHERE target=? AND type=? AND active=1 ORDER BY issued_at DESC LIMIT 1")) {
            ps.setString(1, target.toString());
            ps.setString(2, type.name());
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) return null;
                Punishment p = fromRs(rs);
                return p.isActive() ? p : null;
            }
        } catch (SQLException e) { return null; }
    }

    public boolean revoke(long id, @Nullable UUID revoker) {
        try (Connection c = core.getDatabaseManager().getConnection();
             PreparedStatement ps = c.prepareStatement("UPDATE threeseries_punishments SET active=0 WHERE id=?")) {
            ps.setLong(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) { return false; }
    }

    public @NotNull List<Punishment> getHistory(@NotNull UUID target) {
        List<Punishment> list = new ArrayList<>();
        try (Connection c = core.getDatabaseManager().getConnection();
             PreparedStatement ps = c.prepareStatement("SELECT * FROM threeseries_punishments WHERE target=? ORDER BY issued_at DESC LIMIT 50")) {
            ps.setString(1, target.toString());
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(fromRs(rs));
            }
        } catch (SQLException ignored) {}
        return list;
    }

    private Punishment fromRs(ResultSet rs) throws SQLException {
        String issuer = rs.getString("issuer");
        return new Punishment(
                rs.getLong("id"),
                UUID.fromString(rs.getString("target")),
                issuer == null ? null : UUID.fromString(issuer),
                Punishment.Type.valueOf(rs.getString("type")),
                rs.getString("reason"),
                rs.getLong("issued_at"),
                rs.getLong("expires_at"),
                rs.getBoolean("active")
        );
    }

    public static @Nullable Duration parseDuration(@Nullable String s) {
        if (s == null || s.isBlank() || s.equalsIgnoreCase("perm") || s.equalsIgnoreCase("permanent")) return null;
        try { return Duration.parse("PT" + s.toUpperCase()); } catch (Exception ignored) {}
        // fallback: simple number+s/m/h/d
        try {
            char unit = Character.toLowerCase(s.charAt(s.length() - 1));
            long n = Long.parseLong(s.substring(0, s.length() - 1));
            return switch (unit) {
                case 's' -> Duration.ofSeconds(n);
                case 'm' -> Duration.ofMinutes(n);
                case 'h' -> Duration.ofHours(n);
                case 'd' -> Duration.ofDays(n);
                default -> null;
            };
        } catch (Exception e) { return null; }
    }
}
