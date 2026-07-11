package me.fishymc.plotslone.managers;
import com.sk89q.worldedit.bukkit.BukkitAdapter;
import com.sk89q.worldguard.WorldGuard;
import com.sk89q.worldguard.protection.managers.RegionManager;
import com.sk89q.worldguard.protection.regions.ProtectedCuboidRegion;
import com.sk89q.worldguard.protection.regions.RegionContainer;
import com.sk89q.worldedit.math.BlockVector3;
import com.sk89q.worldguard.protection.flags.Flags;
import com.sk89q.worldguard.protection.flags.StateFlag;
import me.fishymc.plotslone.PlotsLone;
import me.fishymc.plotslone.data.Plot;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.World;
import java.util.*;
import java.util.*;


public class PlotManager {
    private final PlotsLone plugin;
    private final Map<String, Plot> plots;

    public PlotManager(PlotsLone plugin) {
        this.plugin = plugin;
        this.plots = new HashMap<>();
    }

    public boolean createPlot(String plotId, World world, Location pos1, Location pos2, String creatorUUID) {
        if (plots.containsKey(plotId.toLowerCase())) {
            return false;
        }
        int minY = Math.min(pos1.getBlockY(), pos2.getBlockY());
        int maxY = world.getMaxHeight() - 1;
        int minX = Math.min(pos1.getBlockX(), pos2.getBlockX());
        int minZ = Math.min(pos1.getBlockZ(), pos2.getBlockZ());
        int maxX = Math.max(pos1.getBlockX(), pos2.getBlockX());
        int maxZ = Math.max(pos1.getBlockZ(), pos2.getBlockZ());

        removeStalePlotRegion(plotId, world);

        if (hasOverlappingRegion(world, minX, minZ, maxX, maxZ, minY, maxY)) {
            return false;
        }
        if (!createWorldGuardRegion(plotId, world, minX, minZ, maxX, maxZ, minY, maxY)) {
            return false;
        }

        Plot plot = new Plot(plotId, world.getName(), minX, minY, minZ, maxX, maxY, maxZ, creatorUUID);
        plot.setPvpEnabled(plugin.getConfig().getBoolean("plot.default-pvp", false));
        plots.put(plotId.toLowerCase(), plot);

        updateRegionMembers(plot);
        return true;
    }

    private boolean hasOverlappingRegion(World world, int minX, int minZ, int maxX, int maxZ, int minY, int maxY) {
        try {
            RegionContainer container = WorldGuard.getInstance().getPlatform().getRegionContainer();
            RegionManager regionManager = container.get(BukkitAdapter.adapt(world));
            if (regionManager == null) return false;
            BlockVector3 min = BlockVector3.at(minX, minY, minZ);
            BlockVector3 max = BlockVector3.at(maxX, maxY, maxZ);
            ProtectedCuboidRegion testRegion = new ProtectedCuboidRegion("test", min, max);
            return regionManager.getApplicableRegions(testRegion).size() > 0;
        } catch (Exception e) {
            plugin.getLogger().warning("Error checking for overlapping regions: " + e.getMessage());
            return true;
        }
    }

    private void removeStalePlotRegion(String plotId, World world) {
        try {
            RegionContainer container = WorldGuard.getInstance().getPlatform().getRegionContainer();
            RegionManager regionManager = container.get(BukkitAdapter.adapt(world));
            if (regionManager == null) return;
            String regionId = "plotslone_" + plotId.toLowerCase();
            if (regionManager.getRegion(regionId) != null && !plots.containsKey(plotId.toLowerCase())) {
                regionManager.removeRegion(regionId);
                regionManager.saveChanges();
            }
        } catch (Exception e) {
            plugin.getLogger().warning("Error removing stale WorldGuard region: " + e.getMessage());
        }
    }

    private boolean createWorldGuardRegion(String plotId, World world, int minX, int minZ, int maxX, int maxZ, int minY, int maxY) {
        try {
            RegionContainer container = WorldGuard.getInstance().getPlatform().getRegionContainer();
            RegionManager regionManager = container.get(BukkitAdapter.adapt(world));
            if (regionManager == null) {
                plugin.getLogger().severe("RegionManager is null for world: " + world.getName());
                return false;
            }
            BlockVector3 min = BlockVector3.at(minX, minY, minZ);
            BlockVector3 max = BlockVector3.at(maxX, maxY, maxZ);
            String regionId = "plotslone_" + plotId.toLowerCase();
            ProtectedCuboidRegion region = new ProtectedCuboidRegion(regionId, min, max);

            region.setPriority(1000);
            region.setFlag(Flags.PASSTHROUGH, StateFlag.State.DENY);

            regionManager.addRegion(region);
            regionManager.saveChanges();
            return true;
        } catch (Exception e) {
            plugin.getLogger().severe("Error creating WorldGuard region: " + e.getMessage());
            return false;
        }
    }

    public void updateRegionMembers(Plot plot) {
        Bukkit.getScheduler().runTask(plugin, () -> {
            try {
                World world = Bukkit.getWorld(plot.getWorldName());
                if (world == null) return;

                RegionContainer container = WorldGuard.getInstance().getPlatform().getRegionContainer();
                RegionManager regionManager = container.get(BukkitAdapter.adapt(world));
                if (regionManager == null) return;

                String regionId = "plotslone_" + plot.getPlotId().toLowerCase();
                var region = regionManager.getRegion(regionId);

                if (region == null) {
                    if (!createWorldGuardRegion(plot.getPlotId(), world, plot.getMinX(), plot.getMinZ(), plot.getMaxX(), plot.getMaxZ(), normalizeMinY(plot, world), normalizeMaxY(plot, world))) {
                        return;
                    }
                    region = regionManager.getRegion(regionId);
                    if (region == null) return;
                }
                region.getOwners().clear();
                region.getMembers().clear();
                region.setFlag(Flags.PVP, plot.isPvpEnabled() ? StateFlag.State.ALLOW : StateFlag.State.DENY);
                if (plot.isOwned() && plot.getOwner() != null) {
                    region.getOwners().addPlayer(plot.getOwner());
                }
                for (UUID member : plot.getMembers()) {
                    if (member != null) {
                        region.getMembers().addPlayer(member);
                    }
                }
                for (org.bukkit.OfflinePlayer op : Bukkit.getOperators()) {
                    region.getOwners().addPlayer(op.getUniqueId());
                }

                regionManager.saveChanges();
            } catch (Exception e) {
                plugin.getLogger().severe("CRITICAL ERROR updating region permissions: " + e.getMessage());
            }
        });
    }

    public boolean removePlot(String plotId) {
        Plot plot = plots.remove(plotId.toLowerCase());
        if (plot == null) return false;
        plugin.getBorderManager().clearPlotBorders(plotId);
        try {
            World world = Bukkit.getWorld(plot.getWorldName());
            if (world != null) {
                RegionContainer container = WorldGuard.getInstance().getPlatform().getRegionContainer();
                RegionManager regionManager = container.get(BukkitAdapter.adapt(world));
                if (regionManager != null) {
                    String regionId = "plotslone_" + plotId.toLowerCase();
                    regionManager.removeRegion(regionId);
                    regionManager.saveChanges();
                }
            }
        } catch (Exception e) {
            plugin.getLogger().warning("Error removing WorldGuard region: " + e.getMessage());
        }
        return true;
    }

    public Plot getPlot(String plotId) { return plots.get(plotId.toLowerCase()); }
    public Collection<Plot> getPlots() { return plots.values(); }
    public boolean plotExists(String plotId) { return plots.containsKey(plotId.toLowerCase()); }

    public void addPlot(Plot plot) {
        plots.put(plot.getPlotId().toLowerCase(), plot);
        updateRegionMembers(plot);
    }

    private int normalizeMinY(Plot plot, World world) { return Math.max(world.getMinHeight(), plot.getMinY()); }
    private int normalizeMaxY(Plot plot, World world) { return Math.min(world.getMaxHeight() - 1, plot.getMaxY()); }

    public Plot getPlotAt(org.bukkit.Location location) {
        for (Plot plot : plots.values()) {
            if (plot.contains(location)) {
                return plot;
            }
        }
        return null;
    }
    public Set<String> getPlotIds() {
        return new java.util.HashSet<>(plots.keySet());
    }
}