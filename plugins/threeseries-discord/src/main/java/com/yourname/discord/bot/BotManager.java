package com.yourname.discord.bot;

import com.yourname.discord.DiscordPlugin;
import net.dv8tion.jda.api.EmbedBuilder;
import net.dv8tion.jda.api.JDA;
import net.dv8tion.jda.api.JDABuilder;
import net.dv8tion.jda.api.entities.channel.concrete.TextChannel;
import net.dv8tion.jda.api.interactions.commands.OptionType;
import net.dv8tion.jda.api.interactions.commands.build.Commands;
import net.dv8tion.jda.api.interactions.commands.SlashCommandInteraction;
import net.dv8tion.jda.api.requests.GatewayIntent;
import net.dv8tion.jda.api.hooks.ListenerAdapter;
import net.dv8tion.jda.api.events.interaction.command.SlashCommandInteractionEvent;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Consumer;

public class BotManager extends ListenerAdapter {

    private final DiscordPlugin plugin;
    private final String token;
    private JDA jda;
    private final Map<String, Consumer<SlashCommandInteraction>> slashHandlers = new ConcurrentHashMap<>();

    public BotManager(DiscordPlugin plugin, String token) {
        this.plugin = plugin;
        this.token = token;
    }

    public void start() throws Exception {
        this.jda = JDABuilder.createDefault(token,
                GatewayIntent.GUILD_MESSAGES, GatewayIntent.MESSAGE_CONTENT,
                GatewayIntent.DIRECT_MESSAGES, GatewayIntent.GUILD_MEMBERS)
                .addEventListeners(this)
                .build()
                .awaitReady();
    }

    public void shutdown() {
        if (jda != null) jda.shutdown();
    }

    public @Nullable JDA getJDA() { return jda; }

    public void registerSlash(@NotNull String name, @NotNull String description,
                              @NotNull Consumer<SlashCommandInteraction> handler) {
        slashHandlers.put(name, handler);
    }

    public void syncCommands() {
        if (jda == null) return;
        var update = jda.updateCommands();
        for (var e : slashHandlers.entrySet()) {
            var builder = Commands.slash(e.getKey(), e.getKey());
            if (e.getKey().equals("link")) {
                builder = Commands.slash("link", "Link your Minecraft account")
                        .addOption(OptionType.STRING, "code", "6-digit in-game code", true);
            }
            update.addCommands(builder);
        }
        update.queue();
    }

    @Override
    public void onSlashCommandInteraction(@NotNull SlashCommandInteractionEvent event) {
        Consumer<SlashCommandInteraction> handler = slashHandlers.get(event.getName());
        if (handler != null) handler.accept(event.getInteraction());
    }

    public void sendEmbed(@NotNull String channelKey, @NotNull EmbedBuilder embed) {
        if (jda == null) return;
        long id = plugin.getConfig().getLong("discord." + channelKey, 0);
        if (id == 0) return;
        TextChannel ch = jda.getTextChannelById(id);
        if (ch != null) ch.sendMessageEmbeds(embed.build()).queue();
    }
}
