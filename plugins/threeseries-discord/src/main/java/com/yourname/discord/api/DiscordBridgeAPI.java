package com.yourname.discord.api;

import net.dv8tion.jda.api.EmbedBuilder;
import net.dv8tion.jda.api.JDA;
import net.dv8tion.jda.api.interactions.commands.SlashCommandInteraction;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.UUID;
import java.util.function.Consumer;

/**
 * Public bridge API exposed via Bukkit's {@code ServicesManager}.
 * Child plugins use this to send embeds, mod-logs, DM linked players,
 * or register their own Discord slash commands without running a separate bot.
 */
public interface DiscordBridgeAPI {

    /** Whether the Discord bot is fully connected. */
    boolean isConnected();

    /** The underlying JDA instance (for advanced use). */
    @Nullable JDA getJDA();

    /** Get the Discord user id linked to a Minecraft UUID, or empty. */
    long getDiscordId(@NotNull UUID playerUuid);

    /** Get the Minecraft UUID linked to a Discord user id, or null. */
    @Nullable UUID getPlayerUuid(long discordId);

    /** True if the player has completed the /link flow. */
    boolean isLinked(@NotNull UUID playerUuid);

    /** Send an embed to the configured chat channel. */
    void sendChatEmbed(@NotNull EmbedBuilder embed);

    /** Send an embed to the configured mod-logs channel. */
    void sendModLogEmbed(@NotNull String title, @NotNull String description,
                         @Nullable UUID targetUuid, @Nullable String issuerName);

    /** Send an embed to a channel by its configured key (e.g., "console"). */
    void sendEmbedToChannel(@NotNull String channelKey, @NotNull EmbedBuilder embed);

    /** DM a linked player. No-op if not linked. */
    void dmLinkedPlayer(@NotNull UUID playerUuid, @NotNull String content);

    /**
     * Register a Discord slash command. Command is pushed to Discord on next refresh.
     * The handler is invoked on JDA's worker thread — use {@code Bukkit.getScheduler()}
     * if you need to touch the main thread.
     */
    void registerSlashCommand(@NotNull String name, @NotNull String description,
                              @NotNull Consumer<SlashCommandInteraction> handler);
}
