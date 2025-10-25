package me.fishymc.plotslone.listeners;

import me.fishymc.plotslone.PlotsLone;
import me.fishymc.plotslone.data.Plot;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.block.BlockPlaceEvent;
import org.bukkit.event.player.PlayerInteractEvent;

public class RegionProtectionListener implements Listener {
    private final PlotsLone plugin;

    public RegionProtectionListener(PlotsLone plugin) {
        this.plugin = plugin;
    }

    @EventHandler(priority = EventPriority.LOW)
    public void onBlockBreak(BlockBreakEvent event) {
        if (event.isCancelled()) return;

        Player player = event.getPlayer();
        if (player.hasPermission("plotslone.admin")) return;

        Plot plot = plugin.getPlotManager().getPlotAt(event.getBlock().getLocation());
        if (plot == null) return;

        if (!plot.hasAccess(player.getUniqueId())) {
            event.setCancelled(true);
            plugin.getMessageUtil().error(player, "You don't have permission to break blocks here!");
        }
    }

    @EventHandler(priority = EventPriority.LOW)
    public void onBlockPlace(BlockPlaceEvent event) {
        if (event.isCancelled()) return;

        Player player = event.getPlayer();
        if (player.hasPermission("plotslone.admin")) return;

        Plot plot = plugin.getPlotManager().getPlotAt(event.getBlock().getLocation());
        if (plot == null) return;

        if (!plot.hasAccess(player.getUniqueId())) {
            event.setCancelled(true);
            plugin.getMessageUtil().error(player, "You don't have permission to place blocks here!");
        }
    }

    @EventHandler(priority = EventPriority.LOW)
    public void onPlayerInteract(PlayerInteractEvent event) {
        if (event.isCancelled()) return;
        if (event.getClickedBlock() == null) return;

        Player player = event.getPlayer();
        if (player.hasPermission("plotslone.admin")) return;

        Plot plot = plugin.getPlotManager().getPlotAt(event.getClickedBlock().getLocation());
        if (plot == null) return;

        if (!plot.hasAccess(player.getUniqueId())) {
            event.setCancelled(true);
        }
    }
}