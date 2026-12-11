package com.yourname.cosmetics.gui;

import com.yourname.cosmetics.CosmeticsPlugin;
import com.yourname.cosmetics.api.Cosmetic;
import com.yourname.cosmetics.api.CosmeticType;
import com.yourname.cosmetics.registry.CosmeticRegistry;
import com.yourname.cosmetics.equip.EquipManager;
import com.yourname.threeseries.gui.Menu;
import com.yourname.threeseries.gui.ItemBuilder;
import net.kyori.adventure.text.Component;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.NotNull;

import java.util.List;

/**
 * Central wardrobe GUI that shows all cosmetic categories.
 * Auto-generates tabs for installed sub-plugins.
 */
public class WardrobeMenu extends Menu {
    
    private final CosmeticsPlugin plugin;
    private final CosmeticRegistry registry;
    private final EquipManager equipManager;
    
    public WardrobeMenu(@NotNull Player player, CosmeticsPlugin plugin, CosmeticRegistry registry, EquipManager equipManager) {
        super(player);
        this.plugin = plugin;
        this.registry = registry;
        this.equipManager = equipManager;
    }
    
    @Override
    public @NotNull Component title() {
        return Component.text("Cosmetics Wardrobe");
    }
    
    @Override
    public int size() {
        return 54;
    }
    
    @Override
    public void setup() {
        // Category buttons
        setItem(10, createCategoryButton(Material.DIAMOND_HELMET, "Hats", CosmeticType.HAT));
        setItem(12, createCategoryButton(Material.FEATHER, "Trails", CosmeticType.TRAIL));
        setItem(14, createCategoryButton(Material.ELYTRA, "Wings", CosmeticType.WING));
        setItem(16, createCategoryButton(Material.LEAD, "Pets", CosmeticType.PET));
        setItem(28, createCategoryButton(Material.FIREWORK_STAR, "Kill Effects", CosmeticType.KILL_EFFECT));
        setItem(30, createCategoryButton(Material.NAME_TAG, "Tags", CosmeticType.TAG));
        
        // Info panel
        setItem(49, new ItemBuilder(Material.BOOK)
                .name("<white>Wardrobe Info")
                .lore("<gray>Equip cosmetics to customize")
                .lore("<gray>your appearance!")
                .lore("")
                .lore("<gray>Total Cosmetics: " + registry.size())
                .build());
    }
    
    @Override
    public void handleClick(@NotNull InventoryClickEvent event) {
        int slot = event.getSlot();
        switch (slot) {
            case 10 -> openCategory(CosmeticType.HAT);
            case 12 -> openCategory(CosmeticType.TRAIL);
            case 14 -> openCategory(CosmeticType.WING);
            case 16 -> openCategory(CosmeticType.PET);
            case 28 -> openCategory(CosmeticType.KILL_EFFECT);
            case 30 -> openCategory(CosmeticType.TAG);
        }
    }
    
    private void openCategory(CosmeticType type) {
        getPlayer().closeInventory();
    }
    
    private ItemStack createCategoryButton(Material material, String name, CosmeticType type) {
        List<Cosmetic> cosmetics = registry.getByType(type);
        int count = cosmetics.size();
        
        return new ItemBuilder(material)
                .name("<white>" + name)
                .lore("<gray>Click to view and equip")
                .lore("")
                .lore("<gray>Available: " + count)
                .build();
    }
    
    private void setItem(int slot, ItemStack item) {
        getInventory().setItem(slot, item);
    }
}
