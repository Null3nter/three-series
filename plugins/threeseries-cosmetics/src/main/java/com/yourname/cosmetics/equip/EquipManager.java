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

/**
 * Manages which cosmetics players have equipped
 * Each player can have 1 Hat, 1 Trail, 1 Wing set, 1 Pet, 1 Kill Effect, 1 Tag
 */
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
    
    /**
     * Equip a cosmetic for a player
     * Returns true if successfully equipped
     */
    public boolean equip(UUID playerId, String cosmeticId) {
        Cosmetic cosmetic = registry.get(cosmeticId);
        if (cosmetic == null) {
            return false;
        }
        
        // Check if player has unlocked this cosmetic
        if (!storage.isUnlocked(playerId, cosmeticId)) {
            return false;
        }
        
        // Equip the cosmetic (replaces any existing cosmetic of the same type)
        Map<CosmeticType, String> playerEquipped = equipped.computeIfAbsent(playerId, k -> new ConcurrentHashMap<>());
        playerEquipped.put(cosmetic.getType(), cosmeticId);
        
        // Save to database
        storage.saveEquipped(playerId, cosmetic.getType(), cosmeticId);
        
        return true;
    }
    
    /**
     * Unequip a cosmetic type for a player
     */
    public void unequip(UUID playerId, CosmeticType type) {
        Map<CosmeticType, String> playerEquipped = equipped.get(playerId);
        if (playerEquipped != null) {
            playerEquipped.remove(type);
            storage.saveEquipped(playerId, type, null);
        }
    }
    
    /**
     * Get the currently equipped cosmetic for a player and type
     */
    public Cosmetic getEquipped(UUID playerId, CosmeticType type) {
        Map<CosmeticType, String> playerEquipped = equipped.get(playerId);
        if (playerEquipped == null) {
            return null;
        }
        
        String cosmeticId = playerEquipped.get(type);
        return cosmeticId != null ? registry.get(cosmeticId) : null;
    }
    
    /**
     * Check if a player has a cosmetic type equipped
     */
    public boolean isEquipped(UUID playerId, CosmeticType type) {
        return getEquipped(playerId, type) != null;
    }
    
    /**
     * Load equipped cosmetics from database (called on player join)
     */
    public void loadEquipped(UUID playerId) {
        Map<CosmeticType, String> playerEquipped = storage.loadEquipped(playerId);
        equipped.put(playerId, new ConcurrentHashMap<>(playerEquipped));
    }
    
    /**
     * Unload player data from memory (called on player quit)
     */
    public void unloadPlayer(UUID playerId) {
        equipped.remove(playerId);
    }
    
    @EventHandler
    public void onPlayerJoin(PlayerJoinEvent event) {
        Player player = event.getPlayer();
        plugin.getServer().getScheduler().runTaskAsynchronously(plugin, () -> {
            loadEquipped(player.getUniqueId());
        });
    }
    
    @EventHandler
    public void onPlayerQuit(PlayerQuitEvent event) {
        unloadPlayer(event.getPlayer().getUniqueId());
    }
}
