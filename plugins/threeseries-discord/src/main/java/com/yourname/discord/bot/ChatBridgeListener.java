package com.yourname.discord.bot;

import com.yourname.discord.DiscordPlugin;
import com.yourname.threeseries.api.ThreeSeriesAPI;
import net.dv8tion.jda.api.events.message.MessageReceivedEvent;
import net.dv8tion.jda.api.hooks.ListenerAdapter;
import net.kyori.adventure.text.minimessage.MiniMessage;
import org.bukkit.Bukkit;
import org.jetbrains.annotations.NotNull;

/** Mirrors messages from the configured chat channel back to Minecraft. */
public class ChatBridgeListener extends ListenerAdapter {

    private final DiscordPlugin plugin;
    private final ThreeSeriesAPI core;
    private final long chatChannel;

    public ChatBridgeListener(DiscordPlugin plugin, ThreeSeriesAPI core) {
        this.plugin = plugin;
        this.core = core;
        this.chatChannel = plugin.getConfig().getLong("discord.chat-channel", 0);
    }

    public void register() {
        if (plugin.getBot().getJDA() != null) {
            plugin.getBot().getJDA().addEventListener(this);
        }
    }

    @Override
    public void onMessageReceived(@NotNull MessageReceivedEvent event) {
        if (!event.isFromGuild() || event.getAuthor().isBot()) return;
        if (event.getChannel().getIdLong() != chatChannel) return;
        String formatted = "<blue>[Discord]</blue> <gradient:#a855f7:#6366f1>" +
                event.getAuthor().getName() + "</gradient>: <white>" +
                event.getMessage().getContentDisplay();
        Bukkit.broadcast(MiniMessage.miniMessage().deserialize(formatted));
    }
}
