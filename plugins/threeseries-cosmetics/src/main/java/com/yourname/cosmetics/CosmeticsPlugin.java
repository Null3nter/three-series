package com.yourname.cosmetics;

import com.yourname.cosmetics.api.CosmeticsAPI;
import com.yourname.cosmetics.registry.CosmeticRegistry;
import com.yourname.cosmetics.equip.EquipManager;
import com.yourname.cosmetics.storage.CosmeticStorage;
import com.yourname.cosmetics.gui.WardrobeMenu;
import com.yourname.cosmetics.listener.PlayerListener;
import com.yourname.threeseries.api.ThreeSeriesAPI;
import org.bukkit.plugin.java.JavaPlugin;

/**
 * 3Series-Cosmetics - Secondary Core Plugin
 * 
 * Provides:
 * - Unified Cosmetic Registry
 * - Central /wardrobe GUI hub
 * - Active equip slots management
 * - CustomModelData & resource-pack item builder
 * - SQL unlock storage
 */
public class CosmeticsPlugin extends JavaPlugin {

    private static CosmeticsPlugin instance;
    private ThreeSeriesAPI coreAPI;
    private CosmeticRegistry registry;
    private EquipManager equipManager;
    private CosmeticStorage storage;

    @Override
    public void onEnable() {
        instance = this;
        
        // Get core API
        coreAPI = ThreeSeriesAPI.get();
        if (coreAPI == null) {
            getLogger().severe("3Series Core not found! Disabling...");
            getServer().getPluginManager().disablePlugin(this);
            return;
        }

        // Initialize storage
        storage = new CosmeticStorage(coreAPI.getDatabaseManager());
        
        // Initialize registry
        registry = new CosmeticRegistry();
        
        // Initialize equip manager
        equipManager = new EquipManager(this, storage, registry);
        
        // Register listeners
        getServer().getPluginManager().registerEvents(new PlayerListener(this, equipManager), this);
        
        // Register wardrobe menu
        coreAPI.getGuiManager().registerMenu("wardrobe", new WardrobeMenu(this, registry, equipManager));
        
        // Expose API via ServicesManager
        getServer().getServicesManager().register(
            CosmeticsAPI.class,
            new CosmeticsAPIImpl(),
            this,
            org.bukkit.plugin.ServicePriority.Normal
        );
        
        coreAPI.getMessenger().log("<green>3Series-Cosmetics enabled!");
    }

    @Override
    public void onDisable() {
        if (coreAPI != null) {
            coreAPI.getMessenger().log("<red>3Series-Cosmetics disabled!");
        }
    }

    public static CosmeticsPlugin getInstance() {
        return instance;
    }

    public ThreeSeriesAPI getCoreAPI() {
        return coreAPI;
    }

    public CosmeticRegistry getRegistry() {
        return registry;
    }

    public EquipManager getEquipManager() {
        return equipManager;
    }

    public CosmeticStorage getStorage() {
        return storage;
    }

    /**
     * API implementation exposed via ServicesManager
     */
    private class CosmeticsAPIImpl implements CosmeticsAPI {
        @Override
        public CosmeticRegistry getRegistry() {
            return registry;
        }

        @Override
        public EquipManager getEquipManager() {
            return equipManager;
        }

        @Override
        public boolean unlock(java.util.UUID playerId, String cosmeticId) {
            return storage.unlock(playerId, cosmeticId);
        }

        @Override
        public boolean isUnlocked(java.util.UUID playerId, String cosmeticId) {
            return storage.isUnlocked(playerId, cosmeticId);
        }
    }
}
