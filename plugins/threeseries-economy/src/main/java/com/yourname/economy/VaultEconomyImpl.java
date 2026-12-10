package com.yourname.economy;

import net.milkbowl.vault.economy.AbstractEconomy;
import net.milkbowl.vault.economy.EconomyResponse;
import org.bukkit.Bukkit;
import org.bukkit.OfflinePlayer;
import org.jetbrains.annotations.NotNull;

import java.util.List;

/** Vault bridge: delegates to the core-backed EconomyManager. */
public class VaultEconomyImpl extends AbstractEconomy {

    private final EconomyPlugin plugin;
    private final EconomyManager eco;

    public VaultEconomyImpl(EconomyPlugin plugin, EconomyManager eco) {
        this.plugin = plugin;
        this.eco = eco;
    }

    @Override public boolean isEnabled() { return plugin.isEnabled(); }
    @Override public @NotNull String getName() { return "ThreeSeries-Economy"; }
    @Override public boolean hasBankSupport() { return false; }
    @Override public int fractionalDigits() { return 2; }
    @Override public @NotNull String format(double amount) { return String.format("%.2f %s", amount, currencyNamePlural()); }
    @Override public @NotNull String currencyNamePlural() { return plugin.getConfig().getString("economy.currency-plural", "coins"); }
    @Override public @NotNull String currencyNameSingular() { return plugin.getConfig().getString("economy.currency-singular", "coin"); }

    // ─── OfflinePlayer variants ───────────────────────────────────────

    @Override public boolean hasAccount(OfflinePlayer p) { return true; }
    @Override public boolean hasAccount(OfflinePlayer p, String w) { return true; }
    @Override public boolean createPlayerAccount(OfflinePlayer p) { return true; }
    @Override public boolean createPlayerAccount(OfflinePlayer p, String w) { return true; }

    @Override public double getBalance(OfflinePlayer p) { return eco.getBalance(p.getUniqueId()); }
    @Override public double getBalance(OfflinePlayer p, String w) { return getBalance(p); }

    @Override public boolean has(OfflinePlayer p, double amount) { return eco.has(p.getUniqueId(), amount); }
    @Override public boolean has(OfflinePlayer p, String w, double amount) { return has(p, amount); }

    @Override
    public EconomyResponse withdrawPlayer(OfflinePlayer p, double amount) {
        if (!eco.has(p.getUniqueId(), amount)) return new EconomyResponse(0, 0, EconomyResponse.ResponseType.FAILURE, "Insufficient funds");
        eco.withdraw(p.getUniqueId(), amount);
        return new EconomyResponse(amount, eco.getBalance(p.getUniqueId()), EconomyResponse.ResponseType.SUCCESS, "");
    }
    @Override public EconomyResponse withdrawPlayer(OfflinePlayer p, String w, double amount) { return withdrawPlayer(p, amount); }

    @Override
    public EconomyResponse depositPlayer(OfflinePlayer p, double amount) {
        eco.deposit(p.getUniqueId(), amount);
        return new EconomyResponse(amount, eco.getBalance(p.getUniqueId()), EconomyResponse.ResponseType.SUCCESS, "");
    }
    @Override public EconomyResponse depositPlayer(OfflinePlayer p, String w, double amount) { return depositPlayer(p, amount); }

    @Override public EconomyResponse createBank(String n, OfflinePlayer p) { return new EconomyResponse(0, 0, EconomyResponse.ResponseType.NOT_IMPLEMENTED, ""); }
    @Override public EconomyResponse deleteBank(String n) { return new EconomyResponse(0, 0, EconomyResponse.ResponseType.NOT_IMPLEMENTED, ""); }
    @Override public EconomyResponse bankBalance(String n) { return new EconomyResponse(0, 0, EconomyResponse.ResponseType.NOT_IMPLEMENTED, ""); }
    @Override public EconomyResponse bankHas(String n, double a) { return new EconomyResponse(0, 0, EconomyResponse.ResponseType.NOT_IMPLEMENTED, ""); }
    @Override public EconomyResponse bankWithdraw(String n, double a) { return new EconomyResponse(0, 0, EconomyResponse.ResponseType.NOT_IMPLEMENTED, ""); }
    @Override public EconomyResponse bankDeposit(String n, double a) { return new EconomyResponse(0, 0, EconomyResponse.ResponseType.NOT_IMPLEMENTED, ""); }
    @Override public EconomyResponse isBankOwner(String n, OfflinePlayer p) { return new EconomyResponse(0, 0, EconomyResponse.ResponseType.NOT_IMPLEMENTED, ""); }
    @Override public EconomyResponse isBankMember(String n, OfflinePlayer p) { return new EconomyResponse(0, 0, EconomyResponse.ResponseType.NOT_IMPLEMENTED, ""); }
    @Override public List<String> getBanks() { return List.of(); }

    // ─── String playerName variants (required by Vault Economy interface) ───

    @Override public boolean hasAccount(String playerName) { return true; }
    @Override public boolean hasAccount(String playerName, String worldName) { return true; }
    @Override public boolean createPlayerAccount(String playerName) { return true; }
    @Override public boolean createPlayerAccount(String playerName, String worldName) { return true; }

    @Override public double getBalance(String playerName) { return getBalance(resolvePlayer(playerName)); }
    @Override public double getBalance(String playerName, String worldName) { return getBalance(playerName); }

    @Override public boolean has(String playerName, double amount) { return has(resolvePlayer(playerName), amount); }
    @Override public boolean has(String playerName, String worldName, double amount) { return has(playerName, amount); }

    @Override public EconomyResponse withdrawPlayer(String playerName, double amount) { return withdrawPlayer(resolvePlayer(playerName), amount); }
    @Override public EconomyResponse withdrawPlayer(String playerName, String worldName, double amount) { return withdrawPlayer(playerName, amount); }

    @Override public EconomyResponse depositPlayer(String playerName, double amount) { return depositPlayer(resolvePlayer(playerName), amount); }
    @Override public EconomyResponse depositPlayer(String playerName, String worldName, double amount) { return depositPlayer(playerName, amount); }

    // ─── String playerName bank variants (required by Vault Economy interface) ───

    @Override public EconomyResponse createBank(String bankName, String playerName) { return createBank(bankName, resolvePlayer(playerName)); }
    @Override public EconomyResponse isBankOwner(String bankName, String playerName) { return isBankOwner(bankName, resolvePlayer(playerName)); }
    @Override public EconomyResponse isBankMember(String bankName, String playerName) { return isBankMember(bankName, resolvePlayer(playerName)); }

    private OfflinePlayer resolvePlayer(String name) { return Bukkit.getOfflinePlayer(name); }
}
