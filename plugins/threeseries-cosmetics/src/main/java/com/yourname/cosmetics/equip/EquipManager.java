package com.yourname.cosmetics.equip;

import com.yourname.cosmetics.CosmeticsPlugin;
import com.yourname.cosmetics.api.Cosmetic;
import com.yourname.cosmetics.api.CosmeticType;
import com.yourname.cosmetics.registry.CosmeticRegistry;
import com.yourname.cosmetics.storage.CosmeticStorage;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

public class EquipManager implements Listener {
    private final CosmeticsPlugin plugin;
    private final CosmeticStorage storage;
    private final CosmeticRegistry registry;
    private final Map<UUID, Map<CosmeticType, String>> equipped = new ConcurrentHashMap<>();

    public EquipManager(CosmeticsPlugin plugin, CosmeticStorage storage, CosmeticRegistry registry) {
        this.plugin = plugin;
        this.storage = storage;
        this.registry = registry;
    }

    public boolean equip(UUID playerId, String cosmeticId) {
        Cosmetic cosmetic = registry.get(cosmeticId);
        if (cosmetic == null) return false;
        if (!storage.isUnlocked(playerId, cosmeticId)) return false;

        Map<CosmeticType, String> playerEquipped = equipped.computeIfAbsent(playerId, k -> new ConcurrentHashMap<>());
        playerEquipped.put(cosmetic.getType(), cosmeticId);
        storage.saveEquipped(playerId, cosmetic.getType(), cosmeticId);
        return true;
    }

    public void unequip(UUID playerId, CosmeticType type) {
        Map<CosmeticType, String> playerEquipped = equipped.get(playerId);
        if (playerEquipped != null) {
            playerEquipped.remove(type);
            storage.saveEquipped(playerId, type, null);
        }
    }

    public Cosmetic getEquipped(UUID playerId, CosmeticType type) {
        Map<CosmeticType, String> playerEquipped = equipped.get(playerId);
        if (playerEquipped == null) return null;
        String cosmeticId = playerEquipped.get(type);
        return cosmeticId != null ? registry.get(cosmeticId) : null;
    }

    public boolean isEquipped(UUID playerId, CosmeticType type) {
        return getEquipped(playerId, type) != null;
    }

    public void loadEquipped(UUID playerId) {
        Map<CosmeticType, String> playerEquipped = storage.loadEquipped(playerId);
        equipped.put(playerId, new ConcurrentHashMap<>(playerEquipped));
    }

    public void unloadPlayer(UUID playerId) {
        equipped.remove(playerId);
    }

    @EventHandler
    public void onPlayerJoin(PlayerJoinEvent event) {
        loadEquipped(event.getPlayer().getUniqueId());
    }

    @EventHandler
    public void onPlayerQuit(PlayerQuitEvent event) {
        unloadPlayer(event.getPlayer().getUniqueId());
    }
}
