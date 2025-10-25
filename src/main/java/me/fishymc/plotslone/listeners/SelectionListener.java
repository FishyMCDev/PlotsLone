package me.fishymc.plotslone.listeners;

import me.fishymc.plotslone.PlotsLone;
import me.fishymc.plotslone.managers.SelectionManager;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.ItemStack;

public class SelectionListener implements Listener {
    private final PlotsLone plugin;

    public SelectionListener(PlotsLone plugin) {
        this.plugin = plugin;
    }

    @EventHandler
    public void onPlayerInteract(PlayerInteractEvent event) {
        Player player = event.getPlayer();
        ItemStack item = player.getInventory().getItemInMainHand();

        if (item == null || item.getType() == Material.AIR) return;

        Material wandMaterial = Material.valueOf(plugin.getConfig().getString("wand.material", "STICK"));
        if (item.getType() != wandMaterial) return;

        if (!item.hasItemMeta() || !item.getItemMeta().hasDisplayName()) return;

        String wandName = plugin.getMessageUtil().colorize(plugin.getConfig().getString("wand.name", "&6&lPlotsLone Selection Wand"));
        if (!item.getItemMeta().getDisplayName().equals(wandName)) return;
        if (!player.hasPermission("plotslone.admin")) {
            plugin.getMessageUtil().error(player, "You don't have permission to use the selection wand!");
            return;
        }

        if (event.getClickedBlock() == null) return;

        event.setCancelled(true);

        SelectionManager selectionManager = plugin.getSelectionManager();

        if (event.getAction() == Action.LEFT_CLICK_BLOCK) {
            selectionManager.setPos1(player, event.getClickedBlock().getLocation());
            plugin.getMessageUtil().success(player, "Position 1 set to: " +
                    formatLocation(event.getClickedBlock().getLocation()));

            if (selectionManager.hasCompleteSelection(player)) {
                SelectionManager.Selection selection = selectionManager.getSelection(player);
                plugin.getMessageUtil().info(player, "Selection volume: " +
                        selection.getVolume() + " blocks");
            }

        } else if (event.getAction() == Action.RIGHT_CLICK_BLOCK) {
            selectionManager.setPos2(player, event.getClickedBlock().getLocation());
            plugin.getMessageUtil().success(player, "Position 2 set to: " +
                    formatLocation(event.getClickedBlock().getLocation()));

            if (selectionManager.hasCompleteSelection(player)) {
                SelectionManager.Selection selection = selectionManager.getSelection(player);
                plugin.getMessageUtil().info(player, "Selection volume: " +
                        selection.getVolume() + " blocks");
            }
        }
    }

    private String formatLocation(org.bukkit.Location loc) {
        return "(" + loc.getBlockX() + ", " + loc.getBlockY() + ", " + loc.getBlockZ() + ")";
    }
}