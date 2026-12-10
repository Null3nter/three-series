package com.yourname.discord.bot;

import com.yourname.discord.DiscordPlugin;
import net.dv8tion.jda.api.events.message.MessageReceivedEvent;
import net.dv8tion.jda.api.hooks.ListenerAdapter;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.core.LogEvent;
import org.apache.logging.log4j.core.Logger;
import org.apache.logging.log4j.core.appender.AbstractAppender;
import org.apache.logging.log4j.core.config.Property;
import org.apache.logging.log4j.core.layout.PatternLayout;
import org.bukkit.Bukkit;
import org.jetbrains.annotations.NotNull;

import java.util.regex.Pattern;

/**
 * Bridges server console output to a Discord channel, and allows admins
 * in that channel to run server commands by typing them.
 */
public class ConsoleRelay {

    private final DiscordPlugin plugin;
    private final long consoleChannel;
    private Appender appender;
    private InputListener input;

    public ConsoleRelay(DiscordPlugin plugin) {
        this.plugin = plugin;
        this.consoleChannel = plugin.getConfig().getLong("discord.console-channel", 0);
    }

    public void attach() {
        if (plugin.getBot().getJDA() == null || consoleChannel == 0) return;

        this.appender = new Appender();
        Logger root = (Logger) LogManager.getRootLogger();
        root.addAppender(appender);
        appender.start();

        this.input = new InputListener();
        plugin.getBot().getJDA().addEventListener(input);
    }

    public void detach() {
        if (appender != null) {
            ((Logger) LogManager.getRootLogger()).removeAppender(appender);
            appender.stop();
        }
        if (input != null && plugin.getBot().getJDA() != null) {
            plugin.getBot().getJDA().removeEventListener(input);
        }
    }

    private class Appender extends AbstractAppender {
        private static final Pattern ANSI = Pattern.compile("\\u001B\\[[;\\d]*m");
        Appender() {
            super("DiscordConsole", null, PatternLayout.newBuilder().withPattern("[%d{HH:mm:ss}] [%level] %msg").build(), false, Property.EMPTY_ARRAY);
        }
        @Override
        public void append(@NotNull LogEvent event) {
            String msg = ANSI.matcher(event.getMessage().getFormattedMessage()).replaceAll("");
            if (msg.length() > 1900) msg = msg.substring(0, 1900) + "...";
            String finalMsg = msg;
            Bukkit.getScheduler().runTask(plugin, () -> {
                var ch = plugin.getBot().getJDA() != null ? plugin.getBot().getJDA().getTextChannelById(consoleChannel) : null;
                if (ch != null) ch.sendMessage("```\n" + finalMsg + "\n```").queue(s -> {}, f -> {});
            });
        }
    }

    private class InputListener extends ListenerAdapter {
        @Override
        public void onMessageReceived(@NotNull MessageReceivedEvent event) {
            if (!event.isFromGuild() || event.getAuthor().isBot()) return;
            if (event.getChannel().getIdLong() != consoleChannel) return;
            if (!plugin.getConfig().getBoolean("discord.console.allow-input", false)) return;
            String cmd = event.getMessage().getContentRaw().trim();
            if (cmd.isEmpty()) return;
            Bukkit.getScheduler().runTask(plugin, () -> Bukkit.dispatchCommand(Bukkit.getConsoleSender(), cmd));
            event.getMessage().addReaction(net.dv8tion.jda.api.entities.emoji.Emoji.fromUnicode("✅")).queue(s -> {}, f -> {});
        }
    }
}
