package com.yourname.discord.bot;

import com.yourname.discord.DiscordPlugin;
import net.dv8tion.jda.api.EmbedBuilder;
import net.dv8tion.jda.api.entities.channel.concrete.TextChannel;
import net.dv8tion.jda.api.utils.messages.MessageEditData;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;

import java.time.Instant;
import java.util.stream.Collectors;

/**
 * Auto-updating status embed in the configured channel.
 * Shows online players, TPS, uptime, and max players.
 */
public class StatusTask {

    private final DiscordPlugin plugin;
    private long messageId = 0;
    private final TextChannel channel;

    public StatusTask(DiscordPlugin plugin) {
        this.plugin = plugin;
        long ch = plugin.getConfig().getLong("discord.status-channel", 0);
        this.channel = ch != 0 && plugin.getBot().getJDA() != null
                ? plugin.getBot().getJDA().getTextChannelById(ch)
                : null;
        this.messageId = plugin.getConfig().getLong("discord.status-message-id", 0);
    }

    public void start() {
        if (channel == null) return;
        int interval = plugin.getConfig().getInt("discord.status-interval-seconds", 30);
        Bukkit.getScheduler().runTaskTimerAsynchronously(plugin, this::tick, 20L, interval * 20L);
    }

    private void tick() {
        EmbedBuilder eb = new EmbedBuilder()
                .setTitle("📡 Server Status")
                .setColor(0x57F287)
                .setTimestamp(Instant.now());
        int online = Bukkit.getOnlinePlayers().size();
        int max = Bukkit.getMaxPlayers();
        double tps = Bukkit.getTPS()[0];
        String players = Bukkit.getOnlinePlayers().stream().map(Player::getName).collect(Collectors.joining(", "));
        if (players.isEmpty()) players = "—";
        eb.addField("Players", online + "/" + max, true);
        eb.addField("TPS", String.format("%.2f", tps), true);
        eb.addField("Online", players, false);

        if (messageId == 0) {
            channel.sendMessageEmbeds(eb.build()).queue(m -> {
                messageId = m.getIdLong();
                plugin.getConfig().set("discord.status-message-id", messageId);
                plugin.saveConfig();
            });
        } else {
            try (MessageEditData editData = MessageEditData.fromEmbeds(eb.build())) {
                channel.editMessageById(messageId, editData).queue(s -> {}, f -> {
                    messageId = 0;
                    plugin.getConfig().set("discord.status-message-id", 0);
                });
            }
        }
    }
}
