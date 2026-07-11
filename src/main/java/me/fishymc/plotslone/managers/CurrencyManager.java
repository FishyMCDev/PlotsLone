package me.fishymc.plotslone.managers;

import me.fishymc.plotslone.PlotsLone;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class CurrencyManager {
    private final PlotsLone plugin;
    private final Map<UUID, ItemStack> adminCurrencies;

    public CurrencyManager(PlotsLone plugin) {
        this.plugin = plugin;
        this.adminCurrencies = new HashMap<>();
    }

    public void setCurrency(UUID adminUUID, ItemStack currency) {
        adminCurrencies.put(adminUUID, currency.clone());
    }

    public ItemStack getCurrency(UUID adminUUID) {
        return adminCurrencies.get(adminUUID);
    }

    public boolean hasCurrency(UUID adminUUID) {
        return adminCurrencies.containsKey(adminUUID);
    }

    public boolean hasEnoughCurrency(Player player, ItemStack currency, double amount) {
        if (currency == null) return false;

        boolean matchExact = plugin.getConfig().getBoolean("currency.match-exact", false);
        int amountPerPurchase = plugin.getConfig().getInt("currency.amount-per-purchase", 1);
        int totalNeeded = (int) Math.ceil(amount * amountPerPurchase);

        int count = 0;
        for (ItemStack item : player.getInventory().getContents()) {
            if (item == null) continue;

            if (matchExact) {
                if (item.isSimilar(currency)) {
                    count += item.getAmount();
                }
            } else {
                if (item.getType() == currency.getType()) {
                    count += item.getAmount();
                }
            }

            if (count >= totalNeeded) return true;
        }

        return false;
    }

    public boolean removeCurrency(Player player, ItemStack currency, double amount) {
        if (!hasEnoughCurrency(player, currency, amount)) return false;

        boolean matchExact = plugin.getConfig().getBoolean("currency.match-exact", false);
        int amountPerPurchase = plugin.getConfig().getInt("currency.amount-per-purchase", 1);
        int totalNeeded = (int) Math.ceil(amount * amountPerPurchase);

        int remaining = totalNeeded;

        for (int i = 0; i < player.getInventory().getSize(); i++) {
            ItemStack item = player.getInventory().getItem(i);
            if (item == null) continue;

            boolean matches = matchExact ? item.isSimilar(currency) : item.getType() == currency.getType();

            if (matches) {
                int itemAmount = item.getAmount();

                if (itemAmount <= remaining) {
                    player.getInventory().setItem(i, null);
                    remaining -= itemAmount;
                } else {
                    item.setAmount(itemAmount - remaining);
                    remaining = 0;
                }

                if (remaining == 0) break;
            }
        }

        player.updateInventory();
        return true;
    }

    public void giveRefund(Player player, ItemStack currency, double amount) {
        if (currency == null || amount <= 0) return;

        int amountPerPurchase = plugin.getConfig().getInt("currency.amount-per-purchase", 1);
        int totalAmount = (int) Math.ceil(amount * amountPerPurchase);

        if (totalAmount <= 0) return;

        ItemStack refundItem = currency.clone();

        while (totalAmount > 0) {
            int stackSize = Math.min(totalAmount, refundItem.getMaxStackSize());
            refundItem.setAmount(stackSize);

            HashMap<Integer, ItemStack> leftover = player.getInventory().addItem(refundItem);

            if (!leftover.isEmpty()) {
                for (ItemStack item : leftover.values()) {
                    player.getWorld().dropItemNaturally(player.getLocation(), item);
                }
            }

            totalAmount -= stackSize;
        }

        player.updateInventory();
    }

    public String getCurrencyName(ItemStack currency) {
        if (currency == null) return "Unknown";

        if (currency.hasItemMeta() && currency.getItemMeta().hasDisplayName()) {
            return currency.getItemMeta().getDisplayName();
        }

        return formatMaterialName(currency.getType().name());
    }


    private String formatMaterialName(String material) {
        String[] parts = material.toLowerCase().split("_");
        StringBuilder formatted = new StringBuilder();

        for (String part : parts) {
            if (formatted.length() > 0) formatted.append(" ");
            formatted.append(Character.toUpperCase(part.charAt(0))).append(part.substring(1));
        }

        return formatted.toString();
    }

    public void clearCurrency(UUID adminUUID) {
        adminCurrencies.remove(adminUUID);
    }

    public Map<UUID, ItemStack> getAllCurrencies() {
        return new HashMap<>(adminCurrencies);
    }

    public void loadCurrencies(Map<UUID, ItemStack> currencies) {
        adminCurrencies.clear();
        adminCurrencies.putAll(currencies);
    }
}
