package me.fishymc.plotslone.managers;
import net.milkbowl.vault.economy.Economy;
import org.bukkit.Bukkit;
import org.bukkit.OfflinePlayer;
import org.bukkit.plugin.RegisteredServiceProvider;
public class VaultIntegration {
    private Economy economy = null;
    private boolean enabled = false;
    public VaultIntegration() {
        this.enabled = setupEconomy();
    }
    public boolean setupEconomy() {
        if (Bukkit.getPluginManager().getPlugin("Vault") == null) {
            return false;
        }
        RegisteredServiceProvider<Economy> rsp = Bukkit.getServicesManager().getRegistration(Economy.class);
        if (rsp == null) {
            return false;
        }
        economy = rsp.getProvider();
        return economy != null;
    }
    public void recheckVault() {
        this.enabled = setupEconomy();
    }
    public boolean isEnabled() {
        return enabled && economy != null;
    }
    public boolean hasBalance(OfflinePlayer player, double amount) {
        if (!isEnabled()) return false;
        return economy.has(player, amount);
    }
    public void withdrawBalance(OfflinePlayer player, double amount) {
        if (isEnabled()) {
            economy.withdrawPlayer(player, amount);
        }
    }
    public void depositBalance(OfflinePlayer player, double amount) {
        if (isEnabled()) {
            economy.depositPlayer(player, amount);
        }
    }
    public String getCurrencyName(int amount) {
        if (!isEnabled()) return "Money";
        return amount == 1 ? economy.currencyNameSingular() : economy.currencyNamePlural();
    }
    public String formatBalance(double amount) {
        if (!isEnabled()) return String.valueOf((int) amount);
        return economy.format(amount);
    }
    public double getBalance(OfflinePlayer player) {
        if (!isEnabled()) return 0;
        return economy.getBalance(player);
    }
}