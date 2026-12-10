package com.yourname.punish;

import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.Nullable;

import java.lang.reflect.Method;
import java.util.UUID;

/**
 * Soft-dependency on 3Series-Discord. Uses reflection to avoid a hard
 * compile-time dependency on JDA types, so this plugin stays decoupled.
 */
public class DiscordAudit {

    private final PunishPlugin plugin;
    private final PunishmentManager punishments;

    public DiscordAudit(PunishPlugin plugin, PunishmentManager punishments) {
        this.plugin = plugin;
        this.punishments = punishments;
    }

    public void publish(Punishment p) {
        if (!Bukkit.getPluginManager().isPluginEnabled("ThreeSeriesDiscord")) return;
        try {
            Class<?> apiClass = Class.forName("com.yourname.discord.api.DiscordBridgeAPI");
            Object api = Bukkit.getServicesManager().load(apiClass);
            if (api == null) return;
            String issuer = p.getIssuer() == null ? "Console" : nameOf(p.getIssuer());
            String target = nameOf(p.getTarget());
            // sendModLogEmbed(title, description, targetUuid, issuerName)
            Method m = apiClass.getMethod("sendModLogEmbed", String.class, String.class, UUID.class, String.class);
            m.invoke(api,
                    p.getType().name() + " — " + target,
                    "Issuer: " + issuer + "\nReason: " + p.getReason() + "\nDuration: " + (p.isPermanent() ? "permanent" : (p.getExpiresAt() - p.getIssuedAt()) / 1000 + "s"),
                    p.getTarget(),
                    issuer
            );
            if (plugin.getConfig().getBoolean("punishments.discord.dm-linked-players", true) && p.getType() != Punishment.Type.KICK) {
                Method dm = apiClass.getMethod("dmLinkedPlayer", UUID.class, String.class);
                dm.invoke(api, p.getTarget(), "You have been " + p.getType().name().toLowerCase() + ". Reason: " + p.getReason());
            }
        } catch (Exception e) {
            plugin.getLogger().warning("Discord audit failed: " + e.getMessage());
        }
    }

    private String nameOf(@Nullable UUID uuid) {
        if (uuid == null) return "Console";
        Player p = Bukkit.getPlayer(uuid);
        if (p != null) return p.getName();
        return Bukkit.getOfflinePlayer(uuid).getName() != null ? Bukkit.getOfflinePlayer(uuid).getName() : uuid.toString();
    }
}
