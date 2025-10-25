package me.fishymc.plotslone.tasks;

import me.fishymc.plotslone.PlotsLone;
import me.fishymc.plotslone.data.Plot;
import me.fishymc.plotslone.utils.TimeUtil;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.block.Block;
import org.bukkit.block.Sign;
import org.bukkit.block.sign.Side;
import org.bukkit.scheduler.BukkitRunnable;

public class SignUpdateTask extends BukkitRunnable {
    private final PlotsLone plugin;

    public SignUpdateTask(PlotsLone plugin) {
        this.plugin = plugin;
    }

    @Override
    public void run() {
        for (Plot plot : plugin.getPlotManager().getPlots()) {
            for (Location signLoc : plot.getSignLocations()) {
                if (signLoc.getWorld() == null) continue;

                Block block = signLoc.getBlock();
                if (!(block.getState() instanceof Sign)) {
                    plot.removeSign(signLoc);
                    continue;
                }

                updateSign((Sign) block.getState(), plot);
            }
        }
    }

    public void updateSign(Sign sign, Plot plot) {
        try {
            String line1 = plugin.getConfig().getString("sign.format.line1", "&6&l[BUY PLOT]");
            String line3 = plugin.getConfig().getString("sign.format.line3", "&c{price} {currency}");
            sign.getSide(Side.FRONT).line(0, colorize(line1));
            if (plot.isOwned()) {
                String line2 = plugin.getConfig().getString("sign.format.line2-owned", "&e{owner}");
                String ownerName = Bukkit.getOfflinePlayer(plot.getOwner()).getName();
                if (ownerName == null) ownerName = "Unknown";
                if (ownerName.length() > 15) {
                    ownerName = ownerName.substring(0, 12) + "...";
                }

                line2 = line2.replace("{owner}", ownerName);
                sign.getSide(Side.FRONT).line(1, colorize(line2));
            } else {
                String line2 = plugin.getConfig().getString("sign.format.line2-available", "&4&lAVAILABLE");
                sign.getSide(Side.FRONT).line(1, colorize(line2));
            }

            String currencyName = plugin.getCurrencyManager().getCurrencyName(plot.getCurrency());
            String priceStr = plot.getPrice() == -1 ? "Not Set" : String.valueOf((int) plot.getPrice());

            if (currencyName.length() > 10) {
                currencyName = currencyName.substring(0, 10);
            }

            String priceLine = priceStr + " " + currencyName;
            if (priceLine.length() > 15) {
                priceLine = priceStr;
            }

            line3 = line3.replace("{price}", priceStr).replace("{currency}", currencyName);
            sign.getSide(Side.FRONT).line(2, colorize(line3));
            if (plot.isOwned()) {
                String line4 = plugin.getConfig().getString("sign.format.line4-owned", "&e{time}");
                String timeStr = TimeUtil.formatTime(plot.getTimeRemaining());
                line4 = line4.replace("{time}", timeStr);
                sign.getSide(Side.FRONT).line(3, colorize(line4));
            } else {
                String line4 = plugin.getConfig().getString("sign.format.line4-available", "&0Right Click");
                sign.getSide(Side.FRONT).line(3, colorize(line4));
            }
            sign.setGlowingText(true);
            sign.update(true, false);

        } catch (Exception e) {
            plugin.getLogger().warning("Error updating sign for plot " + plot.getPlotId() + ": " + e.getMessage());
        }
    }

    private Component colorize(String text) {
        return LegacyComponentSerializer.legacyAmpersand().deserialize(text);
    }
}