package com.yourname.discord.chat;

import com.yourname.discord.DiscordPlugin;
import com.yourname.threeseries.api.ThreeSeriesAPI;
import io.papermc.paper.event.player.AsyncChatEvent;
import net.dv8tion.jda.api.entities.Webhook;
import net.dv8tion.jda.api.entities.channel.concrete.TextChannel;
import net.dv8tion.jda.api.utils.WebhookClientBuilder;
import net.dv8tion.jda.api.utils.messages.MessageCreateBuilder;
import net.dv8tion.jda.api.utils.messages.MessageCreateData;
import net.kyori.adventure.text.serializer.plain.PlainTextComponentSerializer;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.jetbrains.annotations.NotNull;

/** Mirrors in-game chat to Discord using a player-head webhook. */
public class ChatMirrorListener implements Listener {

    private final DiscordPlugin plugin;
    private final ThreeSeriesAPI core;
    private final long chatChannel;
    private final String webhookUrl;

    public ChatMirrorListener(DiscordPlugin plugin, ThreeSeriesAPI core) {
        this.plugin = plugin;
        this.core = core;
        this.chatChannel = plugin.getConfig().getLong("discord.chat-channel", 0);
        this.webhookUrl = plugin.getConfig().getString("discord.chat-webhook-url", "");
    }

    public void register() {
        org.bukkit.Bukkit.getPluginManager().registerEvents(this, plugin);
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onChat(@NotNull AsyncChatEvent event) {
        if (!(event.getPlayer() instanceof Player p)) return;
        String text = PlainTextComponentSerializer.plainText().serialize(event.message());
        String avatar = "https://crafatar.com/avatars/" + p.getUniqueId() + "?overlay=true";

        if (webhookUrl != null && !webhookUrl.isBlank()) {
            try (MessageCreateData msg = new MessageCreateBuilder().setContent(text).build()) {
                new WebhookClientBuilder(webhookUrl)
                        .buildJDA()
                        .sendMessage(msg)
                        .setUsername(p.getName())
                        .setAvatarUrl(avatar)
                        .queue(s -> {}, f -> {});
            }
        } else if (plugin.getBot().getJDA() != null && chatChannel != 0) {
            TextChannel ch = plugin.getBot().getJDA().getTextChannelById(chatChannel);
            if (ch != null) {
                ch.sendMessage("**" + p.getName() + "**: " + text).queue(s -> {}, f -> {});
            }
        }
    }
}
