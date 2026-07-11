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

    @EventHandler(priority = EventPriority.HIGHEST)
    public void onBlockBreak(BlockBreakEvent event) {
        Player player = event.getPlayer();
        if (player.hasPermission("plotslone.admin")) return;

        Plot plot = plugin.getPlotManager().getPlotAt(event.getBlock().getLocation());
        if (plot == null) return;
        if (!plot.isOwned()) return;
        if (plot.isOwner(player.getUniqueId()) || plot.isMember(player.getUniqueId())) {
            return;
        }

        event.setCancelled(true);
        plugin.getMessageUtil().error(player, "You don't have permission to break blocks here!");
    }

    @EventHandler(priority = EventPriority.HIGHEST)
    public void onBlockPlace(BlockPlaceEvent event) {
        Player player = event.getPlayer();
        if (player.hasPermission("plotslone.admin")) return;

        Plot plot = plugin.getPlotManager().getPlotAt(event.getBlock().getLocation());
        if (plot == null) return;
        if (!plot.isOwned()) return;
        if (plot.isOwner(player.getUniqueId()) || plot.isMember(player.getUniqueId())) {
            return;
        }

        event.setCancelled(true);
        plugin.getMessageUtil().error(player, "You don't have permission to place blocks here!");
    }

    @EventHandler(priority = EventPriority.HIGHEST)
    public void onPlayerInteract(PlayerInteractEvent event) {
        if (event.getClickedBlock() == null) return;

        Player player = event.getPlayer();
        if (player.hasPermission("plotslone.admin")) return;

        Plot plot = plugin.getPlotManager().getPlotAt(event.getClickedBlock().getLocation());
        if (plot == null) return;
        if (!plot.isOwned()) return;
        if (plot.isOwner(player.getUniqueId()) || plot.isMember(player.getUniqueId())) {
            return;
        }

        event.setCancelled(true);
    }
}
