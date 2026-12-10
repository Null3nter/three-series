package com.yourname.threeseries.gui;

import net.kyori.adventure.text.Component;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.NotNull;

import java.util.List;

/**
 * Abstract paginated menu with prev/next buttons on a reserved bottom row.
 * Subclasses implement {@link #getItems()} and {@link #getSlots()} (how many
 * item slots before the control row). Total size is {@code getSlots() + 9}.
 */
public abstract class PaginatedMenu extends Menu {

    protected int page = 0;

    protected PaginatedMenu(@NotNull Player player) { super(player); }

    @NotNull protected abstract List<ItemStack> getItems();
    protected abstract int getSlots();

    @Override public int size() { return getSlots() + 9; }

    protected int getMaxPage() {
        int total = getItems().size();
        return Math.max(0, (int) Math.ceil((double) total / getSlots()) - 1);
    }

    @Override
    public void setup() {
        List<ItemStack> items = getItems();
        int start = page * getSlots();
        for (int i = 0; i < getSlots() && (start + i) < items.size(); i++) {
            inventory.setItem(i, items.get(start + i));
        }
        int controlRow = getSlots();
        ItemStack glass = new ItemBuilder(Material.BLACK_STAINED_GLASS_PANE).name(" ").build();
        for (int i = 0; i < 9; i++) inventory.setItem(controlRow + i, glass);
        if (page > 0) inventory.setItem(controlRow + 0, new ItemBuilder(Material.ARROW).name("<yellow><bold>← Previous").build());
        if (page < getMaxPage()) inventory.setItem(controlRow + 8, new ItemBuilder(Material.ARROW).name("<yellow><bold>Next →").build());
        inventory.setItem(controlRow + 4, new ItemBuilder(Material.PAPER).name("<gray>Page <white>" + (page + 1) + "<gray> / <white>" + (getMaxPage() + 1)).build());
    }

    @Override
    public void handleClick(@NotNull InventoryClickEvent event) {
        int slot = event.getRawSlot();
        int controlRow = getSlots();
        if (slot < controlRow) handleClickItem(event);
        else if (slot == controlRow + 0 && page > 0) { page--; setup(); }
        else if (slot == controlRow + 8 && page < getMaxPage()) { page++; setup(); }
    }

    /** Called when an item in the data rows is clicked. Default: do nothing. */
    protected void handleClickItem(@NotNull InventoryClickEvent event) {}
}
