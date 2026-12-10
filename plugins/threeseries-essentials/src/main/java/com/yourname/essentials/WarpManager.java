package com.yourname.essentials;

import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.configuration.file.YamlConfiguration;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.HashMap;
import java.util.Map;
import java.util.Set;

/** Warps stored in the plugin's config.yml. */
public class WarpManager {
    private final EssentialsPlugin plugin;
    public WarpManager(EssentialsPlugin plugin) { this.plugin = plugin; }

    public boolean setWarp(String name, @NotNull Location loc) {
        String base = "essentials.warps." + name;
        plugin.getConfig().set(base + ".world", loc.getWorld().getName());
        plugin.getConfig().set(base + ".x", loc.getX());
        plugin.getConfig().set(base + ".y", loc.getY());
        plugin.getConfig().set(base + ".z", loc.getZ());
        plugin.getConfig().set(base + ".yaw", loc.getYaw());
        plugin.getConfig().set(base + ".pitch", loc.getPitch());
        plugin.saveConfig();
        return true;
    }

    public boolean deleteWarp(String name) {
        if (!plugin.getConfig().contains("essentials.warps." + name)) return false;
        plugin.getConfig().set("essentials.warps." + name, null);
        plugin.saveConfig();
        return true;
    }

    public @Nullable Location getWarp(String name) {
        String base = "essentials.warps." + name;
        if (!plugin.getConfig().contains(base)) return null;
        var world = Bukkit.getWorld(plugin.getConfig().getString(base + ".world"));
        if (world == null) return null;
        return new Location(world,
                plugin.getConfig().getDouble(base + ".x"),
                plugin.getConfig().getDouble(base + ".y"),
                plugin.getConfig().getDouble(base + ".z"),
                (float) plugin.getConfig().getDouble(base + ".yaw"),
                (float) plugin.getConfig().getDouble(base + ".pitch"));
    }

    public Set<String> listWarps() {
        var section = plugin.getConfig().getConfigurationSection("essentials.warps");
        return section == null ? Set.of() : section.getKeys(false);
    }
}
