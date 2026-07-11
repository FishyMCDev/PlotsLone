package me.fishymc.plotslone.managers;

import me.fishymc.plotslone.PlotsLone;
import me.fishymc.plotslone.data.Plot;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Particle;
import org.bukkit.World;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitTask;

import java.util.*;

public class BorderManager {
    private final PlotsLone plugin;
    private final Map<UUID, Set<String>> playerBorders;
    private final Map<UUID, Long> lastToggle;
    private BukkitTask borderTask;

    public BorderManager(PlotsLone plugin) {
        this.plugin = plugin;
        this.playerBorders = new HashMap<>();
        this.lastToggle = new HashMap<>();
        startBorderTask();
    }

    public boolean toggleBorder(Player player, String plotId) {
        UUID uuid = player.getUniqueId();

        if (!canToggle(player)) {
            return false;
        }

        Set<String> borders = playerBorders.getOrDefault(uuid, new HashSet<>());

        if (borders.contains(plotId.toLowerCase())) {
            borders.remove(plotId.toLowerCase());
            if (borders.isEmpty()) {
                playerBorders.remove(uuid);
            }
            return false;
        } else {
            borders.add(plotId.toLowerCase());
            playerBorders.put(uuid, borders);
            lastToggle.put(uuid, System.currentTimeMillis());
            return true;
        }
    }

    public boolean toggleAllBorders(Player player) {
        UUID uuid = player.getUniqueId();

        if (!canToggle(player)) {
            return false;
        }

        if (playerBorders.containsKey(uuid)) {
            playerBorders.remove(uuid);
            return false;
        } else {
            Set<String> allPlots = new HashSet<>();
            for (Plot plot : plugin.getPlotManager().getPlots()) {
                allPlots.add(plot.getPlotId().toLowerCase());
            }
            playerBorders.put(uuid, allPlots);
            lastToggle.put(uuid, System.currentTimeMillis());
            return true;
        }
    }

    private boolean canToggle(Player player) {
        UUID uuid = player.getUniqueId();
        if (!lastToggle.containsKey(uuid)) return true;

        long cooldown = plugin.getConfig().getLong("border.toggle-cooldown", 30) * 1000L;
        long timeSince = System.currentTimeMillis() - lastToggle.get(uuid);

        return timeSince >= cooldown;
    }

    public long getRemainingCooldown(Player player) {
        UUID uuid = player.getUniqueId();
        if (!lastToggle.containsKey(uuid)) return 0;

        long cooldown = plugin.getConfig().getLong("border.toggle-cooldown", 30) * 1000L;
        long timeSince = System.currentTimeMillis() - lastToggle.get(uuid);
        long remaining = cooldown - timeSince;

        return Math.max(0, remaining / 1000L);
    }

    public boolean isBorderEnabled(Player player, String plotId) {
        Set<String> borders = playerBorders.get(player.getUniqueId());
        return borders != null && borders.contains(plotId.toLowerCase());
    }

    private void startBorderTask() {
        long interval = plugin.getConfig().getLong("border.particle-interval", 10);

        borderTask = Bukkit.getScheduler().runTaskTimer(plugin, () -> {
            for (Map.Entry<UUID, Set<String>> entry : playerBorders.entrySet()) {
                Player player = Bukkit.getPlayer(entry.getKey());
                if (player == null || !player.isOnline()) continue;

                for (String plotId : entry.getValue()) {
                    Plot plot = plugin.getPlotManager().getPlot(plotId);
                    if (plot == null) continue;

                    World world = Bukkit.getWorld(plot.getWorldName());
                    if (world == null) continue;
                    if (!player.getWorld().equals(world)) continue;

                    showBorderParticles(player, plot, world);
                }
            }
        }, interval, interval);
    }

    private void showBorderParticles(Player player, Plot plot, World world) {
        int minX = plot.getMinX();
        int minZ = plot.getMinZ();
        int maxX = plot.getMaxX();
        int maxZ = plot.getMaxZ();
        int minY = world.getMinHeight();
        int maxY = world.getMaxHeight();

        Particle particle;
        try {
            particle = Particle.valueOf("VILLAGER_HAPPY");
        } catch (IllegalArgumentException e) {
            try {
                particle = Particle.valueOf("HEART");
            } catch (IllegalArgumentException ex) {
                plugin.getLogger().warning("Could not find suitable particle type for borders!");
                return;
            }
        }

        int particlesPerBlock = plugin.getConfig().getInt("border.particles-per-block", 2);
        double spacing = 1.0 / particlesPerBlock;
        showVerticalEdge(player, world, minX, minZ, minY, maxY, spacing, particle);
        showVerticalEdge(player, world, maxX, minZ, minY, maxY, spacing, particle);
        showVerticalEdge(player, world, minX, maxZ, minY, maxY, spacing, particle);
        showVerticalEdge(player, world, maxX, maxZ, minY, maxY, spacing, particle);
        showHorizontalEdges(player, world, minX, minZ, maxX, maxZ, minY, maxY, spacing, particle);
    }

    private void showVerticalEdge(Player player, World world, int x, int z, int minY, int maxY, double spacing, Particle particle) {
        try {
            for (double y = minY; y <= maxY; y += spacing) {
                Location loc = new Location(world, x + 0.5, y, z + 0.5);
                if (player.getLocation().distance(loc) <= 64) {
                    player.spawnParticle(particle, loc, 1, 0, 0, 0, 0);
                }
            }
        } catch (Exception e) {
        }
    }

    private void showHorizontalEdges(Player player, World world, int minX, int minZ, int maxX, int maxZ, int minY, int maxY, double spacing, Particle particle) {
        try {
            showHorizontalLine(player, world, minX, minZ, maxX, minZ, minY, spacing, particle);
            showHorizontalLine(player, world, minX, maxZ, maxX, maxZ, minY, spacing, particle);
            showHorizontalLine(player, world, minX, minZ, minX, maxZ, minY, spacing, particle);
            showHorizontalLine(player, world, maxX, minZ, maxX, maxZ, minY, spacing, particle);
            showHorizontalLine(player, world, minX, minZ, maxX, minZ, maxY, spacing, particle);
            showHorizontalLine(player, world, minX, maxZ, maxX, maxZ, maxY, spacing, particle);
            showHorizontalLine(player, world, minX, minZ, minX, maxZ, maxY, spacing, particle);
            showHorizontalLine(player, world, maxX, minZ, maxX, maxZ, maxY, spacing, particle);
        } catch (Exception e) {
        }
    }

    private void showHorizontalLine(Player player, World world, int x1, int z1, int x2, int z2, int y, double spacing, Particle particle) {
        try {
            double distance = Math.sqrt(Math.pow(x2 - x1, 2) + Math.pow(z2 - z1, 2));
            if (distance == 0) return;

            double dx = (x2 - x1) / distance;
            double dz = (z2 - z1) / distance;

            for (double d = 0; d <= distance; d += spacing) {
                double x = x1 + 0.5 + dx * d;
                double z = z1 + 0.5 + dz * d;
                Location loc = new Location(world, x, y, z);

                if (player.getLocation().distance(loc) <= 64) {
                    player.spawnParticle(particle, loc, 1, 0, 0, 0, 0);
                }
            }
        } catch (Exception e) {
        }
    }

    public void removePlayer(Player player) {
        UUID uuid = player.getUniqueId();
        playerBorders.remove(uuid);
        lastToggle.remove(uuid);
    }

    public void clearPlotBorders(String plotId) {
        String plotIdLower = plotId.toLowerCase();
        for (Set<String> borders : playerBorders.values()) {
            borders.remove(plotIdLower);
        }
    }

    public void shutdown() {
        if (borderTask != null) {
            borderTask.cancel();
        }
        playerBorders.clear();
        lastToggle.clear();
    }
}