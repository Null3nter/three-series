package com.yourname.discord;

import com.yourname.discord.api.DiscordBridgeAPI;
import com.yourname.discord.bot.BotManager;
import com.yourname.discord.bot.ChatBridgeListener;
import com.yourname.discord.bot.ConsoleRelay;
import com.yourname.discord.bot.StatusTask;
import com.yourname.discord.chat.ChatMirrorListener;
import com.yourname.discord.link.LinkService;
import com.yourname.threeseries.api.ThreeSeriesAPI;
import net.dv8tion.jda.api.EmbedBuilder;
import net.dv8tion.jda.api.JDA;
import net.dv8tion.jda.api.interactions.commands.SlashCommandInteraction;
import org.bukkit.Bukkit;
import org.bukkit.plugin.ServicePriority;
import org.bukkit.plugin.java.JavaPlugin;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.UUID;
import java.util.function.Consumer;

public final class DiscordPlugin extends JavaPlugin implements DiscordBridgeAPI {

    private static DiscordPlugin instance;
    private ThreeSeriesAPI core;
    private BotManager bot;
    private LinkService links;
    private ConsoleRelay consoleRelay;

    @Override
    public void onEnable() {
        instance = this;
        core = Bukkit.getServicesManager().load(ThreeSeriesAPI.class);
        if (core == null) { Bukkit.getPluginManager().disablePlugin(this); return; }
        saveDefaultConfig();

        String token = getConfig().getString("discord.token", "");
        if (token.isBlank() || token.equals("PUT_YOUR_BOT_TOKEN_HERE")) {
            getLogger().severe("Discord token not configured. Bot will not start.");
            return;
        }

        this.bot = new BotManager(this, token);
        this.links = new LinkService(this, core);
        core.registerPlayerDataExtension(links.extension());

        // Register services
        Bukkit.getServicesManager().register(DiscordBridgeAPI.class, this, this, ServicePriority.Normal);

        // Start the bot async so we don't block the main thread
        Bukkit.getScheduler().runTaskAsynchronously(this, () -> {
            try {
                bot.start();
                // Register listeners after JDA is ready
                new ChatBridgeListener(this, core).register();
                new ChatMirrorListener(this, core).register();
                if (getConfig().getBoolean("discord.console.enabled", false)) {
                    this.consoleRelay = new ConsoleRelay(this);
                    consoleRelay.attach();
                }
                new StatusTask(this).start();
                // Register the default /link slash command on Discord
                bot.registerSlash("link", "Link your Minecraft account", interaction -> {
                    String code = interaction.getOption("code").getAsString();
                    links.completeFromDiscord(interaction, code);
                });
                bot.syncCommands();
                getLogger().info("Discord bot connected.");
            } catch (Exception e) {
                getLogger().severe("Failed to start Discord bot: " + e.getMessage());
            }
        });
    }

    @Override
    public void onDisable() {
        if (consoleRelay != null) consoleRelay.detach();
        if (bot != null) bot.shutdown();
        Bukkit.getServicesManager().unregisterAll(this);
        instance = null;
    }

    public static DiscordPlugin getInstance() { return instance; }
    public ThreeSeriesAPI getCore() { return core; }
    public BotManager getBot() { return bot; }
    public LinkService getLinks() { return links; }

    // ── DiscordBridgeAPI impl ────────────────────────────────────────────

    @Override public boolean isConnected() { return bot != null && bot.getJDA() != null; }
    @Override public @Nullable JDA getJDA() { return bot == null ? null : bot.getJDA(); }
    @Override public long getDiscordId(@NotNull UUID playerUuid) { return links.getDiscordId(playerUuid); }
    @Override public @Nullable UUID getPlayerUuid(long discordId) { return links.getPlayerUuid(discordId); }
    @Override public boolean isLinked(@NotNull UUID playerUuid) { return links.isLinked(playerUuid); }

    @Override
    public void sendChatEmbed(@NotNull EmbedBuilder embed) {
        bot.sendEmbed("chat-channel", embed);
    }

    @Override
    public void sendModLogEmbed(@NotNull String title, @NotNull String description,
                                @Nullable UUID targetUuid, @Nullable String issuerName) {
        EmbedBuilder eb = new EmbedBuilder()
                .setTitle(title)
                .setDescription(description)
                .setColor(0xed4245);
        if (issuerName != null) eb.addField("Issuer", issuerName, true);
        if (targetUuid != null) eb.addField("Target UUID", targetUuid.toString(), true);
        bot.sendEmbed("mod-logs-channel", eb);
    }

    @Override
    public void sendEmbedToChannel(@NotNull String channelKey, @NotNull EmbedBuilder embed) {
        bot.sendEmbed(channelKey, embed);
    }

    @Override
    public void dmLinkedPlayer(@NotNull UUID playerUuid, @NotNull String content) {
        links.dmLinkedPlayer(playerUuid, content);
    }

    @Override
    public void registerSlashCommand(@NotNull String name, @NotNull String description,
                                     @NotNull Consumer<SlashCommandInteraction> handler) {
        bot.registerSlash(name, description, handler);
    }
}
