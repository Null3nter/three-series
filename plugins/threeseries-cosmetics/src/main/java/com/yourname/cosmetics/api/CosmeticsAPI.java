package com.yourname.cosmetics.api;

import com.yourname.cosmetics.registry.CosmeticRegistry;
import com.yourname.cosmetics.equip.EquipManager;
import java.util.UUID;

/**
 * Public API for 3Series-Cosmetics
 * Exposed via Bukkit ServicesManager for child plugins to use
 */
public interface CosmeticsAPI {
    
    /**
     * Get the cosmetic registry
     */
    CosmeticRegistry getRegistry();
    
    /**
     * Get the equip manager
     */
    EquipManager getEquipManager();
    
    /**
     * Unlock a cosmetic for a player
     * Used by Crates, Shop, Quests, Ranks, etc.
     */
    boolean unlock(UUID playerId, String cosmeticId);
    
    /**
     * Check if a player has unlocked a cosmetic
     */
    boolean isUnlocked(UUID playerId, String cosmeticId);
}
