package me.fishymc.plotslone.tasks;
import me.fishymc.plotslone.PlotsLone;
import me.fishymc.plotslone.data.Plot;
import me.fishymc.plotslone.utils.TimeUtil;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.block.Sign;
import org.bukkit.block.sign.Side;
import org.bukkit.scheduler.BukkitRunnable;
import java.util.HashSet;
import java.util.Set;
public class SignUpdateTask extends BukkitRunnable {
    private final PlotsLone plugin;
    public SignUpdateTask(PlotsLone plugin) {
        this.plugin = plugin;
    }
    @Override
    public void run() {
        for (Plot plot : plugin.getPlotManager().getPlots()) {
            Set<Location> removedSigns = new HashSet<>();
            for (Location signLoc : plot.getSignLocations()) {
                if (signLoc.getWorld() == null) {
                    removedSigns.add(signLoc);
                    continue;
                }
                if (!signLoc.getWorld().isChunkLoaded(signLoc.getBlockX() >> 4, signLoc.getBlockZ() >> 4)) {
                    continue;
                }
                Block block = signLoc.getBlock();
                if (!(block.getState() instanceof Sign)) {
                    removedSigns.add(signLoc);
                    continue;
                }
                Sign sign = (Sign) block.getState();
                try {
                    updateSign(sign, plot);
                } catch (Exception e) {
                    plugin.getLogger().warning("Error updating sign at " + signLoc + ": " + e.getMessage());
                }
            }
            if (!removedSigns.isEmpty()) {
                removedSigns.forEach(plot::removeSign);
                plugin.getDataManager().saveData();
            }
        }
    }
    public void updateSign(Sign sign, Plot plot) {
        try {
            String line1 = plugin.getConfig().getString("sign.format.line1", "&6&l[PlotsLone]");
            sign.getSide(Side.FRONT).line(0, colorize(line1));
            sign.getSide(Side.BACK).line(0, colorize(line1));
            if (plot.isOwned()) {
                String line2 = plugin.getConfig().getString("sign.format.line2-owned", "&7Owner: &a{owner}");
                String ownerName = Bukkit.getOfflinePlayer(plot.getOwner()).getName();
                if (ownerName == null) ownerName = "Unknown";
                if (ownerName.length() > 10) {
                    ownerName = ownerName.substring(0, 7) + "...";
                }
                line2 = line2.replace("{owner}", ownerName);
                sign.getSide(Side.FRONT).line(1, colorize(line2));
                sign.getSide(Side.BACK).line(1, colorize(line2));
                sign.getSide(Side.FRONT).line(2, colorize("&7"));
                sign.getSide(Side.BACK).line(2, colorize("&7"));
                String line4 = plugin.getConfig().getString("sign.format.line4-owned", "&7Time: &b{time}");
                String timeStr = TimeUtil.formatTime(plot.getTimeRemaining());
                if (timeStr.length() > 12) {
                    timeStr = timeStr.substring(0, 9) + "...";
                }
                line4 = line4.replace("{time}", timeStr);
                sign.getSide(Side.FRONT).line(3, colorize(line4));
                sign.getSide(Side.BACK).line(3, colorize(line4));
            } else {
                String line2 = plugin.getConfig().getString("sign.format.line2-available", "&7Owner: &cNone");
                sign.getSide(Side.FRONT).line(1, colorize(line2));
                sign.getSide(Side.BACK).line(1, colorize(line2));
                String priceLabel = plugin.getConfig().getString("sign.format.line3", "&7Price:");
                sign.getSide(Side.FRONT).line(2, colorize(priceLabel));
                sign.getSide(Side.BACK).line(2, colorize(priceLabel));

                String priceDisplay = buildPriceDisplay(plot);
                if (priceDisplay.length() > 14) {
                    priceDisplay = priceDisplay.substring(0, 11) + "...";
                }
                sign.getSide(Side.FRONT).line(3, colorize("&e" + priceDisplay));
                sign.getSide(Side.BACK).line(3, colorize("&e" + priceDisplay));
            }
            sign.setGlowingText(false);
            sign.setWaxed(true);
            sign.update(true, false);
        } catch (Exception e) {
            plugin.getLogger().warning("Error updating sign for plot " + plot.getPlotId() + ": " + e.getMessage());
        }
    }
    private String buildPriceDisplay(Plot plot) {
        try {
            boolean isMoney = plot.getCurrency() == null
                    || plot.getCurrency().getType() == Material.AIR;
            if (isMoney) {
                return plugin.getVaultIntegration().formatBalance(plot.getPrice());
            }
            Material material = plot.getCurrency().getType();
            int amount = (int) plot.getPrice();
            return formatMaterialName(material) + " x" + amount;
        } catch (Exception e) {
            return (int) plot.getPrice() + "";
        }
    }
    private String formatMaterialName(Material material) {
        String[] parts = material.name().split("_");
        StringBuilder sb = new StringBuilder();
        for (String part : parts) {
            if (part.isEmpty()) continue;
            sb.append(Character.toUpperCase(part.charAt(0)))
                    .append(part.substring(1).toLowerCase())
                    .append(" ");
        }
        return sb.toString().trim();
    }
    private Component colorize(String text) {
        return LegacyComponentSerializer.legacyAmpersand().deserialize(text);
    }
}