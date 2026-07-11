package me.fishymc.plotslone.listeners;

import me.fishymc.plotslone.PlotsLone;
import me.fishymc.plotslone.data.Plot;
import org.bukkit.entity.*;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityExplodeEvent;

public class MobGriefingListener implements Listener {
    private final PlotsLone plugin;

    public MobGriefingListener(PlotsLone plugin) {
        this.plugin = plugin;
    }

    @EventHandler(priority = EventPriority.HIGHEST)
    public void onEntityExplode(EntityExplodeEvent event) {
        if (!plugin.getConfig().getBoolean("protection.prevent-mob-grief", true)) {
            return;
        }

        Entity entity = event.getEntity();

        if (shouldPreventGriefing(entity)) {
            Plot plot = plugin.getPlotManager().getPlotAt(event.getLocation());
            if (plot != null) {
                event.blockList().clear();
            }
        }
    }

    private boolean shouldPreventGriefing(Entity entity) {
        if (entity instanceof Creeper) return true;
        if (entity instanceof Enderman) return true;
        if (entity instanceof Wither) return true;
        if (entity instanceof Ghast) return true;
        if (entity instanceof WitherSkull) return true;

        java.util.List<String> mobGriefEntities = plugin.getConfig().getStringList("protection.mob-grief-entities");
        return mobGriefEntities.contains(entity.getType().toString());
    }
}