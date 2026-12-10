package com.yourname.chat;

import com.yourname.threeseries.api.ThreeSeriesAPI;
import io.papermc.paper.event.player.AsyncChatEvent;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.event.HoverEvent;
import net.kyori.adventure.text.minimessage.MiniMessage;
import net.kyori.adventure.text.serializer.plain.PlainTextComponentSerializer;
import org.bukkit.Bukkit;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.plugin.java.JavaPlugin;
import org.jetbrains.annotations.NotNull;

import java.io.File;
import java.time.Duration;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public final class ChatPlugin extends JavaPlugin implements Listener {

    private static ChatPlugin instance;
    private ThreeSeriesAPI core;
    private FileConfiguration config;
    private int localRadius;

    @Override
    public void onEnable() {
        instance = this;
        core = Bukkit.getServicesManager().load(ThreeSeriesAPI.class);
        if (core == null) { Bukkit.getPluginManager().disablePlugin(this); return; }

        saveDefaultConfig();
        config = YamlConfiguration.loadConfiguration(new File(getDataFolder(), "config.yml"));
        localRadius = config.getInt("chat.local-radius", 100);

        // Register extension
        core.registerPlayerDataExtension(ChatSettings.extension());

        Bukkit.getPluginManager().registerEvents(this, this);
        getLogger().info("3Series-Chat enabled.");
    }

    @Override public void onDisable() { instance = null; }
    public static ChatPlugin getInstance() { return instance; }

    public void reload() {
        config = YamlConfiguration.loadConfiguration(new File(getDataFolder(), "config.yml"));
        localRadius = config.getInt("chat.local-radius", 100);
    }

    @EventHandler(priority = EventPriority.NORMAL)
    public void onChat(@NotNull AsyncChatEvent event) {
        Player speaker = event.getPlayer();
        ChatSettings settings = ChatSettings.getOrCreate(speaker);
        if (!settings.isChatEnabled()) { event.setCancelled(true); return; }

        String plain = PlainTextComponentSerializer.plainText().serialize(event.message());
        boolean global = config.getString("chat.global-prefix", "!").length() > 0 && plain.startsWith(config.getString("chat.global-prefix", "!"));
        if (global) plain = plain.substring(1);

        // Create effectively-final copies for lambda capture
        final String finalPlain = plain;
        final Component displayName = buildDisplayName(speaker);

        Component formatted = MiniMessage.miniMessage().deserialize(
                prefixFor(speaker) + "<hover:show_text:'" + hoverText(speaker) + "'><player></hover><gray>: <white><message>"
        ).replaceText(b -> b.matchLiteral("<player>").replacement(displayName))
         .replaceText(b -> b.matchLiteral("<message>").replacement(applyMentions(Component.text(finalPlain), finalPlain)));

        event.renderer((source, sd, msg, audience) -> formatted);

        if (!global && localRadius > 0) {
            // Filter viewers to those within radius
            Set<org.bukkit.entity.Player> viewers = new HashSet<>();
            for (org.bukkit.entity.Player p : Bukkit.getOnlinePlayers()) {
                if (p.getWorld().equals(speaker.getWorld()) && p.getLocation().distanceSquared(speaker.getLocation()) <= (double) localRadius * localRadius) {
                    viewers.add(p);
                }
            }
            event.viewers().clear();
            event.viewers().addAll(viewers);
        }
    }

    private @NotNull Component buildDisplayName(@NotNull Player p) {
        return MiniMessage.miniMessage().deserialize("<gradient:#a855f7:#6366f1>" + p.getName() + "</gradient>");
    }

    private @NotNull String prefixFor(@NotNull Player p) {
        if (p.hasPermission("threeseries.prefix.admin")) return config.getString("chat.prefixes.admin", "<red><bold>[Admin]</bold> ");
        if (p.hasPermission("threeseries.prefix.mod")) return config.getString("chat.prefixes.mod", "<blue><bold>[Mod]</bold> ");
        if (p.hasPermission("threeseries.prefix.vip")) return config.getString("chat.prefixes.vip", "<gold><bold>[VIP]</bold> ");
        return config.getString("chat.prefixes.default", "<gray>");
    }

    private @NotNull String hoverText(@NotNull Player p) {
        StringBuilder sb = new StringBuilder();
        sb.append("<gradient:#a855f7:#6366f1><bold>").append(p.getName()).append("</bold></gradient>\n");
        if (core == null) return sb.toString();
        var prof = core.getPlayer(p);
        if (prof != null) {
            if (config.getBoolean("chat.hover.show-playtime", true)) {
                long ms = prof.getPlayTimeMillis();
                Duration d = Duration.ofMillis(ms);
                sb.append("<gray>Playtime: <white>").append(d.toHours()).append("h ").append(d.toMinutesPart()).append("m\n");
            }
            Double bal = prof.getMeta("economy.balance");
            if (config.getBoolean("chat.hover.show-balance", true) && bal != null) {
                sb.append("<gray>Balance: <gold>").append(String.format("%.2f", bal)).append("\n");
            }
            String tag = prof.getMeta("discord.tag");
            if (config.getBoolean("chat.hover.show-discord", true) && tag != null) {
                sb.append("<gray>Discord: <blue>").append(tag).append("\n");
            }
        }
        return sb.toString().replaceAll("\n$", "");
    }

    private @NotNull Component applyMentions(@NotNull Component base, @NotNull String raw) {
        if (!config.getBoolean("chat.mentions.enabled", true) || core == null) return base;
        
        final String mentionColor = config.getString("chat.mentions.color", "<yellow><bold>");
        final String mentionSound = config.getString("chat.mentions.sound");
        
        Component result = base;
        for (Player online : Bukkit.getOnlinePlayers()) {
            final String playerName = online.getName();
            if (raw.toLowerCase().contains("@" + playerName.toLowerCase()) || raw.toLowerCase().contains(playerName.toLowerCase())) {
                if (mentionSound != null) {
                    core.getSoundManager().play(online, mentionSound);
                }
                
                // Build replacement component
                Component replacement = MiniMessage.miniMessage().deserialize(mentionColor + playerName + "</bold></yellow>");
                
                // Apply replacement
                result = result.replaceText(b -> b.matchLiteral(playerName).replacement(replacement));
            }
        }
        return result;
    }
}
