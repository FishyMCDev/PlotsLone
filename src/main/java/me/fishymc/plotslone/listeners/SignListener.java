package me.fishymc.plotslone.listeners;

import me.fishymc.plotslone.PlotsLone;
import me.fishymc.plotslone.data.Plot;
import me.fishymc.plotslone.tasks.SignUpdateTask;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.block.Block;
import org.bukkit.block.Sign;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.block.BlockPlaceEvent;
import org.bukkit.event.block.SignChangeEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataType;

public class SignListener implements Listener {
    private final PlotsLone plugin;
    private final NamespacedKey plotSignKey;

    public SignListener(PlotsLone plugin) {
        this.plugin = plugin;
        this.plotSignKey = new NamespacedKey(plugin, "plot-sign");
    }

    @EventHandler
    public void onSignPlace(BlockPlaceEvent event) {
        Player player = event.getPlayer();
        ItemStack item = event.getItemInHand();

        if (!isPlotSign(item)) return;
        if (!player.hasPermission("plotslone.command.sign") && !player.hasPermission("plotslone.admin")) {
            plugin.getMessageUtil().error(player, "You don't have permission to place plot signs!");
            event.setCancelled(true);
            return;
        }

        String plotId = getPlotId(item);
        if (plotId == null) {
            plotId = plugin.getSelectionManager().getSelectedPlot(player);
            if (plotId == null) {
                plugin.getMessageUtil().error(player, "You must select a plot first using /pl select <plotid>");
                event.setCancelled(true);
                return;
            }
        }

        Plot plot = plugin.getPlotManager().getPlot(plotId);
        if (plot == null) {
            plugin.getMessageUtil().error(player, "Plot not found!");
            event.setCancelled(true);
            return;
        }

        Block block = event.getBlockPlaced();
        plugin.getServer().getScheduler().runTask(plugin, () -> {
            if (block.getState() instanceof Sign) {
                Sign sign = (Sign) block.getState();
                plot.addSign(sign.getLocation());
                SignUpdateTask task = new SignUpdateTask(plugin);
                task.updateSign(sign, plot);
                sign.setWaxed(true);
                sign.update(true, false);
                plugin.getDataManager().saveData();

                plugin.getMessageUtil().success(player, "Plot sign placed for plot: " + plot.getPlotId());
            }
        });
    }

    @EventHandler(priority = EventPriority.HIGHEST)
    public void onSignEdit(SignChangeEvent event) {
        Block block = event.getBlock();

        if (!(block.getState() instanceof Sign)) return;

        for (Plot plot : plugin.getPlotManager().getPlots()) {
            if (plot.getSignLocations().contains(block.getLocation())) {
                event.setCancelled(true);
                plugin.getServer().getScheduler().runTask(plugin, () -> {
                    if (block.getState() instanceof Sign) {
                        Sign sign = (Sign) block.getState();
                        SignUpdateTask task = new SignUpdateTask(plugin);
                        task.updateSign(sign, plot);
                    }
                });

                return;
            }
        }
    }

    @EventHandler
    public void onSignInteract(PlayerInteractEvent event) {
        if (event.getAction() != Action.RIGHT_CLICK_BLOCK) return;
        if (event.getClickedBlock() == null) return;
        if (!(event.getClickedBlock().getState() instanceof Sign)) return;

        Sign sign = (Sign) event.getClickedBlock().getState();
        Player player = event.getPlayer();

        for (Plot plot : plugin.getPlotManager().getPlots()) {
            if (plot.getSignLocations().contains(sign.getLocation())) {
                event.setCancelled(true);
                plugin.getMessageUtil().info(player, "Use /pl buy " + plot.getPlotId() + " to purchase this plot!");
                return;
            }
        }
    }

    @EventHandler
    public void onSignBreak(BlockBreakEvent event) {
        if (!(event.getBlock().getState() instanceof Sign)) return;

        Sign sign = (Sign) event.getBlock().getState();

        for (Plot plot : plugin.getPlotManager().getPlots()) {
            if (plot.getSignLocations().contains(sign.getLocation())) {
                if (!event.getPlayer().hasPermission("plotslone.admin")) {
                    event.setCancelled(true);
                    plugin.getMessageUtil().error(event.getPlayer(), "Only admins can break plot signs!");
                    return;
                }

                plot.removeSign(sign.getLocation());
                plugin.getDataManager().saveData();
                plugin.getMessageUtil().info(event.getPlayer(), "Removed plot sign for: " + plot.getPlotId());
                break;
            }
        }
    }

    private boolean isPlotSign(ItemStack item) {
        if (item == null) return false;

        String materialName = item.getType().name();
        if (!materialName.contains("SIGN") || materialName.contains("HANGING")) return false;

        if (!item.hasItemMeta()) return false;

        ItemMeta meta = item.getItemMeta();
        if (!meta.hasDisplayName()) return false;

        String displayName = meta.getDisplayName();
        return displayName.contains("PlotsLone");
    }

    private String getPlotId(ItemStack item) {
        if (item == null || !item.hasItemMeta()) return null;
        return item.getItemMeta().getPersistentDataContainer().get(plotSignKey, PersistentDataType.STRING);
    }
}
