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
import java.util.stream.Collectors;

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

        int minY = world.getMinHeight();
        int maxY = world.getMaxHeight();

        int minX = Math.min(pos1.getBlockX(), pos2.getBlockX());
        int minZ = Math.min(pos1.getBlockZ(), pos2.getBlockZ());
        int maxX = Math.max(pos1.getBlockX(), pos2.getBlockX());
        int maxZ = Math.max(pos1.getBlockZ(), pos2.getBlockZ());

        if (hasOverlappingRegion(world, minX, minZ, maxX, maxZ, minY, maxY)) {
            return false;
        }

        if (!createWorldGuardRegion(plotId, world, minX, minZ, maxX, maxZ, minY, maxY)) {
            return false;
        }

        Plot plot = new Plot(plotId, world.getName(), minX, minZ, maxX, maxZ, creatorUUID);
        plots.put(plotId.toLowerCase(), plot);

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
            var overlappingRegions = regionManager.getApplicableRegions(testRegion);

            if (overlappingRegions.size() > 0) {
                plugin.getLogger().warning("Overlapping regions detected:");
                for (var region : overlappingRegions) {
                    plugin.getLogger().warning("  - " + region.getId());
                }
                return true;
            }

            return false;
        } catch (Exception e) {
            plugin.getLogger().warning("Error checking for overlapping regions: " + e.getMessage());
            return true;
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
            region.setFlag(Flags.BUILD, StateFlag.State.ALLOW);
            region.setFlag(Flags.PASSTHROUGH, StateFlag.State.DENY);

            regionManager.addRegion(region);

            plugin.getDebugManager().logSection("worldguard", "Region Created");
            plugin.getDebugManager().logSuccess("worldguard", "Region ID: " + regionId);
            plugin.getDebugManager().logSuccess("worldguard", "Priority: 1000 (MAXIMUM)");
            plugin.getDebugManager().logSuccess("worldguard", "Build flag: ALLOW (controlled by membership)");
            plugin.getDebugManager().log("worldguard", "Location: (" + minX + "," + minY + "," + minZ + ") to (" + maxX + "," + maxY + "," + maxZ + ")");

            plugin.getLogger().info("Created WorldGuard region: " + regionId);
            plugin.getLogger().info("  - Priority: 1000 (MAXIMUM)");
            plugin.getLogger().info("  - Build flag: ALLOW (controlled by membership)");
            plugin.getLogger().info("  - Location: (" + minX + "," + minY + "," + minZ + ") to (" + maxX + "," + maxY + "," + maxZ + ")");
            try {
                regionManager.saveChanges();
                plugin.getLogger().info("  - Region saved successfully");
            } catch (Exception e) {
                plugin.getLogger().warning("Could not save region: " + e.getMessage());
            }

            return true;
        } catch (Exception e) {
            plugin.getLogger().severe("Error creating WorldGuard region: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }

    public void updateRegionMembers(Plot plot) {
        Bukkit.getScheduler().runTask(plugin, () -> {
            try {
                World world = Bukkit.getWorld(plot.getWorldName());
                if (world == null) {
                    plugin.getLogger().severe("World not found: " + plot.getWorldName());
                    return;
                }

                RegionContainer container = WorldGuard.getInstance().getPlatform().getRegionContainer();
                RegionManager regionManager = container.get(BukkitAdapter.adapt(world));

                if (regionManager == null) {
                    plugin.getLogger().severe("RegionManager is null for world: " + world.getName());
                    return;
                }

                String regionId = "plotslone_" + plot.getPlotId().toLowerCase();
                var region = regionManager.getRegion(regionId);

                if (region == null) {
                    plugin.getLogger().severe("Region not found: " + regionId);
                    plugin.getLogger().severe("Available regions: " + regionManager.getRegions().keySet());
                    return;
                }

                plugin.getLogger().info("=== UPDATING REGION: " + regionId + " ===");
                region.getMembers().clear();
                region.getOwners().clear();
                plugin.getLogger().info("Cleared all existing owners and members");
                if (plot.isOwned()) {
                    region.getOwners().addPlayer(plot.getOwner());
                    String ownerName = Bukkit.getOfflinePlayer(plot.getOwner()).getName();
                    plugin.getLogger().info("Added OWNER: " + ownerName + " (UUID: " + plot.getOwner() + ")");
                } else {
                    plugin.getLogger().info("No owner - plot available");
                }
                if (!plot.getMembers().isEmpty()) {
                    for (UUID member : plot.getMembers()) {
                        region.getMembers().addPlayer(member);
                        String memberName = Bukkit.getOfflinePlayer(member).getName();
                        plugin.getLogger().info("Added MEMBER: " + memberName + " (UUID: " + member + ")");
                    }
                } else {
                    plugin.getLogger().info("No members");
                }
                try {
                    regionManager.saveChanges();
                    plugin.getLogger().info("WorldGuard changes SAVED to disk");
                } catch (Exception e) {
                    plugin.getLogger().severe("FAILED to save region changes: " + e.getMessage());
                    e.printStackTrace();
                }
                var verifyRegion = regionManager.getRegion(regionId);
                if (verifyRegion != null) {
                    int ownerCount = verifyRegion.getOwners().size();
                    int memberCount = verifyRegion.getMembers().size();
                    plugin.getLogger().info("VERIFICATION: Owners=" + ownerCount + ", Members=" + memberCount);

                    if (plot.isOwned() && ownerCount == 0) {
                        plugin.getLogger().severe("WARNING: Owner was not added! Retrying...");
                        verifyRegion.getOwners().addPlayer(plot.getOwner());
                        regionManager.saveChanges();
                        plugin.getLogger().info("Retry complete");
                    }
                } else {
                    plugin.getLogger().severe("Verification failed - region disappeared!");
                }

                plugin.getLogger().info("=== UPDATE COMPLETE ===");

            } catch (Exception e) {
                plugin.getLogger().severe("CRITICAL ERROR updating region: " + e.getMessage());
                e.printStackTrace();
            }
        });
    }

    public boolean removePlot(String plotId) {
        Plot plot = plots.remove(plotId.toLowerCase());
        if (plot == null) return false;
        try {
            World world = Bukkit.getWorld(plot.getWorldName());
            if (world != null) {
                RegionContainer container = WorldGuard.getInstance().getPlatform().getRegionContainer();
                RegionManager regionManager = container.get(BukkitAdapter.adapt(world));

                if (regionManager != null) {
                    String regionId = "plotslone_" + plotId.toLowerCase();
                    var region = regionManager.getRegion(regionId);

                    if (region != null) {
                        regionManager.removeRegion(regionId);
                        plugin.getLogger().info("Removed WorldGuard region: " + regionId);
                        try {
                            regionManager.saveChanges();
                            plugin.getLogger().info("WorldGuard changes saved successfully");
                        } catch (Exception e) {
                            plugin.getLogger().warning("Could not save region removal: " + e.getMessage());
                        }
                    } else {
                        plugin.getLogger().warning("Region " + regionId + " not found in WorldGuard");
                    }
                }
            }
        } catch (Exception e) {
            plugin.getLogger().warning("Error removing WorldGuard region: " + e.getMessage());
            e.printStackTrace();
        }

        return true;
    }

    public Plot getPlot(String plotId) {
        return plots.get(plotId.toLowerCase());
    }

    public Plot getPlotAt(Location location) {
        for (Plot plot : plots.values()) {
            if (plot.contains(location)) {
                return plot;
            }
        }
        return null;
    }

    public Collection<Plot> getPlots() {
        return plots.values();
    }

    public List<Plot> getPlayerPlots(UUID uuid) {
        return plots.values().stream()
                .filter(plot -> plot.isOwner(uuid))
                .collect(Collectors.toList());
    }

    public List<Plot> getPlayerMemberPlots(UUID uuid) {
        return plots.values().stream()
                .filter(plot -> plot.isMember(uuid))
                .collect(Collectors.toList());
    }

    public boolean plotExists(String plotId) {
        return plots.containsKey(plotId.toLowerCase());
    }

    public void addPlot(Plot plot) {
        plots.put(plot.getPlotId().toLowerCase(), plot);
        updateRegionMembers(plot);
    }

    public Set<String> getPlotIds() {
        return new HashSet<>(plots.keySet());
    }
}