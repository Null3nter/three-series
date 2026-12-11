package com.yourname.cosmetics.registry;

import com.yourname.cosmetics.api.Cosmetic;
import com.yourname.cosmetics.api.CosmeticType;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Central registry for all cosmetic items
 * Sub-plugins (Hats, Trails, Wings, Pets, KillEffects, Tags) register their cosmetics here on startup
 */
public class CosmeticRegistry {
    
    private final Map<String, Cosmetic> cosmetics = new ConcurrentHashMap<>();
    private final Map<CosmeticType, List<Cosmetic>> byType = new ConcurrentHashMap<>();
    
    /**
     * Register a cosmetic item
     * Called by sub-plugins during their onEnable()
     */
    public void register(Cosmetic cosmetic) {
        cosmetics.put(cosmetic.getId(), cosmetic);
        byType.computeIfAbsent(cosmetic.getType(), k -> new ArrayList<>()).add(cosmetic);
    }
    
    /**
     * Unregister a cosmetic item
     */
    public void unregister(String id) {
        Cosmetic cosmetic = cosmetics.remove(id);
        if (cosmetic != null) {
            List<Cosmetic> typeList = byType.get(cosmetic.getType());
            if (typeList != null) {
                typeList.remove(cosmetic);
            }
        }
    }
    
    /**
     * Get a cosmetic by ID
     */
    public Cosmetic get(String id) {
        return cosmetics.get(id);
    }
    
    /**
     * Check if a cosmetic exists
     */
    public boolean exists(String id) {
        return cosmetics.containsKey(id);
    }
    
    /**
     * Get all cosmetics of a specific type
     */
    public List<Cosmetic> getByType(CosmeticType type) {
        return byType.getOrDefault(type, Collections.emptyList());
    }
    
    /**
     * Get all registered cosmetics
     */
    public Collection<Cosmetic> getAll() {
        return Collections.unmodifiableCollection(cosmetics.values());
    }
    
    /**
     * Get total number of registered cosmetics
     */
    public int size() {
        return cosmetics.size();
    }
}
