package me.fishymc.plotslone.gui;

import me.fishymc.plotslone.PlotsLone;
import me.fishymc.plotslone.data.Plot;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.OfflinePlayer;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.player.AsyncPlayerChatEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.inventory.meta.SkullMeta;

import java.util.*;

public class MemberGUI implements Listener {
    private final PlotsLone plugin;
    private final Map<UUID, String> awaitingInput;

    public MemberGUI(PlotsLone plugin) {
        this.plugin = plugin;
        this.awaitingInput = new HashMap<>();
        Bukkit.getPluginManager().registerEvents(this, plugin);
    }

    public void openGUI(Player player, Plot plot) {
        String title = plugin.getMessageUtil().colorize(plugin.getConfig().getString("gui.title", "&6&lPlot Members"));
        Inventory gui = Bukkit.createInventory(null, 9, Component.text(title));

        int maxSlots = getMaxMemberSlots(player);
        Set<UUID> members = plot.getMembers();

        int slot = 0;
        for (UUID memberUUID : members) {
            if (slot >= maxSlots) break;

            OfflinePlayer member = Bukkit.getOfflinePlayer(memberUUID);
            ItemStack head = new ItemStack(Material.PLAYER_HEAD);
            SkullMeta meta = (SkullMeta) head.getItemMeta();
            meta.setOwningPlayer(member);
            meta.displayName(colorize("&a" + (member.getName() != null ? member.getName() : "Unknown")));

            List<Component> lore = new ArrayList<>();
            lore.add(colorize("&7Click to remove"));
            meta.lore(lore);

            head.setItemMeta(meta);
            gui.setItem(slot, head);
            slot++;
        }

        for (int i = slot; i < maxSlots; i++) {
            ItemStack addSlot = new ItemStack(Material.LIME_STAINED_GLASS_PANE);
            ItemMeta meta = addSlot.getItemMeta();
            meta.displayName(colorize(plugin.getConfig().getString("gui.empty-slot-name", "&a&lAdd Member")));
            addSlot.setItemMeta(meta);
            gui.setItem(i, addSlot);
        }

        for (int i = maxSlots; i < 9; i++) {
            ItemStack barrier = new ItemStack(Material.BARRIER);
            ItemMeta meta = barrier.getItemMeta();
            meta.displayName(colorize(plugin.getConfig().getString("gui.barrier-name", "&c&lLocked Slot")));

            List<Component> lore = new ArrayList<>();
            for (String loreLine : plugin.getConfig().getStringList("gui.barrier-lore")) {
                lore.add(colorize(loreLine));
            }
            meta.lore(lore);

            barrier.setItemMeta(meta);
            gui.setItem(i, barrier);
        }

        player.openInventory(gui);
    }

    @EventHandler
    public void onInventoryClick(InventoryClickEvent event) {
        if (!(event.getWhoClicked() instanceof Player)) return;
        Player player = (Player) event.getWhoClicked();

        String title = plugin.getMessageUtil().colorize(plugin.getConfig().getString("gui.title", "&6&lPlot Members"));
        if (!LegacyComponentSerializer.legacySection().serialize(event.getView().title()).equals(title)) return;

        event.setCancelled(true);

        if (event.getCurrentItem() == null) return;

        ItemStack clicked = event.getCurrentItem();

        Plot plot = null;
        for (Plot p : plugin.getPlotManager().getPlots()) {
            if (p.isOwner(player.getUniqueId())) {
                plot = p;
                break;
            }
        }

        if (plot == null) {
            player.closeInventory();
            plugin.getMessageUtil().error(player, "Could not find your plot!");
            return;
        }

        if (clicked.getType() == Material.PLAYER_HEAD) {
            SkullMeta meta = (SkullMeta) clicked.getItemMeta();
            if (meta.getOwningPlayer() != null) {
                UUID memberUUID = meta.getOwningPlayer().getUniqueId();
                plot.removeMember(memberUUID);
                plugin.getPlotManager().updateRegionMembers(plot);
                plugin.getMessageUtil().success(player, "Removed " + meta.getOwningPlayer().getName() + " from the plot!");
                player.closeInventory();
                openGUI(player, plot);
            }
        }
        else if (clicked.getType() == Material.LIME_STAINED_GLASS_PANE) {
            player.closeInventory();
            awaitingInput.put(player.getUniqueId(), plot.getPlotId());
            plugin.getMessageUtil().info(player, "Type the player name you want to add as a member:");
            plugin.getMessageUtil().info(player, "Type &ccancel &7to cancel.");
        }
        else if (clicked.getType() == Material.BARRIER) {
            player.closeInventory();
            plugin.getMessageUtil().error(player, "This member slot is locked!");
            plugin.getMessageUtil().info(player, "You need a higher permission to unlock more slots.");
            plugin.getMessageUtil().info(player, "Available permissions: plotslone.members.5, plotslone.members.6, etc.");
        }
    }

    @EventHandler
    public void onPlayerChat(AsyncPlayerChatEvent event) {
        Player player = event.getPlayer();

        if (!awaitingInput.containsKey(player.getUniqueId())) return;

        event.setCancelled(true);
        String plotId = awaitingInput.remove(player.getUniqueId());
        String input = event.getMessage();

        if (input.equalsIgnoreCase("cancel")) {
            plugin.getMessageUtil().info(player, "Cancelled member addition.");
            return;
        }

        Bukkit.getScheduler().runTask(plugin, () -> {
            Plot plot = plugin.getPlotManager().getPlot(plotId);
            if (plot == null) {
                plugin.getMessageUtil().error(player, "Plot not found!");
                return;
            }

            if (!plot.isOwner(player.getUniqueId())) {
                plugin.getMessageUtil().error(player, "You are no longer the owner of this plot!");
                return;
            }

            OfflinePlayer target = Bukkit.getOfflinePlayer(input);

            if (plot.isOwner(target.getUniqueId())) {
                plugin.getMessageUtil().error(player, "You cannot add yourself as a member!");
                return;
            }

            if (plot.isMember(target.getUniqueId())) {
                plugin.getMessageUtil().error(player, target.getName() + " is already a member!");
                return;
            }

            int maxSlots = getMaxMemberSlots(player);
            if (plot.getMembers().size() >= maxSlots) {
                plugin.getMessageUtil().error(player, "You have reached the maximum number of members! (" + maxSlots + " slots)");
                plugin.getMessageUtil().info(player, "Ask an admin for more member slot permissions.");
                return;
            }

            plot.addMember(target.getUniqueId());
            plugin.getPlotManager().updateRegionMembers(plot);
            plugin.getMessageUtil().success(player, "Added " + target.getName() + " as a member!");

            if (target.isOnline()) {
                plugin.getMessageUtil().success((Player) target,
                        "You have been added as a member to plot: " + plot.getPlotId());
            }
        });
    }
    private int getMaxMemberSlots(Player player) {
        if (player.hasPermission("plotslone.members.unlimited")) {
            return Integer.MAX_VALUE;
        }
        int[] possibleSlots = {20, 15, 10, 8, 7, 6, 5};
        for (int slots : possibleSlots) {
            if (player.hasPermission("plotslone.members." + slots)) {
                return slots;
            }
        }
        return plugin.getConfig().getInt("plot.default-member-slots", 4);
    }

    private Component colorize(String text) {
        return LegacyComponentSerializer.legacyAmpersand().deserialize(text);
    }
}