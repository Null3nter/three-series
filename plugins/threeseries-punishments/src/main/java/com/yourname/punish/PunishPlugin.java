package com.yourname.punish;

import com.yourname.threeseries.api.ThreeSeriesAPI;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.minimessage.MiniMessage;
import net.kyori.adventure.text.serializer.plain.PlainTextComponentSerializer;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.AsyncPlayerChatEvent;
import org.bukkit.event.player.AsyncPlayerPreLoginEvent;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.UUID;

public final class PunishPlugin extends JavaPlugin implements Listener {

    private static PunishPlugin instance;
    private ThreeSeriesAPI core;
    private PunishmentManager punishments;
    private DiscordAudit discord;

    @Override
    public void onEnable() {
        instance = this;
        core = Bukkit.getServicesManager().load(ThreeSeriesAPI.class);
        if (core == null) { Bukkit.getPluginManager().disablePlugin(this); return; }
        saveDefaultConfig();
        this.punishments = new PunishmentManager(this, core);
        this.discord = new DiscordAudit(this, punishments);
        Bukkit.getPluginManager().registerEvents(this, this);
        getLogger().info("3Series-Punishments enabled.");
    }

    @Override public void onDisable() { instance = null; }
    public static PunishPlugin getInstance() { return instance; }
    public PunishmentManager getPunishments() { return punishments; }
    public DiscordAudit getDiscord() { return discord; }

    @EventHandler(priority = EventPriority.HIGHEST)
    public void onPreLogin(AsyncPlayerPreLoginEvent event) {
        Punishment ban = punishments.getActive(event.getUniqueId(), Punishment.Type.BAN);
        if (ban == null) return;
        Component reason = MiniMessage.miniMessage().deserialize(
                "<red><bold>You are banned.</bold>\n" +
                        "<gray>Reason: <white>" + ban.getReason() + "\n" +
                        (ban.isPermanent() ? "<gray>Duration: <red>Permanent" : "<gray>Expires: <yellow>" + new java.util.Date(ban.getExpiresAt()))
        );
        event.disallow(AsyncPlayerPreLoginEvent.Result.KICK_BANNED, reason);
    }

    @EventHandler(priority = EventPriority.MONITOR)
    public void onJoin(PlayerJoinEvent event) {
        Punishment mute = punishments.getActive(event.getPlayer().getUniqueId(), Punishment.Type.MUTE);
        if (mute != null) {
            core.getMessenger().send(event.getPlayer(), "<red>You are muted. Reason: <white>" + mute.getReason());
        }
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onChat(AsyncPlayerChatEvent event) {
        Punishment mute = punishments.getActive(event.getPlayer().getUniqueId(), Punishment.Type.MUTE);
        if (mute != null) {
            event.setCancelled(true);
            core.getMessenger().send(event.getPlayer(), "<red>You are muted: <white>" + mute.getReason());
        }
    }
}
