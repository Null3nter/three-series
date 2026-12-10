package com.yourname.chat;

import com.yourname.threeseries.ThreeSeries;
import com.yourname.threeseries.api.ThreeSeriesAPI;
import com.yourname.threeseries.player.PlayerDataExtension;
import com.yourname.threeseries.player.ThreeSeriesPlayer;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

/** Per-player chat settings, persisted via a PlayerDataExtension. */
public class ChatSettings {

    public static final String META_KEY = "chat.settings";
    private boolean chatEnabled = true;
    private boolean pmsEnabled = true;
    private final Set<UUID> ignored = new HashSet<>();

    public boolean isChatEnabled() { return chatEnabled; }
    public void setChatEnabled(boolean v) { chatEnabled = v; }
    public boolean isPmsEnabled() { return pmsEnabled; }
    public void setPmsEnabled(boolean v) { pmsEnabled = v; }
    public Set<UUID> getIgnored() { return ignored; }
    public void ignore(UUID u) { ignored.add(u); }
    public void unignore(UUID u) { ignored.remove(u); }

    public static @NotNull ChatSettings getOrCreate(@NotNull Player p) {
        ThreeSeriesAPI api = Bukkit.getServicesManager().load(ThreeSeriesAPI.class);
        if (api == null) return new ChatSettings();
        ThreeSeriesPlayer prof = api.getPlayer(p);
        if (prof == null) return new ChatSettings();
        ChatSettings s = prof.getMeta(META_KEY);
        if (s == null) { s = new ChatSettings(); prof.setMeta(META_KEY, s); }
        return s;
    }

    public static @NotNull PlayerDataExtension extension() {
        return new PlayerDataExtension() {
            @Override public @NotNull String id() { return "chat-settings"; }

            @Override
            public void prepare(@NotNull com.yourname.threeseries.database.DatabaseManager db) throws SQLException {
                try (Connection c = db.getConnection(); Statement s = c.createStatement()) {
                    s.executeUpdate("""
                        CREATE TABLE IF NOT EXISTS threeseries_chat_settings (
                            uuid VARCHAR(36) PRIMARY KEY,
                            chat_enabled BOOLEAN DEFAULT 1,
                            pms_enabled BOOLEAN DEFAULT 1,
                            ignored TEXT DEFAULT ''
                        )
                    """);
                }
            }

            @Override
            public void load(@NotNull ThreeSeriesPlayer player, @NotNull Connection c) throws SQLException {
                try (PreparedStatement ps = c.prepareStatement("SELECT * FROM threeseries_chat_settings WHERE uuid = ?")) {
                    ps.setString(1, player.getUuid().toString());
                    try (ResultSet rs = ps.executeQuery()) {
                        if (rs.next()) {
                            ChatSettings s = new ChatSettings();
                            s.chatEnabled = rs.getBoolean("chat_enabled");
                            s.pmsEnabled = rs.getBoolean("pms_enabled");
                            String ign = rs.getString("ignored");
                            if (ign != null && !ign.isEmpty()) {
                                for (String u : ign.split(",")) {
                                    try { s.ignored.add(UUID.fromString(u)); } catch (IllegalArgumentException ignored) {}
                                }
                            }
                            player.setMeta(META_KEY, s);
                        }
                    }
                }
            }

            @Override
            public void save(@NotNull ThreeSeriesPlayer player, @NotNull Connection c) throws SQLException {
                ChatSettings s = player.getMeta(META_KEY);
                if (s == null) return;
                try (PreparedStatement ps = c.prepareStatement("""
                    INSERT INTO threeseries_chat_settings (uuid, chat_enabled, pms_enabled, ignored)
                    VALUES (?, ?, ?, ?)
                    ON CONFLICT(uuid) DO UPDATE SET
                        chat_enabled = excluded.chat_enabled,
                        pms_enabled = excluded.pms_enabled,
                        ignored = excluded.ignored
                """)) {
                    ps.setString(1, player.getUuid().toString());
                    ps.setBoolean(2, s.chatEnabled);
                    ps.setBoolean(3, s.pmsEnabled);
                    ps.setString(4, String.join(",", s.ignored.stream().map(UUID::toString).toList()));
                    ps.executeUpdate();
                }
            }
        };
    }
}
