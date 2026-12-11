package com.yourname.cosmetics.api;

import org.bukkit.Material;

/**
 * Represents a cosmetic item that can be equipped by players
 */
public class Cosmetic {
    
    private final String id;
    private final String name;
    private final CosmeticType type;
    private final Material displayMaterial;
    private final int customModelData;
    private final String permission;
    
    public Cosmetic(String id, String name, CosmeticType type, Material displayMaterial, int customModelData, String permission) {
        this.id = id;
        this.name = name;
        this.type = type;
        this.displayMaterial = displayMaterial;
        this.customModelData = customModelData;
        this.permission = permission;
    }
    
    public String getId() { return id; }
    public String getName() { return name; }
    public CosmeticType getType() { return type; }
    public Material getDisplayMaterial() { return displayMaterial; }
    public int getCustomModelData() { return customModelData; }
    public String getPermission() { return permission; }
}
