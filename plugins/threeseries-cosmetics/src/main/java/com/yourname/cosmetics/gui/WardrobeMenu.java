package com.yourname.cosmetics.gui;

import com.yourname.cosmetics.CosmeticsPlugin;
import com.yourname.cosmetics.api.Cosmetic;
import com.yourname.cosmetics.api.CosmeticType;
import com.yourname.cosmetics.registry.CosmeticRegistry;
import com.yourname.cosmetics.equip.EquipManager;
import com.yourname.threeseries.gui.Menu;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import java.util.List;

/**
 * Central wardrobe GUI that shows all cosmetic categories
 * Auto-generates tabs for installed sub-plugins
 */
public class WardrobeMenu extends Menu {
    
    private final CosmeticsPlugin plugin;
    private final CosmeticRegistry registry;
    private final EquipManager equipManager;
    
    public WardrobeMenu(CosmeticsPlugin plugin, CosmeticRegistry registry, EquipManager equipManager) {
        super("wardrobe", 54, "<gradient:#FFD700:#FFA500>Cosmetics Wardrobe</gradient>");
        this.plugin = plugin;
        this.registry = registry;
        this.equipManager = equipManager;
    }
    
    @Override
    public void open(Player player) {
        buildInventory();
        player.openInventory(getInventory());
    }
    
    private void buildInventory() {
        // Category buttons
        setItem(10, createCategoryButton(Material.DIAMOND_HELMET, "Hats", CosmeticType.HAT));
        setItem(12, createCategoryButton(Material.FEATHER, "Trails", CosmeticType.TRAIL));
        setItem(14, createCategoryButton(Material.ELYTRA, "Wings", CosmeticType.WING));
        setItem(16, createCategoryButton(Material.LEAD, "Pets", CosmeticType.PET));
        setItem(28, createCategoryButton(Material.FIREWORK_STAR, "Kill Effects", CosmeticType.KILL_EFFECT));
        setItem(30, createCategoryButton(Material.NAME_TAG, "Tags", CosmeticType.TAG));
        
        // Info panel
        setItem(49, plugin.getCoreAPI().getItemBuilder()
                .material(Material.BOOK)
                .name("<gold>Wardrobe Info</gold>")
                .lore("<gray>Equip cosmetics to customize")
                .lore("<gray>your appearance!")
                .lore("")
                .lore("<yellow>Total Cosmetics: <white>" + registry.size())
                .build());
    }
    
    private ItemStack createCategoryButton(Material material, String name, CosmeticType type) {
        List<Cosmetic> cosmetics = registry.getByType(type);
        int count = cosmetics.size();
        
        return plugin.getCoreAPI().getItemBuilder()
                .material(material)
                .name("<gradient:#5555FF:#AA55FF>" + name + "</gradient>")
                .lore("<gray>Click to view and equip")
                .lore("")
                .lore("<yellow>Available: <white>" + count)
                .build();
    }
    
    private void setItem(int slot, ItemStack item) {
        getInventory().setItem(slot, item);
    }
}
