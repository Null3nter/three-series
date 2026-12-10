package com.yourname.essentials;

import com.yourname.threeseries.api.ThreeSeriesAPI;
import org.bukkit.Bukkit;
import org.bukkit.plugin.java.JavaPlugin;

public final class EssentialsPlugin extends JavaPlugin {

    private static EssentialsPlugin instance;
    private ThreeSeriesAPI core;
    private HomeManager homes;
    private WarpManager warps;
    private TeleportService teleport;
    private TpaManager tpa;

    @Override
    public void onEnable() {
        instance = this;
        core = Bukkit.getServicesManager().load(ThreeSeriesAPI.class);
        if (core == null) { Bukkit.getPluginManager().disablePlugin(this); return; }
        saveDefaultConfig();
        this.homes = new HomeManager(this, core);
        this.warps = new WarpManager(this);
        this.teleport = new TeleportService(this, core);
        this.tpa = new TpaManager(this, teleport);
        Bukkit.getPluginManager().registerEvents(homes, this);
        Bukkit.getPluginManager().registerEvents(tpa, this);
        getLogger().info("3Series-Essentials enabled.");
    }

    @Override public void onDisable() { instance = null; }
    public static EssentialsPlugin getInstance() { return instance; }
    public ThreeSeriesAPI getCore() { return core; }
    public HomeManager getHomes() { return homes; }
    public WarpManager getWarps() { return warps; }
    public TeleportService getTeleport() { return teleport; }
    public TpaManager getTpa() { return tpa; }
}
