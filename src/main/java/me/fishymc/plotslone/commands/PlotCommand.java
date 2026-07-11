package me.fishymc.plotslone.commands;

import me.fishymc.plotslone.PlotsLone;
import me.fishymc.plotslone.data.Plot;
import me.fishymc.plotslone.gui.MemberGUI;
import me.fishymc.plotslone.managers.SelectionManager;
import me.fishymc.plotslone.managers.VisitorTracker;
import me.fishymc.plotslone.managers.RatingManager;
import me.fishymc.plotslone.tasks.ExpirationTask;
import me.fishymc.plotslone.utils.TimeUtil;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.OfflinePlayer;
import org.bukkit.Registry;
import org.bukkit.block.Biome;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataType;

import java.util.*;

public class PlotCommand implements CommandExecutor {
    private final PlotsLone plugin;
    private final MemberGUI memberGUI;
    private final Map<UUID, Long> teleportTasks;
    private final Map<UUID, Location> teleportLocations;
    private final Map<UUID, String> confirmations;

    public PlotCommand(PlotsLone plugin) {
        this.plugin = plugin;
        this.memberGUI = new MemberGUI(plugin);
        this.teleportTasks = new HashMap<>();
        this.teleportLocations = new HashMap<>();
        this.confirmations = new HashMap<>();
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (args.length == 0) {
            if (!sender.hasPermission("plotslone.command.help")) {
                plugin.getMessageUtil().error(sender, "You don't have permission to use this command!");
                return true;
            }
            sendHelp(sender);
            return true;
        }

        String subCommand = args[0].toLowerCase();

        switch (subCommand) {
            case "help":
                if (!checkPermission(sender, "plotslone.command.help")) return true;
                sendHelp(sender);
                break;
            case "version":
                if (!checkPermission(sender, "plotslone.command.version")) return true;
                cmdVersion(sender);
                break;
            case "setcurrency":
                if (!checkPermission(sender, "plotslone.command.setcurrency")) return true;
                cmdSetCurrency(sender, args);
                break;
            case "wand":
                if (!checkPermission(sender, "plotslone.command.wand")) return true;
                cmdWand(sender, args);
                break;
            case "create":
                if (!checkPermission(sender, "plotslone.command.create")) return true;
                cmdCreate(sender, args);
                break;
            case "select":
                if (!checkPermission(sender, "plotslone.command.select")) return true;
                cmdSelect(sender, args);
                break;
            case "setprice":
                if (!checkPermission(sender, "plotslone.command.setprice")) return true;
                cmdSetPrice(sender, args);
                break;
            case "sign":
                if (!checkPermission(sender, "plotslone.command.sign")) return true;
                cmdSign(sender, args);
                break;
            case "remove":
                if (!checkPermission(sender, "plotslone.command.remove")) return true;
                cmdRemove(sender, args);
                break;
            case "takeownership":
            case "takeowner":
                if (!checkPermission(sender, "plotslone.command.takeownership")) return true;
                cmdTakeOwnership(sender, args);
                break;
            case "setowner":
                if (!checkPermission(sender, "plotslone.command.setowner")) return true;
                cmdSetOwner(sender, args);
                break;
            case "buy":
                if (!checkPermission(sender, "plotslone.command.buy")) return true;
                cmdBuy(sender, args);
                break;
            case "members":
                if (!checkPermission(sender, "plotslone.command.members")) return true;
                cmdMembers(sender, args);
                break;
            case "disband":
                if (!checkPermission(sender, "plotslone.command.disband")) return true;
                cmdDisband(sender, args);
                break;
            case "info":
                if (!checkPermission(sender, "plotslone.command.info")) return true;
                cmdInfo(sender, args);
                break;
            case "list":
                if (!checkPermission(sender, "plotslone.command.list")) return true;
                cmdList(sender, args);
                break;
            case "border":
                if (!checkPermission(sender, "plotslone.command.border")) return true;
                cmdBorder(sender, args);
                break;
            case "biome":
                if (!checkPermission(sender, "plotslone.command.biome")) return true;
                cmdBiome(sender, args);
                break;
            case "tp":
                if (!checkPermission(sender, "plotslone.command.tp")) return true;
                cmdTp(sender, args);
                break;
            case "sethome":
                if (!checkPermission(sender, "plotslone.command.sethome")) return true;
                cmdSetHome(sender, args);
                break;
            case "home":
                if (!checkPermission(sender, "plotslone.command.home")) return true;
                cmdHome(sender, args);
                break;
            case "visitors":
                if (!checkPermission(sender, "plotslone.command.visitors")) return true;
                cmdVisitors(sender, args);
                break;
            case "rate":
                if (!checkPermission(sender, "plotslone.command.rate")) return true;
                cmdRate(sender, args);
                break;
            case "topplots":
                if (!checkPermission(sender, "plotslone.command.topplots")) return true;
                cmdTopPlots(sender, args);
                break;
            case "pvp":
                if (!checkPermission(sender, "plotslone.command.pvp")) return true;
                cmdPvp(sender, args);
                break;
            default:
                plugin.getMessageUtil().error(sender, "Unknown command. Use /pl help for a list of commands.");
        }

        return true;
    }

    private boolean checkPermission(CommandSender sender, String permission) {
        if (!sender.hasPermission(permission)) {
            plugin.getMessageUtil().error(sender, "You don't have permission to use this command!");
            return false;
        }
        return true;
    }

    private void sendHelp(CommandSender sender) {
        plugin.getMessageUtil().sendRaw(sender, "&6&l========== PlotsLone Help ==========");

        if (sender.hasPermission("plotslone.admin")) {
            plugin.getMessageUtil().sendRaw(sender, "&e&lAdmin Commands:");
            if (sender.hasPermission("plotslone.command.setcurrency"))
                plugin.getMessageUtil().sendRaw(sender, "&6/pl setcurrency &7- Set currency (hold item)");
            if (sender.hasPermission("plotslone.command.wand"))
                plugin.getMessageUtil().sendRaw(sender, "&6/pl wand &7- Get selection wand");
            if (sender.hasPermission("plotslone.command.create"))
                plugin.getMessageUtil().sendRaw(sender, "&6/pl create <id> &7- Create plot from selection");
            if (sender.hasPermission("plotslone.command.select"))
                plugin.getMessageUtil().sendRaw(sender, "&6/pl select <id> &7- Select plot for sign");
            if (sender.hasPermission("plotslone.command.setprice"))
                plugin.getMessageUtil().sendRaw(sender, "&6/pl setprice <id> <price> &7- Set plot price");
            if (sender.hasPermission("plotslone.command.sign"))
                plugin.getMessageUtil().sendRaw(sender, "&6/pl sign &7- Get plot sign");
            if (sender.hasPermission("plotslone.command.remove"))
                plugin.getMessageUtil().sendRaw(sender, "&6/pl remove <id> &7- Remove plot");
            if (sender.hasPermission("plotslone.command.takeownership"))
                plugin.getMessageUtil().sendRaw(sender, "&6/pl takeownership <id> [clear] &7- Take or clear ownership");
            if (sender.hasPermission("plotslone.command.setowner"))
                plugin.getMessageUtil().sendRaw(sender, "&6/pl setowner <id> <player> &7- Set owner");
            if (sender.hasPermission("plotslone.command.border.others"))
                plugin.getMessageUtil().sendRaw(sender, "&6/pl border <id> &7- Toggle plot border");
        }

        plugin.getMessageUtil().sendRaw(sender, "&e&lPlayer Commands:");
        if (sender.hasPermission("plotslone.command.buy"))
            plugin.getMessageUtil().sendRaw(sender, "&6/pl buy <id> &7- Buy/extend plot");
        if (sender.hasPermission("plotslone.command.members"))
            plugin.getMessageUtil().sendRaw(sender, "&6/pl members <id> &7- Manage members");
        if (sender.hasPermission("plotslone.command.disband"))
            plugin.getMessageUtil().sendRaw(sender, "&6/pl disband <id> [confirm] &7- Disband plot");
        if (sender.hasPermission("plotslone.command.info"))
            plugin.getMessageUtil().sendRaw(sender, "&6/pl info <id> &7- View plot info");
        if (sender.hasPermission("plotslone.command.list"))
            plugin.getMessageUtil().sendRaw(sender, "&6/pl list &7- List all plots");
        if (sender.hasPermission("plotslone.command.border"))
            plugin.getMessageUtil().sendRaw(sender, "&6/pl border &7- Toggle borders");
        if (sender.hasPermission("plotslone.command.biome"))
            plugin.getMessageUtil().sendRaw(sender, "&6/pl biome <id> <biome> &7- Change biome");
        if (sender.hasPermission("plotslone.command.visitors"))
            plugin.getMessageUtil().sendRaw(sender, "&6/pl visitors <id> &7- View plot visitors");
        if (sender.hasPermission("plotslone.command.rate"))
            plugin.getMessageUtil().sendRaw(sender, "&6/pl rate <id> <1-5> &7- Rate a plot");
        if (sender.hasPermission("plotslone.command.topplots"))
            plugin.getMessageUtil().sendRaw(sender, "&6/pl topplots &7- View top rated plots");
        if (sender.hasPermission("plotslone.command.pvp"))
            plugin.getMessageUtil().sendRaw(sender, "&6/pl pvp <id> <on|off> &7- Toggle PvP in your plot");

        if (plugin.getConfig().getBoolean("teleport.enable-tp", true) || sender.hasPermission("plotslone.bypass.tp")) {
            if (sender.hasPermission("plotslone.command.tp"))
                plugin.getMessageUtil().sendRaw(sender, "&6/pl tp <id> &7- Teleport to plot");
        }
        if (plugin.getConfig().getBoolean("teleport.enable-sethome", true)) {
            if (sender.hasPermission("plotslone.command.sethome"))
                plugin.getMessageUtil().sendRaw(sender, "&6/pl sethome <id> &7- Set plot home");
        }
        if (plugin.getConfig().getBoolean("teleport.enable-home", true) || sender.hasPermission("plotslone.bypass.home")) {
            if (sender.hasPermission("plotslone.command.home"))
                plugin.getMessageUtil().sendRaw(sender, "&6/pl home <id> &7- Teleport to plot home");
        }

        plugin.getMessageUtil().sendRaw(sender, "&6&l===================================");
    }

    private void cmdVersion(CommandSender sender) {
        plugin.getMessageUtil().sendRaw(sender, "&6&l========== PlotsLone Info ==========");
        plugin.getMessageUtil().sendRaw(sender, "&eVersion: &f" + plugin.getDescription().getVersion());
        plugin.getMessageUtil().sendRaw(sender, "&eAuthors: &fFishy__MC and SamisMC");
        plugin.getMessageUtil().sendRaw(sender, "&eDependencies: &fWorldGuard, WorldEdit");
        plugin.getMessageUtil().sendRaw(sender, "&eDescription: &fAdvanced plot management system");
        plugin.getMessageUtil().sendRaw(sender, "&6&l====================================");
    }

    private void cmdSetCurrency(CommandSender sender, String[] args) {
        if (!(sender instanceof Player)) {
            plugin.getMessageUtil().error(sender, "Only players can use this command!");
            return;
        }

        Player player = (Player) sender;
        ItemStack item = player.getInventory().getItemInMainHand();

        if (item == null || item.getType() == Material.AIR) {
            plugin.getMessageUtil().error(player, "You must be holding an item to set as currency!");
            return;
        }

        plugin.getCurrencyManager().setCurrency(player.getUniqueId(), item);
        plugin.getDataManager().saveData();
        String currencyName = plugin.getCurrencyManager().getCurrencyName(item);
        plugin.getMessageUtil().success(player, "Currency set to: &e" + currencyName);
    }

    private void cmdWand(CommandSender sender, String[] args) {
        if (!(sender instanceof Player)) {
            plugin.getMessageUtil().error(sender, "Only players can use this command!");
            return;
        }

        Player player = (Player) sender;
        Material wandMaterial = Material.valueOf(plugin.getConfig().getString("wand.material", "STICK"));
        ItemStack wand = new ItemStack(wandMaterial);
        ItemMeta meta = wand.getItemMeta();

        String name = plugin.getMessageUtil().colorize(plugin.getConfig().getString("wand.name", "&6&lPlotsLone Selection Wand"));
        meta.displayName(LegacyComponentSerializer.legacySection().deserialize(name));

        List<Component> lore = new ArrayList<>();
        for (String line : plugin.getConfig().getStringList("wand.lore")) {
            lore.add(LegacyComponentSerializer.legacyAmpersand().deserialize(line));
        }
        meta.lore(lore);

        wand.setItemMeta(meta);
        player.getInventory().addItem(wand);

        plugin.getMessageUtil().success(player, "Selection wand added to your inventory!");
    }

    private void cmdCreate(CommandSender sender, String[] args) {
        if (!(sender instanceof Player)) {
            plugin.getMessageUtil().error(sender, "Only players can use this command!");
            return;
        }

        if (args.length < 2) {
            plugin.getMessageUtil().error(sender, "Usage: /pl create <plotid>");
            return;
        }

        Player player = (Player) sender;
        String plotId = args[1];

        if (!plugin.getCurrencyManager().hasCurrency(player.getUniqueId())) {
            plugin.getMessageUtil().error(player, "You must set a currency first using /pl setcurrency!");
            return;
        }

        if (plugin.getPlotManager().plotExists(plotId)) {
            plugin.getMessageUtil().error(player, "A plot with that ID already exists!");
            return;
        }

        if (!plugin.getSelectionManager().hasCompleteSelection(player)) {
            plugin.getMessageUtil().error(player, "You must make a complete selection first!");
            return;
        }

        SelectionManager.Selection selection = plugin.getSelectionManager().getSelection(player);
        Location pos1 = selection.getPos1();
        Location pos2 = selection.getPos2();

        boolean success = plugin.getPlotManager().createPlot(plotId, pos1.getWorld(), pos1, pos2, player.getUniqueId().toString());

        if (!success) {
            plugin.getMessageUtil().error(player, "Failed to create plot! This area may overlap with an existing WorldGuard region.");
            return;
        }

        Plot plot = plugin.getPlotManager().getPlot(plotId);
        ItemStack currency = plugin.getCurrencyManager().getCurrency(player.getUniqueId());
        plot.setCurrency(currency);
        plugin.getDataManager().saveData();

        plugin.getMessageUtil().success(player, "Plot &6" + plotId + " &acreated successfully!");
        plugin.getMessageUtil().info(player, "Don't forget to set a price with /pl setprice " + plotId + " <price>");

        plugin.getSelectionManager().clearSelection(player);
    }

    private void cmdSelect(CommandSender sender, String[] args) {
        if (!(sender instanceof Player)) {
            plugin.getMessageUtil().error(sender, "Only players can use this command!");
            return;
        }

        if (args.length < 2) {
            plugin.getMessageUtil().error(sender, "Usage: /pl select <plotid>");
            return;
        }

        Player player = (Player) sender;
        String plotId = args[1];

        Plot plot = plugin.getPlotManager().getPlot(plotId);

        if (plot == null) {
            plugin.getMessageUtil().error(player, "Plot not found!");
            return;
        }

        plugin.getSelectionManager().setSelectedPlot(player, plotId);
        plugin.getMessageUtil().success(player, "Selected plot: &6" + plotId);
        plugin.getMessageUtil().info(player, "You can now use /pl sign to place a plot sign.");
    }

    private void cmdSetPrice(CommandSender sender, String[] args) {
        if (args.length < 3) {
            plugin.getMessageUtil().error(sender, "Usage: /pl setprice <plotid> <price>");
            return;
        }

        String plotId = args[1];
        Plot plot = plugin.getPlotManager().getPlot(plotId);

        if (plot == null) {
            plugin.getMessageUtil().error(sender, "Plot not found!");
            return;
        }

        try {
            double price = Double.parseDouble(args[2]);

            if (!Double.isFinite(price) || price < 0) {
                plugin.getMessageUtil().error(sender, "Price must be a valid positive number!");
                return;
            }

            plot.setPrice(price);
            plugin.getDataManager().saveData();
            plugin.getMessageUtil().success(sender, "Price for plot &6" + plotId + " &aset to: &e" + (int) price);

        } catch (NumberFormatException e) {
            plugin.getMessageUtil().error(sender, "Invalid price! Please enter a number.");
        }
    }

    private void cmdSign(CommandSender sender, String[] args) {
        if (!(sender instanceof Player)) {
            plugin.getMessageUtil().error(sender, "Only players can use this command!");
            return;
        }

        Player player = (Player) sender;
        String plotId;

        if (args.length >= 2) {
            plotId = args[1];
        } else {
            plotId = plugin.getSelectionManager().getSelectedPlot(player);
            if (plotId == null) {
                plugin.getMessageUtil().error(player, "Usage: /pl sign [plotid]");
                plugin.getMessageUtil().info(player, "Either specify plot ID or select one with /pl select <plotid>");
                return;
            }
        }

        Plot plot = plugin.getPlotManager().getPlot(plotId);

        if (plot == null) {
            plugin.getMessageUtil().error(player, "Plot not found: " + plotId);
            return;
        }

        ItemStack sign = new ItemStack(Material.OAK_SIGN);
        ItemMeta meta = sign.getItemMeta();
        meta.displayName(LegacyComponentSerializer.legacyAmpersand().deserialize("&6PlotsLone Sign"));

        List<Component> lore = new ArrayList<>();
        lore.add(LegacyComponentSerializer.legacyAmpersand().deserialize("&7Plot: &e" + plotId));
        lore.add(LegacyComponentSerializer.legacyAmpersand().deserialize("&7Place to create info sign"));
        meta.lore(lore);
        meta.getPersistentDataContainer().set(new NamespacedKey(plugin, "plot-sign"), PersistentDataType.STRING, plotId);

        sign.setItemMeta(meta);
        player.getInventory().addItem(sign);

        plugin.getMessageUtil().success(player, "Plot sign for &6" + plotId + " &aadded to your inventory! Place it anywhere.");
    }

    private void cmdRemove(CommandSender sender, String[] args) {
        if (args.length < 2) {
            plugin.getMessageUtil().error(sender, "Usage: /pl remove <plotid>");
            return;
        }

        String plotId = args[1];
        Plot plot = plugin.getPlotManager().getPlot(plotId);

        if (plot == null) {
            plugin.getMessageUtil().error(sender, "Plot not found!");
            return;
        }

        if (plot.isOwned()) {
            Player owner = Bukkit.getPlayer(plot.getOwner());
            if (owner != null && owner.isOnline()) {
                plugin.getMessageUtil().error(owner, "Your plot &6" + plotId + " &chas been removed by an administrator!");
            }
        }
        boolean success = plugin.getPlotManager().removePlot(plotId);

        if (success) {
            plugin.getVisitorTracker().clearPlotData(plotId);
            plugin.getRatingManager().clearPlotRatings(plotId);
            plugin.getDataManager().saveData();
            plugin.getMessageUtil().success(sender, "Plot &6" + plotId + " &ahas been removed!");
        } else {
            plugin.getLogger().warning("Failed to remove plot: " + plotId);
            plugin.getMessageUtil().error(sender, "Failed to remove plot!");
        }
    }

    private void cmdTakeOwnership(CommandSender sender, String[] args) {
        if (args.length < 2) {
            plugin.getMessageUtil().error(sender, "Usage: /pl takeownership <plotid> [clear]");
            return;
        }

        String plotId = args[1];
        Plot plot = plugin.getPlotManager().getPlot(plotId);

        if (plot == null) {
            plugin.getMessageUtil().error(sender, "Plot not found!");
            return;
        }

        if (args.length >= 3 && args[2].equalsIgnoreCase("clear")) {
            if (!plot.isOwned()) {
                plugin.getMessageUtil().error(sender, "This plot has no owner!");
                return;
            }

            UUID oldOwner = plot.getOwner();
            Player oldOwnerPlayer = Bukkit.getPlayer(oldOwner);

            plot.removeOwner();
            plugin.getPlotManager().updateRegionMembers(plot);
            plugin.getDataManager().saveData();

            if (oldOwnerPlayer != null && oldOwnerPlayer.isOnline()) {
                plugin.getMessageUtil().error(oldOwnerPlayer, "Your ownership of plot &6" + plotId + " &chas been removed by an administrator!");
            } else {
                ExpirationTask.PlayerJoinListener.addPendingNotification(oldOwner,
                        "Your ownership of plot &6" + plotId + " &cwas removed by an administrator!");
            }

            plugin.getMessageUtil().success(sender, "Removed ownership of plot &6" + plotId);
            return;
        }

        if (!(sender instanceof Player)) {
            plugin.getMessageUtil().error(sender, "Console must use /pl setowner <plotid> <player> or /pl takeownership <plotid> clear");
            return;
        }

        Player newOwner = (Player) sender;
        UUID oldOwner = plot.getOwner();
        plot.removeOwner();
        plot.setOwner(newOwner.getUniqueId());

        int defaultTime = plugin.getConfig().getInt("plot.default-time", 24);
        plot.setTime(defaultTime);
        plugin.getPlotManager().updateRegionMembers(plot);
        plugin.getDataManager().saveData();

        if (oldOwner != null && !oldOwner.equals(newOwner.getUniqueId())) {
            Player oldOwnerPlayer = Bukkit.getPlayer(oldOwner);
            if (oldOwnerPlayer != null && oldOwnerPlayer.isOnline()) {
                plugin.getMessageUtil().error(oldOwnerPlayer, "Your ownership of plot &6" + plotId + " &chas been taken by an administrator!");
            } else {
                ExpirationTask.PlayerJoinListener.addPendingNotification(oldOwner,
                        "Your ownership of plot &6" + plotId + " &cwas taken by an administrator!");
            }
        }

        plugin.getMessageUtil().success(sender, "You are now the owner of plot &6" + plotId);
    }

    private void cmdSetOwner(CommandSender sender, String[] args) {
        if (args.length < 3) {
            plugin.getMessageUtil().error(sender, "Usage: /pl setowner <plotid> <player>");
            return;
        }

        String plotId = args[1];
        Plot plot = plugin.getPlotManager().getPlot(plotId);

        if (plot == null) {
            plugin.getMessageUtil().error(sender, "Plot not found!");
            return;
        }

        OfflinePlayer newOwner = Bukkit.getOfflinePlayer(args[2]);

        if (!newOwner.hasPlayedBefore() && !newOwner.isOnline()) {
            plugin.getMessageUtil().error(sender, "Player not found: " + args[2]);
            return;
        }

        UUID oldOwnerId = plot.getOwner();

        if (plot.isOwned()) {
            Player oldOwnerPlayer = Bukkit.getPlayer(oldOwnerId);
            if (oldOwnerPlayer != null && oldOwnerPlayer.isOnline()) {
                plugin.getMessageUtil().error(oldOwnerPlayer, "Your ownership of plot &6" + plotId + " &chas been transferred!");
            } else if (oldOwnerId != null) {
                ExpirationTask.PlayerJoinListener.addPendingNotification(oldOwnerId,
                        "Your ownership of plot &6" + plotId + " &cwas transferred!");
            }
        }

        plot.removeOwner();
        plot.setOwner(newOwner.getUniqueId());

        int defaultTime = plugin.getConfig().getInt("plot.default-time", 24);
        plot.setTime(defaultTime);

        plugin.getPlotManager().updateRegionMembers(plot);
        plugin.getDataManager().saveData();

        if (newOwner.isOnline()) {
            plugin.getMessageUtil().success((Player) newOwner,
                    "You have been set as the owner of plot &6" + plotId + " &aby an administrator!");
        } else {
            ExpirationTask.PlayerJoinListener.addPendingNotification(newOwner.getUniqueId(),
                    "You have been set as the owner of plot &6" + plotId + " &aby an administrator!");
        }

        plugin.getMessageUtil().success(sender, "Set " + newOwner.getName() + " as owner of plot &6" + plotId);
    }

    private void cmdBuy(CommandSender sender, String[] args) {
        if (!(sender instanceof Player)) {
            plugin.getMessageUtil().error(sender, "Only players can use this command!");
            return;
        }

        if (args.length < 2) {
            plugin.getMessageUtil().error(sender, "Usage: /pl buy <plotid>");
            return;
        }

        Player player = (Player) sender;
        String plotId = args[1];
        if (plotId.equalsIgnoreCase("cancel")) {
            confirmations.remove(player.getUniqueId());
            plugin.getMessageUtil().info(player, "Cancelled plot purchase.");
            return;
        }

        Plot plot = plugin.getPlotManager().getPlot(plotId);

        if (plot == null) {
            plugin.getMessageUtil().error(player, "Plot not found!");
            return;
        }

        if (plot.getPrice() == -1) {
            plugin.getMessageUtil().error(player, "This plot's price has not been set yet!");
            return;
        }

        if (plot.getCurrency() == null) {
            plugin.getMessageUtil().error(player, "This plot has no currency set!");
            return;
        }

        if (!confirmations.containsKey(player.getUniqueId()) ||
                !confirmations.get(player.getUniqueId()).equals(plotId)) {

            if (plot.isOwned() && plot.isOwner(player.getUniqueId())) {
                int maxTime = plugin.getConfig().getInt("plot.max-time", 72);
                long currentHours = plot.getTimeRemaining() / (60L * 60L * 1000L);

                if (currentHours >= maxTime) {
                    plugin.getMessageUtil().error(player, "This plot has reached maximum time! (" + maxTime + " hours)");
                    return;
                }

                int defaultTime = plugin.getConfig().getInt("plot.default-time", 24);
                long newHours = Math.min(currentHours + defaultTime, maxTime);

                plugin.getMessageUtil().warning(player, "You already own this plot!");
                plugin.getMessageUtil().info(player, "Current time: &e" + TimeUtil.formatTime(plot.getTimeRemaining()));
                plugin.getMessageUtil().info(player, "New time will be: &e" + (newHours) + " hours");
                plugin.getMessageUtil().info(player, "Price: &e" + (int) plot.getPrice() + " " +
                        plugin.getCurrencyManager().getCurrencyName(plot.getCurrency()));
                plugin.getMessageUtil().warning(player, "Run &6/pl buy " + plotId + " &eagain to confirm!");

            } else if (plot.isOwned()) {
                plugin.getMessageUtil().error(player, "This plot is already owned by another player!");
                return;
            } else {
                plugin.getMessageUtil().info(player, "Plot: &6" + plotId);
                plugin.getMessageUtil().info(player, "Price: &e" + (int) plot.getPrice() + " " +
                        plugin.getCurrencyManager().getCurrencyName(plot.getCurrency()));
                plugin.getMessageUtil().warning(player, "Run &6/pl buy " + plotId + " &eagain to confirm!");
            }

            confirmations.put(player.getUniqueId(), plotId);

            Bukkit.getScheduler().runTaskLater(plugin, () -> {
                if (confirmations.get(player.getUniqueId()) != null &&
                        confirmations.get(player.getUniqueId()).equals(plotId)) {
                    confirmations.remove(player.getUniqueId());
                }
            }, 20L * 10L);

            return;
        }

        confirmations.remove(player.getUniqueId());

        if (!plugin.getCurrencyManager().hasEnoughCurrency(player, plot.getCurrency(), plot.getPrice())) {
            plugin.getMessageUtil().error(player, "You don't have enough currency!");
            int amountPerPurchase = plugin.getConfig().getInt("currency.amount-per-purchase", 1);
            int totalNeeded = (int) Math.ceil(plot.getPrice() * amountPerPurchase);
            plugin.getMessageUtil().info(player, "Required: &e" + totalNeeded + " " +
                    plugin.getCurrencyManager().getCurrencyName(plot.getCurrency()));
            return;
        }

        if (plot.isOwned() && plot.isOwner(player.getUniqueId())) {
            int defaultTime = plugin.getConfig().getInt("plot.default-time", 24);
            int maxTime = plugin.getConfig().getInt("plot.max-time", 72);
            long currentHours = plot.getTimeRemaining() / (60L * 60L * 1000L);
            long hoursToAdd = Math.min(defaultTime, maxTime - currentHours);

            if (hoursToAdd <= 0) {
                plugin.getMessageUtil().error(player, "Cannot add more time!");
                return;
            }

            plugin.getCurrencyManager().removeCurrency(player, plot.getCurrency(), plot.getPrice());
            plot.addTime((int) hoursToAdd);
            plugin.getPlotManager().updateRegionMembers(plot);
            plugin.getDataManager().saveData();

            plugin.getMessageUtil().success(player, "Added &6" + hoursToAdd + " hours &ato plot: " + plotId);
            plugin.getMessageUtil().info(player, "New expiration: &e" + TimeUtil.formatTime(plot.getTimeRemaining()));

        } else {
            plugin.getCurrencyManager().removeCurrency(player, plot.getCurrency(), plot.getPrice());

            plot.setOwner(player.getUniqueId());
            int defaultTime = plugin.getConfig().getInt("plot.default-time", 24);
            plot.setTime(defaultTime);

            plugin.getPlotManager().updateRegionMembers(plot);
            plugin.getDataManager().saveData();

            plugin.getMessageUtil().success(player, "You have purchased plot: &6" + plotId);
            plugin.getMessageUtil().info(player, "Duration: &e" + defaultTime + " hours");
            plugin.getMessageUtil().info(player, "You can now build in this plot!");
        }
    }

    private void cmdMembers(CommandSender sender, String[] args) {
        if (!(sender instanceof Player)) {
            plugin.getMessageUtil().error(sender, "Only players can use this command!");
            return;
        }

        if (args.length < 2) {
            plugin.getMessageUtil().error(sender, "Usage: /pl members <plotid>");
            return;
        }

        Player player = (Player) sender;
        String plotId = args[1];
        if (plotId.equalsIgnoreCase("cancel") || (args.length >= 3 && args[2].equalsIgnoreCase("cancel"))) {
            plugin.getMessageUtil().info(player, "Cancelled plot disband.");
            return;
        }

        Plot plot = plugin.getPlotManager().getPlot(plotId);

        if (plot == null) {
            plugin.getMessageUtil().error(player, "Plot not found!");
            return;
        }

        if (!plot.isOwner(player.getUniqueId())) {
            plugin.getMessageUtil().error(player, "You must be the owner to manage members!");
            return;
        }

        memberGUI.openGUI(player, plot);
    }

    private void cmdDisband(CommandSender sender, String[] args) {
        if (!(sender instanceof Player)) {
            plugin.getMessageUtil().error(sender, "Only players can use this command!");
            return;
        }

        if (args.length < 2) {
            plugin.getMessageUtil().error(sender, "Usage: /pl disband <plotid> [confirm]");
            return;
        }

        Player player = (Player) sender;
        String plotId = args[1];
        Plot plot = plugin.getPlotManager().getPlot(plotId);

        if (plot == null) {
            plugin.getMessageUtil().error(player, "Plot not found!");
            return;
        }

        if (!plot.isOwner(player.getUniqueId()) && !player.hasPermission("plotslone.admin")) {
            plugin.getMessageUtil().error(player, "You must be the owner to disband this plot!");
            return;
        }

        if (args.length < 3 || !args[2].equalsIgnoreCase("confirm")) {
            plugin.getMessageUtil().warning(player, "Are you sure you want to disband plot &6" + plotId + "&e?");
            plugin.getMessageUtil().info(player, "This will remove your ownership and all members!");

            double refundPercentage = plugin.getConfig().getDouble("plot.refund-percentage", 0);
            if (refundPercentage > 0) {
                long remainingHours = plot.getTimeRemaining() / (60L * 60L * 1000L);
                int defaultTime = plugin.getConfig().getInt("plot.default-time", 24);
                double refundAmount = (remainingHours / (double) defaultTime) * plot.getPrice() * (refundPercentage / 100.0);

                if (refundAmount > 0) {
                    plugin.getMessageUtil().info(player, "Refund: &e" + (int) Math.round(refundAmount) + " " +
                            plugin.getCurrencyManager().getCurrencyName(plot.getCurrency()));
                }
            }

            plugin.getMessageUtil().warning(player, "Run &6/pl disband " + plotId + " confirm &eto proceed, or &6/pl disband " + plotId + " cancel &eto cancel.");
            return;
        }

        double refundPercentage = plugin.getConfig().getDouble("plot.refund-percentage", 0);
        if (refundPercentage > 0 && plot.isOwned()) {
            long remainingHours = plot.getTimeRemaining() / (60L * 60L * 1000L);
            int defaultTime = plugin.getConfig().getInt("plot.default-time", 24);
            double refundAmount = (remainingHours / (double) defaultTime) * plot.getPrice() * (refundPercentage / 100.0);

            if (refundAmount > 0) {
                Player refundPlayer = plot.isOwner(player.getUniqueId()) ? player : Bukkit.getPlayer(plot.getOwner());
                if (refundPlayer != null && refundPlayer.isOnline()) {
                    plugin.getCurrencyManager().giveRefund(refundPlayer, plot.getCurrency(), refundAmount);
                    plugin.getMessageUtil().success(refundPlayer, "Refunded: &e" + (int) Math.round(refundAmount) + " " +
                            plugin.getCurrencyManager().getCurrencyName(plot.getCurrency()));
                }
            }
        }

        plugin.getVisitorTracker().clearPlotData(plotId);
        plugin.getRatingManager().clearPlotRatings(plotId);
        plugin.getPlotManager().removePlot(plotId);
        plugin.getDataManager().saveData();

        plugin.getMessageUtil().success(player, "Plot &6" + plotId + " &ahas been disbanded and removed!");
        plugin.getMessageUtil().info(player, "The plot ID is now available for new plots.");
    }

    private void cmdInfo(CommandSender sender, String[] args) {
        if (args.length < 2) {
            plugin.getMessageUtil().error(sender, "Usage: /pl info <plotid>");
            return;
        }

        String plotId = args[1];
        Plot plot = plugin.getPlotManager().getPlot(plotId);

        if (plot == null) {
            plugin.getMessageUtil().error(sender, "Plot not found!");
            return;
        }

        plugin.getMessageUtil().sendRaw(sender, "&6&l========== Plot Info: " + plotId + " ==========");

        if (plot.isOwned()) {
            OfflinePlayer owner = Bukkit.getOfflinePlayer(plot.getOwner());
            plugin.getMessageUtil().sendRaw(sender, "&eOwner: &f" + (owner.getName() != null ? owner.getName() : "Unknown"));
            plugin.getMessageUtil().sendRaw(sender, "&eTime Remaining: &f" + TimeUtil.formatTime(plot.getTimeRemaining()));
        } else {
            plugin.getMessageUtil().sendRaw(sender, "&eOwner: &cNone (Available for purchase)");
        }

        String priceStr = plot.getPrice() == -1 ? "Not Set" : String.valueOf((int) plot.getPrice());
        String currencyName = plugin.getCurrencyManager().getCurrencyName(plot.getCurrency());
        plugin.getMessageUtil().sendRaw(sender, "&ePrice: &f" + priceStr + " " + currencyName);

        if (plot.getMembers().isEmpty()) {
            plugin.getMessageUtil().sendRaw(sender, "&eMembers: &7None");
        } else {
            plugin.getMessageUtil().sendRaw(sender, "&eMembers:");
            for (UUID memberUUID : plot.getMembers()) {
                OfflinePlayer member = Bukkit.getOfflinePlayer(memberUUID);
                plugin.getMessageUtil().sendRaw(sender, "&7  - &f" + (member.getName() != null ? member.getName() : "Unknown"));
            }
        }

        plugin.getMessageUtil().sendRaw(sender, "&eWorld: &f" + plot.getWorldName());
        plugin.getMessageUtil().sendRaw(sender, "&eCoordinates: &f(" + plot.getMinX() + ", " + plot.getMinZ() + ") to (" + plot.getMaxX() + ", " + plot.getMaxZ() + ")");
        plugin.getMessageUtil().sendRaw(sender, "&6&l" + "=".repeat(40));
    }

    private void cmdList(CommandSender sender, String[] args) {
        Collection<Plot> plots = plugin.getPlotManager().getPlots();

        if (plots.isEmpty()) {
            plugin.getMessageUtil().info(sender, "No plots have been created yet!");
            return;
        }

        plugin.getMessageUtil().sendRaw(sender, "&6&l========== Plot List ==========");

        for (Plot plot : plots) {
            String ownerStr;
            if (plot.isOwned()) {
                OfflinePlayer owner = Bukkit.getOfflinePlayer(plot.getOwner());
                ownerStr = "&a" + (owner.getName() != null ? owner.getName() : "Unknown");
            } else {
                ownerStr = "&cAvailable";
            }

            plugin.getMessageUtil().sendRaw(sender, "&6" + plot.getPlotId() + " &7- Owner: " + ownerStr);
        }

        plugin.getMessageUtil().sendRaw(sender, "&6&l" + "=".repeat(32));
    }

    private void cmdBorder(CommandSender sender, String[] args) {
        if (!(sender instanceof Player)) {
            plugin.getMessageUtil().error(sender, "Only players can use this command!");
            return;
        }

        Player player = (Player) sender;

        if (args.length >= 2 && player.hasPermission("plotslone.command.border.others")) {
            String plotId = args[1];
            Plot plot = plugin.getPlotManager().getPlot(plotId);

            if (plot == null) {
                plugin.getMessageUtil().error(player, "Plot not found!");
                return;
            }

            long cooldown = plugin.getBorderManager().getRemainingCooldown(player);
            if (cooldown > 0 && !player.hasPermission("plotslone.bypass.cooldown")) {
                plugin.getMessageUtil().error(player, "Please wait " + cooldown + " seconds before toggling borders again!");
                return;
            }

            boolean enabled = plugin.getBorderManager().toggleBorder(player, plotId);

            if (enabled) {
                plugin.getMessageUtil().success(player, "Border enabled for plot: &6" + plotId);
            } else {
                plugin.getMessageUtil().success(player, "Border disabled for plot: &6" + plotId);
            }

            return;
        }

        long cooldown = plugin.getBorderManager().getRemainingCooldown(player);
        if (cooldown > 0 && !player.hasPermission("plotslone.bypass.cooldown")) {
            plugin.getMessageUtil().error(player, "Please wait " + cooldown + " seconds before toggling borders again!");
            return;
        }

        boolean enabled = plugin.getBorderManager().toggleAllBorders(player);

        if (enabled) {
            plugin.getMessageUtil().success(player, "Plot borders enabled!");
        } else {
            plugin.getMessageUtil().success(player, "Plot borders disabled!");
        }
    }

    private void cmdBiome(CommandSender sender, String[] args) {
        if (!(sender instanceof Player)) {
            plugin.getMessageUtil().error(sender, "Only players can use this command!");
            return;
        }

        if (args.length < 3) {
            plugin.getMessageUtil().error(sender, "Usage: /pl biome <plotid> <biome>");
            return;
        }

        Player player = (Player) sender;
        String plotId = args[1];
        Plot plot = plugin.getPlotManager().getPlot(plotId);

        if (plot == null) {
            plugin.getMessageUtil().error(player, "Plot not found!");
            return;
        }

        if (!plot.isOwner(player.getUniqueId())) {
            plugin.getMessageUtil().error(player, "You must be the owner to change the biome!");
            return;
        }

        NamespacedKey biomeKey = NamespacedKey.minecraft(args[2].toLowerCase(Locale.ROOT));
        Biome biome = Registry.BIOME.get(biomeKey);
        if (biome == null) {
            plugin.getMessageUtil().error(player, "Invalid biome! Examples: plains, desert, forest, taiga");
            return;
        }

        org.bukkit.World world = Bukkit.getWorld(plot.getWorldName());
        if (world == null) {
            plugin.getMessageUtil().error(player, "World not found!");
            return;
        }

        plugin.getMessageUtil().info(player, "Changing biome... This may take a moment.");

        final Biome finalBiome = biome;
        Bukkit.getScheduler().runTaskAsynchronously(plugin, () -> {
            for (int x = plot.getMinX(); x <= plot.getMaxX(); x++) {
                for (int z = plot.getMinZ(); z <= plot.getMaxZ(); z++) {
                    for (int y = world.getMinHeight(); y <= world.getMaxHeight(); y += 4) {
                        world.setBiome(x, y, z, finalBiome);
                    }
                }
            }

            Bukkit.getScheduler().runTask(plugin, () -> {
                String biomeName = finalBiome.getKey().getKey();
                plugin.getMessageUtil().success(player, "Biome changed to &6" + biomeName + " &afor plot: " + plotId);
                plugin.getMessageUtil().info(player, "You may need to rejoin for changes to fully appear.");
            });
        });
    }

    private void cmdTp(CommandSender sender, String[] args) {
        boolean hasBypassPermission = sender.hasPermission("plotslone.bypass.tp");

        if (!hasBypassPermission && !plugin.getConfig().getBoolean("teleport.enable-tp", true)) {
            plugin.getMessageUtil().error(sender, "Teleportation is disabled!");
            return;
        }

        if (!(sender instanceof Player)) {
            plugin.getMessageUtil().error(sender, "Only players can use this command!");
            return;
        }

        if (args.length < 2) {
            plugin.getMessageUtil().error(sender, "Usage: /pl tp <plotid>");
            return;
        }

        Player player = (Player) sender;
        String plotId = args[1];
        Plot plot = plugin.getPlotManager().getPlot(plotId);

        if (plot == null) {
            plugin.getMessageUtil().error(player, "Plot not found!");
            return;
        }

        if (!plot.hasAccess(player.getUniqueId()) && !player.hasPermission("plotslone.bypass.access")) {
            plugin.getMessageUtil().error(player, "You don't have access to this plot!");
            return;
        }

        org.bukkit.World world = Bukkit.getWorld(plot.getWorldName());
        if (world == null) {
            plugin.getMessageUtil().error(player, "World not found!");
            return;
        }

        Location destination;
        if (plot.getHomeLocation() != null) {
            destination = plot.getHomeLocation();
        } else {
            destination = plot.getCenterLocation(world);
        }

        int delay = plugin.getConfig().getInt("teleport.tp-delay", 5);

        plugin.getMessageUtil().info(player, "Teleporting in " + delay + " seconds... Don't move!");

        teleportLocations.put(player.getUniqueId(), player.getLocation().clone());

        int taskId = Bukkit.getScheduler().runTaskLater(plugin, () -> {
            if (plugin.getConfig().getBoolean("teleport.cancel-on-move", true) && !player.hasPermission("plotslone.bypass.cooldown")) {
                Location oldLoc = teleportLocations.get(player.getUniqueId());
                if (oldLoc != null && oldLoc.distance(player.getLocation()) > 0.5) {
                    plugin.getMessageUtil().error(player, "Teleport cancelled! You moved!");
                    teleportTasks.remove(player.getUniqueId());
                    teleportLocations.remove(player.getUniqueId());
                    return;
                }
            }

            player.teleport(destination);
            plugin.getMessageUtil().success(player, "Teleported to plot: &6" + plotId);
            plugin.getVisitorTracker().logVisit(plotId, player);
            plugin.getDataManager().saveData();

            teleportTasks.remove(player.getUniqueId());
            teleportLocations.remove(player.getUniqueId());
        }, 20L * delay).getTaskId();

        teleportTasks.put(player.getUniqueId(), (long) taskId);
    }

    private void cmdSetHome(CommandSender sender, String[] args) {
        if (!plugin.getConfig().getBoolean("teleport.enable-sethome", true)) {
            plugin.getMessageUtil().error(sender, "Set home is disabled!");
            return;
        }

        if (!(sender instanceof Player)) {
            plugin.getMessageUtil().error(sender, "Only players can use this command!");
            return;
        }

        if (args.length < 2) {
            plugin.getMessageUtil().error(sender, "Usage: /pl sethome <plotid>");
            return;
        }

        Player player = (Player) sender;
        String plotId = args[1];
        Plot plot = plugin.getPlotManager().getPlot(plotId);

        if (plot == null) {
            plugin.getMessageUtil().error(player, "Plot not found!");
            return;
        }

        if (!plot.isOwner(player.getUniqueId())) {
            plugin.getMessageUtil().error(player, "You must be the owner to set the home location!");
            return;
        }

        if (!plot.contains(player.getLocation())) {
            plugin.getMessageUtil().error(player, "You must be standing inside the plot to set home!");
            return;
        }

        plot.setHomeLocation(player.getLocation().clone());
        plugin.getDataManager().saveData();
        plugin.getMessageUtil().success(player, "Home location set for plot: &6" + plotId);
    }

    private void cmdHome(CommandSender sender, String[] args) {
        boolean hasBypassPermission = sender.hasPermission("plotslone.bypass.home");

        if (!hasBypassPermission && !plugin.getConfig().getBoolean("teleport.enable-home", true)) {
            plugin.getMessageUtil().error(sender, "Home teleportation is disabled!");
            return;
        }

        if (!(sender instanceof Player)) {
            plugin.getMessageUtil().error(sender, "Only players can use this command!");
            return;
        }

        if (args.length < 2) {
            plugin.getMessageUtil().error(sender, "Usage: /pl home <plotid>");
            return;
        }

        Player player = (Player) sender;
        String plotId = args[1];
        Plot plot = plugin.getPlotManager().getPlot(plotId);

        if (plot == null) {
            plugin.getMessageUtil().error(player, "Plot not found!");
            return;
        }

        if (!plot.hasAccess(player.getUniqueId()) && !player.hasPermission("plotslone.bypass.access")) {
            plugin.getMessageUtil().error(player, "You don't have access to this plot!");
            return;
        }

        if (plot.getHomeLocation() == null) {
            plugin.getMessageUtil().error(player, "This plot has no home location set!");
            plugin.getMessageUtil().info(player, "The owner can set one with: &6/pl sethome " + plotId);
            return;
        }
        if (!plot.contains(player.getLocation())) {
            plugin.getMessageUtil().error(player, "You must be inside the plot to use /pl home!");
            plugin.getMessageUtil().info(player, "Use &6/pl tp " + plotId + " &7to teleport to the plot first.");
            return;
        }

        int delay = plugin.getConfig().getInt("teleport.home-delay", 3);

        plugin.getMessageUtil().info(player, "Teleporting to plot home in " + delay + " seconds... Don't move!");

        teleportLocations.put(player.getUniqueId(), player.getLocation().clone());

        int taskId = Bukkit.getScheduler().runTaskLater(plugin, () -> {
            if (plugin.getConfig().getBoolean("teleport.cancel-on-move", true) && !player.hasPermission("plotslone.bypass.cooldown")) {
                Location oldLoc = teleportLocations.get(player.getUniqueId());
                if (oldLoc != null && oldLoc.distance(player.getLocation()) > 0.5) {
                    plugin.getMessageUtil().error(player, "Teleport cancelled! You moved!");
                    teleportTasks.remove(player.getUniqueId());
                    teleportLocations.remove(player.getUniqueId());
                    return;
                }
            }

            player.teleport(plot.getHomeLocation());
            plugin.getMessageUtil().success(player, "Teleported to plot home: &6" + plotId);
            teleportTasks.remove(player.getUniqueId());
            teleportLocations.remove(player.getUniqueId());
        }, 20L * delay).getTaskId();

        teleportTasks.put(player.getUniqueId(), (long) taskId);
    }

    private void cmdVisitors(CommandSender sender, String[] args) {
        if (args.length < 2) {
            plugin.getMessageUtil().error(sender, "Usage: /pl visitors <plotid>");
            return;
        }

        String plotId = args[1];
        Plot plot = plugin.getPlotManager().getPlot(plotId);

        if (plot == null) {
            plugin.getMessageUtil().error(sender, "Plot not found!");
            return;
        }

        int totalVisits = plugin.getVisitorTracker().getTotalVisits(plotId);
        int uniqueVisitors = plugin.getVisitorTracker().getUniqueVisitors(plotId);
        List<VisitorTracker.VisitorEntry> recentVisitors = plugin.getVisitorTracker().getRecentVisitors(plotId);

        plugin.getMessageUtil().sendRaw(sender, "&6&l========== Plot Visitors: " + plotId + " ==========");
        plugin.getMessageUtil().sendRaw(sender, "&eTotal Visits: &f" + totalVisits);
        plugin.getMessageUtil().sendRaw(sender, "&eUnique Visitors: &f" + uniqueVisitors);

        if (recentVisitors.isEmpty()) {
            plugin.getMessageUtil().sendRaw(sender, "&eRecent Visitors: &7None");
        } else {
            plugin.getMessageUtil().sendRaw(sender, "&eRecent Visitors:");
            for (VisitorTracker.VisitorEntry visitor : recentVisitors) {
                plugin.getMessageUtil().sendRaw(sender, "&7  - &f" + visitor.getName() + " &7(" + visitor.getTimeAgo() + ")");
            }
        }

        plugin.getMessageUtil().sendRaw(sender, "&6&l" + "=".repeat(45));
    }

    private void cmdRate(CommandSender sender, String[] args) {
        if (!(sender instanceof Player)) {
            plugin.getMessageUtil().error(sender, "Only players can rate plots!");
            return;
        }

        if (args.length < 3) {
            plugin.getMessageUtil().error(sender, "Usage: /pl rate <plotid> <1-5>");
            return;
        }

        Player player = (Player) sender;
        String plotId = args[1];
        Plot plot = plugin.getPlotManager().getPlot(plotId);

        if (plot == null) {
            plugin.getMessageUtil().error(player, "Plot not found!");
            return;
        }

        if (plot.isOwner(player.getUniqueId())) {
            plugin.getMessageUtil().error(player, "You cannot rate your own plot!");
            return;
        }

        int rating;
        try {
            rating = Integer.parseInt(args[2]);
        } catch (NumberFormatException e) {
            plugin.getMessageUtil().error(player, "Rating must be a number between 1 and 5!");
            return;
        }

        if (rating < 1 || rating > 5) {
            plugin.getMessageUtil().error(player, "Rating must be between 1 and 5!");
            return;
        }

        if (plugin.getRatingManager().hasRated(plotId, player.getUniqueId())) {
            int oldRating = plugin.getRatingManager().getPlayerRating(plotId, player.getUniqueId());
            plugin.getMessageUtil().warning(player, "You already rated this plot " + oldRating + " stars. Your new rating: " + rating + " stars");
        }

        plugin.getRatingManager().ratePlot(plotId, player, rating);
        plugin.getDataManager().saveData();

        String stars = "⭐".repeat(rating) + "☆".repeat(5 - rating);
        plugin.getMessageUtil().success(player, "You rated plot &6" + plotId + "&a: " + stars);

        double avgRating = plugin.getRatingManager().getAverageRating(plotId);
        int ratingCount = plugin.getRatingManager().getRatingCount(plotId);
        String avgStars = plugin.getRatingManager().getStarDisplay(plotId);

        plugin.getMessageUtil().info(player, "Average rating: " + avgStars + " &7(" + String.format("%.1f", avgRating) + " from " + ratingCount + " ratings)");

        if (plot.isOwned()) {
            Player owner = Bukkit.getPlayer(plot.getOwner());
            if (owner != null && owner.isOnline() && !owner.equals(player)) {
                plugin.getMessageUtil().success(owner, player.getName() + " rated your plot &6" + plotId + "&a: " + stars);
            }
        }
    }

    private void cmdTopPlots(CommandSender sender, String[] args) {
        List<Map.Entry<String, RatingManager.PlotRatingData>> topPlots = plugin.getRatingManager().getTopRatedPlots(10);

        if (topPlots.isEmpty()) {
            plugin.getMessageUtil().info(sender, "No plots have been rated yet!");
            plugin.getMessageUtil().info(sender, "Use &6/pl rate <plotid> <1-5> &7to rate a plot!");
            return;
        }

        plugin.getMessageUtil().sendRaw(sender, "&6&l========== Top Rated Plots ==========");

        int rank = 1;
        for (Map.Entry<String, RatingManager.PlotRatingData> entry : topPlots) {
            String plotId = entry.getKey();
            RatingManager.PlotRatingData data = entry.getValue();

            double avgRating = data.getAverageRating();
            int count = data.getRatingCount();
            String stars = plugin.getRatingManager().getStarDisplay(plotId);

            Plot plot = plugin.getPlotManager().getPlot(plotId);
            String ownerName = "Unknown";
            if (plot != null && plot.isOwned()) {
                OfflinePlayer owner = Bukkit.getOfflinePlayer(plot.getOwner());
                ownerName = owner.getName() != null ? owner.getName() : "Unknown";
            }

            plugin.getMessageUtil().sendRaw(sender, "&e#" + rank + " &6" + plotId + " &7by &f" + ownerName);
            plugin.getMessageUtil().sendRaw(sender, "    " + stars + " &7(" + String.format("%.1f", avgRating) + " from " + count + " ratings)");

            rank++;
        }

        plugin.getMessageUtil().sendRaw(sender, "&6&l" + "=".repeat(38));
    }

    private void cmdPvp(CommandSender sender, String[] args) {
        if (!(sender instanceof Player)) {
            plugin.getMessageUtil().error(sender, "Only players can use this command!");
            return;
        }
        if (args.length < 2) {
            plugin.getMessageUtil().error(sender, "Usage: /pl pvp [plotid] <on|off>");
            return;
        }

        Player player = (Player) sender;
        String plotId;
        String mode;
        if (args.length >= 3) {
            plotId = args[1];
            mode = args[2].toLowerCase(Locale.ROOT);
        } else {
            Plot currentPlot = plugin.getPlotManager().getPlotAt(player.getLocation());
            if (currentPlot == null) {
                plugin.getMessageUtil().error(player, "Stand inside a plot or use /pl pvp <plotid> <on|off>");
                return;
            }
            plotId = currentPlot.getPlotId();
            mode = args[1].toLowerCase(Locale.ROOT);
        }

        Plot plot = plugin.getPlotManager().getPlot(plotId);
        if (plot == null) {
            plugin.getMessageUtil().error(player, "Plot not found!");
            return;
        }
        if (!plot.isOwner(player.getUniqueId()) && !player.hasPermission("plotslone.admin")) {
            plugin.getMessageUtil().error(player, "You must be the owner to change PvP!");
            return;
        }

        boolean enable;
        if (mode.equals("on") || mode.equals("enable") || mode.equals("true")) {
            enable = true;
        } else if (mode.equals("off") || mode.equals("disable") || mode.equals("false")) {
            enable = false;
        } else {
            plugin.getMessageUtil().error(player, "Usage: /pl pvp [plotid] <on|off>");
            return;
        }

        plot.setPvpEnabled(enable);
        plugin.getPlotManager().updateRegionMembers(plot);
        plugin.getDataManager().saveData();
        plugin.getMessageUtil().success(player, "Plot PvP is now " + (enable ? "&aON" : "&cOFF") + " &7for &6" + plotId);
    }

}