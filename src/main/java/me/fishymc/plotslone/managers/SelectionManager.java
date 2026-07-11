package me.fishymc.plotslone.managers;

import me.fishymc.plotslone.PlotsLone;
import org.bukkit.Location;
import org.bukkit.entity.Player;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class SelectionManager {
    private final PlotsLone plugin;
    private final Map<UUID, Selection> selections;
    private final Map<UUID, String> selectedPlots;

    public SelectionManager(PlotsLone plugin) {
        this.plugin = plugin;
        this.selections = new HashMap<>();
        this.selectedPlots = new HashMap<>();
    }

    public void setPos1(Player player, Location location) {
        UUID uuid = player.getUniqueId();
        Selection selection = selections.getOrDefault(uuid, new Selection());
        selection.setPos1(location);
        selections.put(uuid, selection);
    }

    public void setPos2(Player player, Location location) {
        UUID uuid = player.getUniqueId();
        Selection selection = selections.getOrDefault(uuid, new Selection());
        selection.setPos2(location);
        selections.put(uuid, selection);
    }

    public Selection getSelection(Player player) {
        return selections.get(player.getUniqueId());
    }

    public boolean hasCompleteSelection(Player player) {
        Selection selection = selections.get(player.getUniqueId());
        return selection != null && selection.isComplete();
    }

    public void clearSelection(Player player) {
        selections.remove(player.getUniqueId());
    }

    public void setSelectedPlot(Player player, String plotId) {
        selectedPlots.put(player.getUniqueId(), plotId);
    }

    public String getSelectedPlot(Player player) {
        return selectedPlots.get(player.getUniqueId());
    }

    public void clearSelectedPlot(Player player) {
        selectedPlots.remove(player.getUniqueId());
    }

    public static class Selection {
        private Location pos1;
        private Location pos2;

        public void setPos1(Location pos1) {
            this.pos1 = pos1;
        }

        public void setPos2(Location pos2) {
            this.pos2 = pos2;
        }

        public Location getPos1() {
            return pos1;
        }

        public Location getPos2() {
            return pos2;
        }

        public boolean isComplete() {
            return pos1 != null && pos2 != null && pos1.getWorld().equals(pos2.getWorld());
        }

        public int getVolume() {
            if (!isComplete()) return 0;

            int dx = Math.abs(pos1.getBlockX() - pos2.getBlockX()) + 1;
            int dz = Math.abs(pos1.getBlockZ() - pos2.getBlockZ()) + 1;
            int dy = pos1.getWorld().getMaxHeight() - Math.min(pos1.getBlockY(), pos2.getBlockY());

            return dx * dz * dy;
        }
    }
}
