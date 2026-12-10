package com.yourname.discord.link;

import com.yourname.discord.DiscordPlugin;
import com.yourname.threeseries.api.ThreeSeriesAPI;
import com.yourname.threeseries.database.DatabaseManager;
import com.yourname.threeseries.player.PlayerDataExtension;
import com.yourname.threeseries.player.ThreeSeriesPlayer;
import net.dv8tion.jda.api.interactions.commands.SlashCommandInteraction;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ThreadLocalRandom;

public class LinkService {

    public static final String META_KEY = "discord.id";
    public static final String TAG_KEY = "discord.tag";

    private final DiscordPlugin plugin;
    private final ThreeSeriesAPI core;
    private final Map<String, UUID> pendingCodes = new ConcurrentHashMap<>(); // code -> mc uuid

    public LinkService(DiscordPlugin plugin, ThreeSeriesAPI core) {
        this.plugin = plugin;
        this.core = core;
    }

    public String generateCode(@NotNull Player player) {
        String code = String.format("%06d", ThreadLocalRandom.current().nextInt(1_000_000));
        pendingCodes.put(code, player.getUniqueId());
        return code;
    }

    public void completeFromDiscord(@NotNull SlashCommandInteraction interaction, @NotNull String code) {
        UUID mc = pendingCodes.remove(code);
        if (mc == null) {
            interaction.reply("❌ Invalid or expired code.").setEphemeral(true).queue();
            return;
        }
        long discordId = interaction.getUser().getIdLong();
        String tag = interaction.getUser().getName();
        link(mc, discordId, tag);
        interaction.reply("✅ Linked to `" + mc + "`!").setEphemeral(true).queue();
        Player online = org.bukkit.Bukkit.getPlayer(mc);
        if (online != null) {
            core.getMessenger().send(online, "<green>Your account has been linked to Discord user <blue>" + tag + "<green>!");
        }
    }

    private void link(UUID mc, long discordId, String tag) {
        ThreeSeriesPlayer p = core.getPlayer(mc);
        if (p == null) return;
        p.setMeta(META_KEY, discordId);
        p.setMeta(TAG_KEY, tag);
        try (Connection c = core.getDatabaseManager().getConnection();
             PreparedStatement ps = c.prepareStatement("""
                INSERT INTO threeseries_discord_links (uuid, discord_id, discord_tag)
                VALUES (?, ?, ?)
                ON CONFLICT(uuid) DO UPDATE SET discord_id = excluded.discord_id, discord_tag = excluded.discord_tag
             """)) {
            ps.setString(1, mc.toString());
            ps.setLong(2, discordId);
            ps.setString(3, tag);
            ps.executeUpdate();
        } catch (SQLException e) {
            plugin.getLogger().warning("Failed to persist link: " + e.getMessage());
        }
    }

    public long getDiscordId(UUID mc) {
        ThreeSeriesPlayer p = core.getPlayer(mc);
        if (p == null) return 0;
        Long id = p.getMeta(META_KEY);
        return id != null ? id : 0;
    }

    public @Nullable UUID getPlayerUuid(long discordId) {
        try (Connection c = core.getDatabaseManager().getConnection();
             PreparedStatement ps = c.prepareStatement("SELECT uuid FROM threeseries_discord_links WHERE discord_id = ?")) {
            ps.setLong(1, discordId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? UUID.fromString(rs.getString("uuid")) : null;
            }
        } catch (SQLException e) { return null; }
    }

    public boolean isLinked(UUID mc) { return getDiscordId(mc) != 0; }

    public void dmLinkedPlayer(UUID mc, String content) {
        if (plugin.getBot().getJDA() == null) return;
        long id = getDiscordId(mc);
        if (id == 0) return;
        plugin.getBot().getJDA().retrieveUserById(id).queue(user -> {
            if (user == null) return;
            user.openPrivateChannel().queue(ch -> ch.sendMessage(content).queue(s -> {}, f -> {}));
        });
    }

    public PlayerDataExtension extension() {
        return new PlayerDataExtension() {
            @Override public @NotNull String id() { return "discord-link"; }

            @Override
            public void prepare(@NotNull DatabaseManager db) throws SQLException {
                try (Connection c = db.getConnection(); Statement s = c.createStatement()) {
                    s.executeUpdate("""
                        CREATE TABLE IF NOT EXISTS threeseries_discord_links (
                            uuid VARCHAR(36) PRIMARY KEY,
                            discord_id BIGINT NOT NULL,
                            discord_tag VARCHAR(64) NOT NULL
                        )
                    """);
                }
            }

            @Override
            public void load(@NotNull ThreeSeriesPlayer player, @NotNull Connection c) throws SQLException {
                try (PreparedStatement ps = c.prepareStatement("SELECT discord_id, discord_tag FROM threeseries_discord_links WHERE uuid = ?")) {
                    ps.setString(1, player.getUuid().toString());
                    try (ResultSet rs = ps.executeQuery()) {
                        if (rs.next()) {
                            player.setMeta(META_KEY, rs.getLong("discord_id"));
                            player.setMeta(TAG_KEY, rs.getString("discord_tag"));
                        }
                    }
                }
            }

            @Override
            public void save(@NotNull ThreeSeriesPlayer player, @NotNull Connection c) throws SQLException {
                Long id = player.getMeta(META_KEY);
                String tag = player.getMeta(TAG_KEY);
                if (id == null || tag == null) return;
                try (PreparedStatement ps = c.prepareStatement("""
                    INSERT INTO threeseries_discord_links (uuid, discord_id, discord_tag)
                    VALUES (?, ?, ?)
                    ON CONFLICT(uuid) DO UPDATE SET discord_id = excluded.discord_id, discord_tag = excluded.discord_tag
                """)) {
                    ps.setString(1, player.getUuid().toString());
                    ps.setLong(2, id);
                    ps.setString(3, tag);
                    ps.executeUpdate();
                }
            }
        };
    }
}
