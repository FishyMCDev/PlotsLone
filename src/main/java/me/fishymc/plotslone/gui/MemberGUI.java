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
    private final Map<UUID, String> openGUIs;

    public MemberGUI(PlotsLone plugin) {
        this.plugin = plugin;
        this.awaitingInput = new HashMap<>();
        this.openGUIs = new HashMap<>();
        Bukkit.getPluginManager().registerEvents(this, plugin);
    }

    public void openGUI(Player player, Plot plot) {
        String title = plugin.getMessageUtil().colorize(plugin.getConfig().getString("gui.title", "&6&lPlot Members"));
        Inventory gui = Bukkit.createInventory(null, 27, Component.text(title));

        openGUIs.put(player.getUniqueId(), plot.getPlotId());

        int maxSlots = getMaxMemberSlots(player);
        Set<UUID> members = plot.getMembers();
        String maxSlotsDisplay = formatMaxSlots(maxSlots);

        int slot = 0;
        for (UUID memberUUID : members) {
            if (slot >= 18) break;

            OfflinePlayer member = Bukkit.getOfflinePlayer(memberUUID);
            ItemStack head = new ItemStack(Material.PLAYER_HEAD);
            SkullMeta meta = (SkullMeta) head.getItemMeta();
            meta.setOwningPlayer(member);
            meta.displayName(colorize("&a" + (member.getName() != null ? member.getName() : "Unknown")));

            List<Component> lore = new ArrayList<>();
            lore.add(colorize("&7Member of this plot"));
            lore.add(colorize(""));
            lore.add(colorize("&eLeft-click to remove"));
            meta.lore(lore);

            head.setItemMeta(meta);
            gui.setItem(slot, head);
            slot++;
        }

        for (int i = slot; i < 18 && i < maxSlots; i++) {
            ItemStack addSlot = new ItemStack(Material.LIME_STAINED_GLASS_PANE);
            ItemMeta meta = addSlot.getItemMeta();
            meta.displayName(colorize(plugin.getConfig().getString("gui.empty-slot-name", "&a&lAdd Member")));

            List<Component> lore = new ArrayList<>();
            lore.add(colorize("&7Click to add a member"));
            meta.lore(lore);

            addSlot.setItemMeta(meta);
            gui.setItem(i, addSlot);
        }

        for (int i = Math.min(18, maxSlots); i < 18; i++) {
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

        ItemStack infoItem = new ItemStack(Material.WRITABLE_BOOK);
        ItemMeta infoMeta = infoItem.getItemMeta();
        infoMeta.displayName(colorize("&e&lPlot Information"));

        List<Component> infoLore = new ArrayList<>();
        infoLore.add(colorize("&7Plot ID: &6" + plot.getPlotId()));
        infoLore.add(colorize("&7Members: &a" + members.size() + "&7/&a" + maxSlotsDisplay));
        infoLore.add(colorize(""));
        infoLore.add(colorize("&7You can add up to &a" + maxSlotsDisplay + " &7members"));
        infoMeta.lore(infoLore);

        infoItem.setItemMeta(infoMeta);
        gui.setItem(22, infoItem);

        ItemStack closeItem = new ItemStack(Material.OAK_DOOR);
        ItemMeta closeMeta = closeItem.getItemMeta();
        closeMeta.displayName(colorize("&c&lClose Menu"));
        closeItem.setItemMeta(closeMeta);
        gui.setItem(26, closeItem);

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

        String plotId = openGUIs.get(player.getUniqueId());
        if (plotId == null) {
            player.closeInventory();
            plugin.getMessageUtil().error(player, "Could not find plot information!");
            return;
        }

        Plot plot = plugin.getPlotManager().getPlot(plotId);
        if (plot == null) {
            player.closeInventory();
            openGUIs.remove(player.getUniqueId());
            plugin.getMessageUtil().error(player, "Plot not found!");
            return;
        }

        if (!plot.isOwner(player.getUniqueId())) {
            player.closeInventory();
            openGUIs.remove(player.getUniqueId());
            plugin.getMessageUtil().error(player, "You are no longer the owner of this plot!");
            return;
        }

        ItemStack clicked = event.getCurrentItem();

        if (clicked.getType() == Material.PLAYER_HEAD) {
            SkullMeta meta = (SkullMeta) clicked.getItemMeta();
            if (meta.getOwningPlayer() != null) {
                UUID memberUUID = meta.getOwningPlayer().getUniqueId();
                plot.removeMember(memberUUID);
                plugin.getPlotManager().updateRegionMembers(plot);
                plugin.getDataManager().saveData();
                plugin.getMessageUtil().success(player, "Removed " + meta.getOwningPlayer().getName() + " from the plot!");

                if (Bukkit.getPlayer(memberUUID) != null && Bukkit.getPlayer(memberUUID).isOnline()) {
                    plugin.getMessageUtil().warning(Bukkit.getPlayer(memberUUID),
                            "You have been removed from plot &6" + plotId);
                }

                player.closeInventory();
                Bukkit.getScheduler().runTaskLater(plugin, () -> openGUI(player, plot), 1L);
            }
        }
        else if (clicked.getType() == Material.LIME_STAINED_GLASS_PANE) {
            awaitingInput.put(player.getUniqueId(), plot.getPlotId());
            player.closeInventory();
            openGUIs.remove(player.getUniqueId());

            Bukkit.getScheduler().runTaskLater(plugin, () -> {
                plugin.getMessageUtil().info(player, "Type the player name you want to add as a member:");
                plugin.getMessageUtil().info(player, "Type &ccancel &7to cancel.");
            }, 5L);
        }
        else if (clicked.getType() == Material.BARRIER) {
            player.closeInventory();
            openGUIs.remove(player.getUniqueId());
            plugin.getMessageUtil().error(player, "This member slot is locked!");
            plugin.getMessageUtil().info(player, "You need a higher permission to unlock more slots.");
            plugin.getMessageUtil().info(player, "Available permissions: plotslone.members.5, plotslone.members.6, etc.");
        }
        else if (clicked.getType() == Material.WRITABLE_BOOK) {
            player.closeInventory();
            openGUIs.remove(player.getUniqueId());
            Bukkit.getScheduler().runTask(plugin, () -> {
                player.performCommand("pl info " + plotId);
            });
        }
        else if (clicked.getType() == Material.OAK_DOOR) {
            player.closeInventory();
            openGUIs.remove(player.getUniqueId());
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
            Bukkit.getScheduler().runTask(plugin, () -> {
                plugin.getMessageUtil().info(player, "Cancelled member addition.");
                Plot plot = plugin.getPlotManager().getPlot(plotId);
                if (plot != null && plot.isOwner(player.getUniqueId())) {
                    openGUI(player, plot);
                }
            });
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

            OfflinePlayer target = findPlayer(input);

            if (!target.hasPlayedBefore() && !target.isOnline()) {
                plugin.getMessageUtil().error(player, "Player &6" + input + " &chas never joined the server!");
                return;
            }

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
                plugin.getMessageUtil().error(player, "You have reached the maximum number of members! (" + formatMaxSlots(maxSlots) + " slots)");
                plugin.getMessageUtil().info(player, "Ask an admin for more member slot permissions.");
                return;
            }

            plot.addMember(target.getUniqueId());
            plugin.getPlotManager().updateRegionMembers(plot);
            plugin.getDataManager().saveData();
            plugin.getMessageUtil().success(player, "Added " + target.getName() + " as a member!");

            if (target.isOnline()) {
                plugin.getMessageUtil().success((Player) target,
                        "You have been added as a member to plot: &6" + plot.getPlotId());
            }
        });
    }

    private int getMaxMemberSlots(Player player) {
        if (player.hasPermission("plotslone.members.unlimited")) {
            return 1000;
        }
        int[] possibleSlots = {20, 15, 10, 8, 7, 6, 5};
        for (int slots : possibleSlots) {
            if (player.hasPermission("plotslone.members." + slots)) {
                return slots;
            }
        }
        return plugin.getConfig().getInt("plot.default-member-slots", 4);
    }

    private String formatMaxSlots(int maxSlots) {
        return maxSlots >= 1000 ? "Unlimited" : String.valueOf(maxSlots);
    }

    private OfflinePlayer findPlayer(String input) {
        // First, try to find online players with exact name match
        for (Player onlinePlayer : Bukkit.getOnlinePlayers()) {
            if (onlinePlayer.getName().equalsIgnoreCase(input)) {
                return onlinePlayer;
            }
        }

        // Try partial name match from online players
        for (Player onlinePlayer : Bukkit.getOnlinePlayers()) {
            if (onlinePlayer.getName().toLowerCase().contains(input.toLowerCase())) {
                return onlinePlayer;
            }
        }

        // Try to parse as UUID
        try {
            UUID uuid = UUID.fromString(input);
            return Bukkit.getOfflinePlayer(uuid);
        } catch (IllegalArgumentException ignored) {
        }

        // Last resort: try to get offline player by name
        OfflinePlayer offlinePlayer = Bukkit.getOfflinePlayer(input);
        if (offlinePlayer != null && offlinePlayer.hasPlayedBefore()) {
            return offlinePlayer;
        }

        // Return null if player not found
        return Bukkit.getOfflinePlayer(input);
    }

    private Component colorize(String text) {
        return LegacyComponentSerializer.legacyAmpersand().deserialize(text);
    }
}
