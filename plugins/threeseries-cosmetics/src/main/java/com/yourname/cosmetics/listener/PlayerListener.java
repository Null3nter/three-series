package com.yourname.cosmetics.listener;

import com.yourname.cosmetics.CosmeticsPlugin;
import com.yourname.cosmetics.equip.EquipManager;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerQuitEvent;

/**
 * Handles player join/quit events for cosmetic data loading
 */
public class PlayerListener implements Listener {
    
    private final CosmeticsPlugin plugin;
    private final EquipManager equipManager;
    
    public PlayerListener(CosmeticsPlugin plugin, EquipManager equipManager) {
        this.plugin = plugin;
        this.equipManager = equipManager;
    }
    
    @EventHandler
    public void onPlayerJoin(PlayerJoinEvent event) {
        Player player = event.getPlayer();
        // Load equipped cosmetics asynchronously
        plugin.getServer().getScheduler().runTaskAsynchronously(plugin, () -> {
            equipManager.loadEquipped(player.getUniqueId());
        });
    }
    
    @EventHandler
    public void onPlayerQuit(PlayerQuitEvent event) {
        Player player = event.getPlayer();
        // Unload player data
        equipManager.unloadPlayer(player.getUniqueId());
    }
}
