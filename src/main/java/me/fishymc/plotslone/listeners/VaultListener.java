package me.fishymc.plotslone.listeners;

import me.fishymc.plotslone.PlotsLone;
import net.milkbowl.vault.economy.Economy;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.server.ServiceRegisterEvent;

public class VaultListener implements Listener {
    private final PlotsLone plugin;

    public VaultListener(PlotsLone plugin) {
        this.plugin = plugin;
    }

    @EventHandler
    public void onServiceRegister(ServiceRegisterEvent event) {
        if (event.getProvider().getService() != Economy.class) {
            return;
        }
        if (plugin.getVaultIntegration() != null) {
            boolean wasDisabled = !plugin.getVaultIntegration().isEnabled();
            plugin.getVaultIntegration().recheckVault();
            if (wasDisabled && plugin.getVaultIntegration().isEnabled()) {
                plugin.getLogger().info("=============================================");
                plugin.getLogger().info("✔ Vault economy provider detected late and hooked!");
                plugin.getLogger().info("=============================================");
            }
        }
    }
}