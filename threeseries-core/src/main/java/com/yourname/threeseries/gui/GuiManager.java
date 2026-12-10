package com.yourname.threeseries.gui;

import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryCloseEvent;
import org.bukkit.event.inventory.InventoryDragEvent;
import org.bukkit.plugin.java.JavaPlugin;
import org.jetbrains.annotations.NotNull;
import org.bukkit.Bukkit;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Central menu lifecycle manager. Registers a single set of listeners and
 * dispatches inventory events to the open {@link Menu} for each player.
 * One instance lives in the core plugin.
 */
public class GuiManager implements Listener {

    private final JavaPlugin plugin;
    private final Map<UUID, Menu> openMenus = new ConcurrentHashMap<>();

    public GuiManager(@NotNull JavaPlugin plugin) {
        this.plugin = plugin;
        Bukkit.getPluginManager().registerEvents(this, plugin);
    }

    public void open(@NotNull Player player, @NotNull Menu menu) {
        openMenus.put(player.getUniqueId(), menu);
        menu.open();
    }

    public void close(@NotNull Player player) {
        openMenus.remove(player.getUniqueId());
        player.closeInventory();
    }

    @EventHandler(priority = EventPriority.HIGH)
    public void onClick(@NotNull InventoryClickEvent event) {
        if (!(event.getInventory().getHolder() instanceof Menu)) return;
        event.setCancelled(true);
        if (event.getWhoClicked() instanceof Player p) {
            ((Menu) event.getInventory().getHolder()).handleClick(event);
        }
    }

    @EventHandler(priority = EventPriority.HIGH)
    public void onDrag(@NotNull InventoryDragEvent event) {
        if (event.getInventory().getHolder() instanceof Menu) event.setCancelled(true);
    }

    @EventHandler
    public void onClose(@NotNull InventoryCloseEvent event) {
        if (event.getInventory().getHolder() instanceof Menu && event.getPlayer() instanceof Player p) {
            openMenus.remove(p.getUniqueId());
        }
    }
}
