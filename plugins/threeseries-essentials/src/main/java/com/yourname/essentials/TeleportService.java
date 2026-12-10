package com.yourname.essentials;

import com.yourname.threeseries.api.ThreeSeriesAPI;
import net.kyori.adventure.text.minimessage.MiniMessage;
import net.kyori.adventure.title.Title;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;

import java.time.Duration;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Handles teleport countdown, cooldown, and the actual teleport action.
 * Uses core's Messenger and SoundManager.
 */
public class TeleportService {

    private final EssentialsPlugin plugin;
    private final ThreeSeriesAPI core;
    private final Map<UUID, Long> cooldowns = new ConcurrentHashMap<>();

    public TeleportService(EssentialsPlugin plugin, ThreeSeriesAPI core) {
        this.plugin = plugin;
        this.core = core;
    }

    public boolean hasCooldown(Player p) {
        Long until = cooldowns.get(p.getUniqueId());
        return until != null && System.currentTimeMillis() < until;
    }

    public long getCooldownSecondsLeft(Player p) {
        Long until = cooldowns.get(p.getUniqueId());
        if (until == null) return 0;
        long left = (until - System.currentTimeMillis()) / 1000;
        return Math.max(0, left);
    }

    public void countdownThenTeleport(@NotNull Player player, @NotNull Location destination, @NotNull String label) {
        int countdown = plugin.getConfig().getInt("essentials.teleport.countdown-seconds", 3);
        int cooldown = plugin.getConfig().getInt("essentials.teleport.cooldown-seconds", 60);

        if (hasCooldown(player) && !player.hasPermission("threeseries.teleport.bypass")) {
            core.getMessenger().send(player, "<red>You must wait <yellow>" + getCooldownSecondsLeft(player) + "s<red> before teleporting again.");
            return;
        }

        if (countdown <= 0) {
            doTeleport(player, destination, cooldown);
            return;
        }

        core.getMessenger().send(player, "<gray>Teleporting to <white>" + label + "<gray> in <yellow>" + countdown + "s<gray>. Don't move!");
        Location start = player.getLocation();
        Bukkit.getScheduler().runTaskTimer(plugin, task -> {
            if (!player.isOnline()) { task.cancel(); return; }
            if (player.getLocation().distanceSquared(start) > 1) {
                core.getMessenger().send(player, "<red>Teleport cancelled — you moved!");
                task.cancel();
                return;
            }
            player.showTitle(Title.title(
                    MiniMessage.miniMessage().deserialize("<yellow>" + (int) task.getTaskId()),
                    MiniMessage.miniMessage().deserialize("<gray>Teleporting..."),
                    Title.Times.times(Duration.ZERO, Duration.ofSeconds(1), Duration.ZERO)));
        }, 0, 20);

        Bukkit.getScheduler().runTaskLater(plugin, () -> {
            if (!player.isOnline()) return;
            if (player.getLocation().distanceSquared(start) > 1) {
                core.getMessenger().send(player, "<red>Teleport cancelled.");
                return;
            }
            doTeleport(player, destination, cooldown);
        }, countdown * 20L);
    }

    private void doTeleport(@NotNull Player player, @NotNull Location destination, int cooldownSec) {
        player.teleport(destination);
        core.getSoundManager().play(player, "teleport");
        core.getMessenger().send(player, "<green>Teleported!");
        cooldowns.put(player.getUniqueId(), System.currentTimeMillis() + cooldownSec * 1000L);
    }
}
