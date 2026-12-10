package com.yourname.threeseries.gui;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.minimessage.MiniMessage;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.jetbrains.annotations.NotNull;

/**
 * Simple 3-row confirmation menu with Confirm (left) and Cancel (right) buttons.
 */
public class ConfirmMenu extends Menu {

    private final String title;
    private final Runnable onConfirm;
    private final Runnable onCancel;

    public ConfirmMenu(@NotNull Player player, @NotNull String title,
                       @NotNull Runnable onConfirm, @NotNull Runnable onCancel) {
        super(player);
        this.title = title;
        this.onConfirm = onConfirm;
        this.onCancel = onCancel;
    }

    @Override public @NotNull Component title() { return MiniMessage.miniMessage().deserialize(title); }
    @Override public int size() { return 27; }

    @Override
    public void setup() {
        for (int i = 0; i < 27; i++) {
            inventory.setItem(i, new ItemBuilder(Material.GRAY_STAINED_GLASS_PANE).name(" ").build());
        }
        inventory.setItem(11, new ItemBuilder(Material.LIME_STAINED_GLASS_PANE)
                .name("<green><bold>CONFIRM")
                .lore("<gray>Click to proceed").build());
        inventory.setItem(15, new ItemBuilder(Material.RED_STAINED_GLASS_PANE)
                .name("<red><bold>CANCEL")
                .lore("<gray>Click to abort").build());
    }

    @Override
    public void handleClick(@NotNull InventoryClickEvent event) {
        if (event.getRawSlot() == 11) { player.closeInventory(); onConfirm.run(); }
        else if (event.getRawSlot() == 15) { player.closeInventory(); onCancel.run(); }
    }
}
