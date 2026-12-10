package com.yourname.economy;

import com.yourname.threeseries.api.ThreeSeriesAPI;
import org.bukkit.Bukkit;
import org.bukkit.plugin.Plugin;
import org.bukkit.plugin.ServicePriority;
import org.bukkit.plugin.java.JavaPlugin;

public final class EconomyPlugin extends JavaPlugin {

    private static EconomyPlugin instance;
    private ThreeSeriesAPI core;
    private EconomyManager economy;
    private VaultEconomyImpl vaultEco;

    @Override
    public void onEnable() {
        instance = this;
        core = Bukkit.getServicesManager().load(ThreeSeriesAPI.class);
        if (core == null) { Bukkit.getPluginManager().disablePlugin(this); return; }
        saveDefaultConfig();

        this.economy = new EconomyManager(this, core);
        core.registerPlayerDataExtension(economy.extension());

        Plugin vault = Bukkit.getPluginManager().getPlugin("Vault");
        if (vault != null && vault.isEnabled()) {
            this.vaultEco = new VaultEconomyImpl(this, economy);
            Bukkit.getServicesManager().register(net.milkbowl.vault.economy.Economy.class, vaultEco, this, ServicePriority.Normal);
            getLogger().info("Vault economy hook registered.");
        } else {
            getLogger().info("Vault not found — economy still works via ThreeSeries API.");
        }

        getLogger().info("3Series-Economy enabled.");
    }

    @Override public void onDisable() {
        Bukkit.getServicesManager().unregisterAll(this);
        instance = null;
    }

    public static EconomyPlugin getInstance() { return instance; }
    public ThreeSeriesAPI getCore() { return core; }
    public EconomyManager getEconomy() { return economy; }
}
