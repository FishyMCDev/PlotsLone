package me.fishymc.plotslone.tasks;

import me.fishymc.plotslone.PlotsLone;
import me.fishymc.plotslone.data.Plot;
import me.fishymc.plotslone.utils.TimeUtil;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitRunnable;

import java.util.*;

public class ExpirationTask extends BukkitRunnable {
    private final PlotsLone plugin;
    private final Map<String, Boolean> warnedPlots;

    public ExpirationTask(PlotsLone plugin) {
        this.plugin = plugin;
        this.warnedPlots = new HashMap<>();
    }

    @Override
    public void run() {
        List<Plot> expiredPlots = new ArrayList<>();
        int warnAtHours = plugin.getConfig().getInt("time-check.warn-at-hours", 2);
        long warnAtMillis = warnAtHours * 60L * 60L * 1000L;

        for (Plot plot : plugin.getPlotManager().getPlots()) {
            if (!plot.isOwned()) continue;

            long timeRemaining = plot.getTimeRemaining();

            if (plot.isExpired()) {
                expiredPlots.add(plot);
                warnedPlots.remove(plot.getPlotId());
                continue;
            }

            if (warnAtHours > 0 && timeRemaining <= warnAtMillis) {
                String plotKey = plot.getPlotId();
                if (!warnedPlots.getOrDefault(plotKey, false)) {
                    Player owner = Bukkit.getPlayer(plot.getOwner());
                    if (owner != null && owner.isOnline()) {
                        plugin.getMessageUtil().warning(owner,
                                "Your plot &6" + plot.getPlotId() + " &ewill expire in &c" +
                                        TimeUtil.formatTime(timeRemaining) + "&e!");
                    }
                    warnedPlots.put(plotKey, true);
                }
            }
        }

        for (Plot plot : expiredPlots) {
            Player owner = Bukkit.getPlayer(plot.getOwner());
            UUID ownerId = plot.getOwner();

            plot.removeOwner();
            plugin.getPlotManager().updateRegionMembers(plot);
            plugin.getDataManager().saveData();

            if (owner != null && owner.isOnline()) {
                plugin.getMessageUtil().error(owner,
                        "Your plot &6" + plot.getPlotId() + " &chas expired and is now available for purchase!");
            } else {
                storeOfflineNotification(ownerId, plot.getPlotId());
            }

            plugin.getLogger().info("Plot " + plot.getPlotId() + " has expired (owner: " + ownerId + ")");
        }
    }

    private void storeOfflineNotification(UUID playerId, String plotId) {

        PlayerJoinListener.addPendingNotification(playerId,
                "Your plot &6" + plotId + " &chas expired while you were offline!");
    }

    public static class PlayerJoinListener {
        private static final Map<UUID, List<String>> pendingNotifications = new HashMap<>();

        public static void addPendingNotification(UUID playerId, String message) {
            pendingNotifications.computeIfAbsent(playerId, k -> new ArrayList<>()).add(message);
        }

        public static List<String> getPendingNotifications(UUID playerId) {
            return pendingNotifications.remove(playerId);
        }
    }
}
