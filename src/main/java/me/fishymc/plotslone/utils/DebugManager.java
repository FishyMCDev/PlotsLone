package me.fishymc.plotslone.utils;

import me.fishymc.plotslone.PlotsLone;
import org.bukkit.command.CommandSender;

public class DebugManager {
    private final PlotsLone plugin;
    private boolean debugEnabled;

    public DebugManager(PlotsLone plugin) {
        this.plugin = plugin;
        this.debugEnabled = plugin.getConfig().getBoolean("debug.enabled", false);
    }
    public boolean isDebugEnabled() {
        return debugEnabled;
    }
    public void toggleDebug() {
        debugEnabled = !debugEnabled;
        plugin.getConfig().set("debug.enabled", debugEnabled);
        plugin.saveConfig();
    }
    public void setDebug(boolean enabled) {
        debugEnabled = enabled;
        plugin.getConfig().set("debug.enabled", enabled);
        plugin.saveConfig();
    }
    public void log(String category, String message) {
        if (!debugEnabled) return;
        boolean shouldLog = switch (category.toLowerCase()) {
            case "worldguard" -> plugin.getConfig().getBoolean("debug.log-worldguard", true);
            case "transaction" -> plugin.getConfig().getBoolean("debug.log-transactions", true);
            case "permission" -> plugin.getConfig().getBoolean("debug.log-permissions", true);
            case "visitor" -> plugin.getConfig().getBoolean("debug.log-visitors", false);
            case "rating" -> plugin.getConfig().getBoolean("debug.log-ratings", false);
            default -> true;
        };

        if (shouldLog) {
            plugin.getLogger().info("[DEBUG] [" + category.toUpperCase() + "] " + message);
        }
    }
    public void logSection(String category, String title) {
        if (!debugEnabled) return;
        log(category, "=== " + title + " ===");
    }
    public void logSuccess(String category, String message) {
        if (!debugEnabled) return;
        log(category, "✓ " + message);
    }
    public void logError(String category, String message) {
        if (!debugEnabled) return;
        log(category, "✗ " + message);
    }
    public void logWarning(String category, String message) {
        if (!debugEnabled) return;
        log(category, "⚠ " + message);
    }
    public void sendDebugInfo(CommandSender sender) {
        sender.sendMessage("§6§l========== Debug Information ==========");
        sender.sendMessage("§eDebug Mode: " + (debugEnabled ? "§aENABLED" : "§cDISABLED"));
        sender.sendMessage("§eWorldGuard Logs: " + (plugin.getConfig().getBoolean("debug.log-worldguard") ? "§aON" : "§7OFF"));
        sender.sendMessage("§eTransaction Logs: " + (plugin.getConfig().getBoolean("debug.log-transactions") ? "§aON" : "§7OFF"));
        sender.sendMessage("§ePermission Logs: " + (plugin.getConfig().getBoolean("debug.log-permissions") ? "§aON" : "§7OFF"));
        sender.sendMessage("§eVisitor Logs: " + (plugin.getConfig().getBoolean("debug.log-visitors") ? "§aON" : "§7OFF"));
        sender.sendMessage("§eRating Logs: " + (plugin.getConfig().getBoolean("debug.log-ratings") ? "§aON" : "§7OFF"));
        sender.sendMessage("§6§l" + "=".repeat(40));
    }
}