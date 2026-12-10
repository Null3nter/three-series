package com.yourname.threeseries.util;

import com.yourname.threeseries.ThreeSeries;
import com.yourname.threeseries.config.ConfigManager;
import net.kyori.adventure.audience.Audience;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.minimessage.MiniMessage;
import net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer;
import org.bukkit.Bukkit;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;

/**
 * A messaging utility wrapper around Kyori Adventure's MiniMessage.
 * Provides a configurable prefix and helper methods for sending formatted messages.
 */
public class Messenger {

    private final ThreeSeries plugin;
    private final MiniMessage miniMessage;
    private String prefix;
    private String broadcastPrefix;

    public Messenger(@NotNull ThreeSeries plugin) {
        this.plugin = plugin;
        this.miniMessage = MiniMessage.miniMessage();
        reloadPrefix();
    }

    /**
     * Reloads the prefix strings from configuration.
     */
    public void reloadPrefix() {
        ConfigManager config = plugin.getConfigManager();
        this.prefix = config.getString("messaging.prefix", "<gradient:#6366f1:#8b5cf6>[3Series]</gradient> ");
        this.broadcastPrefix = config.getString("messaging.broadcast-prefix",
                "<gradient:#f59e0b:#ef4444>[Broadcast]</gradient> ");
    }

    /**
     * Sends a formatted MiniMessage to a player with the configured prefix.
     *
     * @param player  The target player
     * @param message The MiniMessage-formatted string
     */
    public void send(@NotNull Player player, @NotNull String message) {
        Component component = miniMessage.deserialize(prefix + message);
        player.sendMessage(component);
    }

    /**
     * Sends a formatted MiniMessage to a CommandSender with the configured prefix.
     *
     * @param sender  The target sender
     * @param message The MiniMessage-formatted string
     */
    public void send(@NotNull CommandSender sender, @NotNull String message) {
        Component component = miniMessage.deserialize(prefix + message);
        sender.sendMessage(component);
    }

    /**
     * Sends a formatted MiniMessage to any Adventure Audience with the configured prefix.
     *
     * @param audience The target audience
     * @param message  The MiniMessage-formatted string
     */
    public void send(@NotNull Audience audience, @NotNull String message) {
        Component component = miniMessage.deserialize(prefix + message);
        audience.sendMessage(component);
    }

    /**
     * Sends a raw formatted MiniMessage to a player without any prefix.
     *
     * @param player  The target player
     * @param message The MiniMessage-formatted string
     */
    public void sendRaw(@NotNull Player player, @NotNull String message) {
        Component component = miniMessage.deserialize(message);
        player.sendMessage(component);
    }

    /**
     * Sends a raw formatted MiniMessage to a CommandSender without any prefix.
     *
     * @param sender  The target sender
     * @param message The MiniMessage-formatted string
     */
    public void sendRaw(@NotNull CommandSender sender, @NotNull String message) {
        Component component = miniMessage.deserialize(message);
        sender.sendMessage(component);
    }

    /**
     * Broadcasts a formatted MiniMessage to all online players with the broadcast prefix.
     *
     * @param message The MiniMessage-formatted string
     */
    public void broadcast(@NotNull String message) {
        Component component = miniMessage.deserialize(broadcastPrefix + message);
        Bukkit.broadcast(component);
    }

    /**
     * Broadcasts a raw formatted MiniMessage to all online players without any prefix.
     *
     * @param message The MiniMessage-formatted string
     */
    public void broadcastRaw(@NotNull String message) {
        Component component = miniMessage.deserialize(message);
        Bukkit.broadcast(component);
    }

    /**
     * Sends a formatted MiniMessage as an action bar to a player.
     *
     * @param player  The target player
     * @param message The MiniMessage-formatted string
     */
    public void sendActionBar(@NotNull Player player, @NotNull String message) {
        Component component = miniMessage.deserialize(prefix + message);
        player.sendActionBar(component);
    }

    /**
     * Parses a MiniMessage string into a Component.
     *
     * @param message The MiniMessage-formatted string
     * @return The parsed Component
     */
    @NotNull
    public Component parse(@NotNull String message) {
        return miniMessage.deserialize(message);
    }

    /**
     * Parses a MiniMessage string with the prefix prepended.
     *
     * @param message The MiniMessage-formatted string
     * @return The parsed Component with prefix
     */
    @NotNull
    public Component parseWithPrefix(@NotNull String message) {
        return miniMessage.deserialize(prefix + message);
    }

    /**
     * Converts a Component to a legacy string (for logging or external use).
     *
     * @param component The Component to serialize
     * @return The legacy string representation
     */
    @NotNull
    public String toLegacy(@NotNull Component component) {
        return LegacyComponentSerializer.legacySection().serialize(component);
    }

    /**
     * Converts a Component to a MiniMessage string.
     *
     * @param component The Component to serialize
     * @return The MiniMessage string representation
     */
    @NotNull
    public String toMiniMessage(@NotNull Component component) {
        return miniMessage.serialize(component);
    }

    /**
     * Gets the current message prefix.
     *
     * @return The prefix string
     */
    @NotNull
    public String getPrefix() {
        return prefix;
    }

    /**
     * Gets the current broadcast prefix.
     *
     * @return The broadcast prefix string
     */
    @NotNull
    public String getBroadcastPrefix() {
        return broadcastPrefix;
    }

    /**
     * Gets the underlying MiniMessage instance.
     *
     * @return The MiniMessage instance
     */
    @NotNull
    public MiniMessage getMiniMessage() {
        return miniMessage;
    }
}
