package com.yourname.essentials;

import com.yourname.threeseries.api.ThreeSeriesAPI;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerQuitEvent;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/** Tracks pending TPA requests with auto-expire. */
public class TpaManager implements Listener {

    public static class Request {
        final UUID from;
        final UUID to;
        final long expiresAt;
        public Request(UUID from, UUID to, long ttlMillis) { this.from = from; this.to = to; this.expiresAt = System.currentTimeMillis() + ttlMillis; }
        public boolean isExpired() { return System.currentTimeMillis() > expiresAt; }
    }

    private final EssentialsPlugin plugin;
    private final TeleportService teleport;
    private final Map<UUID, Request> pending = new ConcurrentHashMap<>();

    public TpaManager(EssentialsPlugin plugin, TeleportService teleport) {
        this.plugin = plugin;
        this.teleport = teleport;
    }

    public void create(@NotNull Player from, @NotNull Player to) {
        pending.put(to.getUniqueId(), new Request(from.getUniqueId(), to.getUniqueId(), 60_000));
    }

    public @Nullable Request consume(@NotNull Player target) {
        Request r = pending.remove(target.getUniqueId());
        if (r == null || r.isExpired()) return null;
        return r;
    }

    public void deny(@NotNull Player target) { pending.remove(target.getUniqueId()); }

    @EventHandler
    public void onQuit(PlayerQuitEvent event) { pending.remove(event.getPlayer().getUniqueId()); }
}
