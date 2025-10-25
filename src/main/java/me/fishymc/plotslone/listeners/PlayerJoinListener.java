package me.fishymc.plotslone.listeners;

import me.fishymc.plotslone.PlotsLone;
import me.fishymc.plotslone.tasks.ExpirationTask;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerQuitEvent;

import java.util.List;

public class PlayerJoinListener implements Listener {
    private final PlotsLone plugin;

    public PlayerJoinListener(PlotsLone plugin) {
        this.plugin = plugin;
    }

    @EventHandler
    public void onPlayerJoin(PlayerJoinEvent event) {
        Player player = event.getPlayer();
        List<String> notifications = ExpirationTask.PlayerJoinListener.getPendingNotifications(player.getUniqueId());

        if (notifications != null && !notifications.isEmpty()) {
            for (String message : notifications) {
                plugin.getMessageUtil().send(player, message);
            }
        }
    }

    @EventHandler
    public void onPlayerQuit(PlayerQuitEvent event) {
        Player player = event.getPlayer();
        plugin.getBorderManager().removePlayer(player);
    }
}