package com.yourname.threeseries.gui;

import net.kyori.adventure.text.Component;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryHolder;
import org.jetbrains.annotations.NotNull;

/**
 * Base class for custom chest GUIs.
 * Subclasses provide title, size, and click handling; the {@link GuiManager}
 * handles registration and click event dispatch.
 */
public abstract class Menu implements InventoryHolder {

    protected final Player player;
    protected Inventory inventory;

    protected Menu(@NotNull Player player) {
        this.player = player;
    }

    @NotNull public abstract Component title();
    public abstract int size();
    public abstract void setup();
    public abstract void handleClick(@NotNull InventoryClickEvent event);

    public void open() {
        this.inventory = Bukkit.createInventory(this, size(), title());
        setup();
        player.openInventory(inventory);
    }

    @NotNull public Player getPlayer() { return player; }
    @Override public @NotNull Inventory getInventory() { return inventory; }
}
