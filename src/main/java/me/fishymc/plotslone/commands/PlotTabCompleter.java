package me.fishymc.plotslone.commands;

import me.fishymc.plotslone.PlotsLone;
import me.fishymc.plotslone.data.Plot;
import org.bukkit.Bukkit;
import org.bukkit.block.Biome;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

public class PlotTabCompleter implements TabCompleter {
    private final PlotsLone plugin;

    public PlotTabCompleter(PlotsLone plugin) {
        this.plugin = plugin;
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String alias, String[] args) {
        List<String> completions = new ArrayList<>();

        if (args.length == 1) {
            addCommand(completions, sender, "help", "plotslone.command.help");
            addCommand(completions, sender, "version", "plotslone.command.version");
            addCommand(completions, sender, "buy", "plotslone.command.buy");
            addCommand(completions, sender, "members", "plotslone.command.members");
            addCommand(completions, sender, "disband", "plotslone.command.disband");
            addCommand(completions, sender, "info", "plotslone.command.info");
            addCommand(completions, sender, "list", "plotslone.command.list");
            addCommand(completions, sender, "border", "plotslone.command.border");
            addCommand(completions, sender, "biome", "plotslone.command.biome");
            addCommand(completions, sender, "tp", "plotslone.command.tp");
            addCommand(completions, sender, "home", "plotslone.command.home");
            addCommand(completions, sender, "sethome", "plotslone.command.sethome");
            addCommand(completions, sender, "pvp", "plotslone.command.pvp");
            addCommand(completions, sender, "visitors", "plotslone.command.visitors");
            addCommand(completions, sender, "rate", "plotslone.command.rate");
            addCommand(completions, sender, "topplots", "plotslone.command.topplots");
            addCommand(completions, sender, "setcurrency", "plotslone.command.setcurrency");
            addCommand(completions, sender, "wand", "plotslone.command.wand");
            addCommand(completions, sender, "create", "plotslone.command.create");
            addCommand(completions, sender, "select", "plotslone.command.select");
            addCommand(completions, sender, "setprice", "plotslone.command.setprice");
            addCommand(completions, sender, "sign", "plotslone.command.sign");
            addCommand(completions, sender, "remove", "plotslone.command.remove");
            addCommand(completions, sender, "takeownership", "plotslone.command.takeownership");
            addCommand(completions, sender, "takeowner", "plotslone.command.takeownership");
            addCommand(completions, sender, "setowner", "plotslone.command.setowner");

            return completions.stream()
                    .filter(cmd -> cmd.toLowerCase().startsWith(args[0].toLowerCase()))
                    .collect(Collectors.toList());
        }

        if (args.length == 2) {
            String subCommand = args[0].toLowerCase();
            if (subCommand.equals("buy") || subCommand.equals("members") ||
                    subCommand.equals("disband") || subCommand.equals("info") ||
                    subCommand.equals("select") || subCommand.equals("setprice") ||
                    subCommand.equals("remove") || subCommand.equals("takeownership") ||
                    subCommand.equals("setowner") || subCommand.equals("biome") ||
                    subCommand.equals("tp") || subCommand.equals("home") ||
                    subCommand.equals("sethome") || subCommand.equals("visitors") ||
                    subCommand.equals("pvp") ||
                    subCommand.equals("rate")) {

                return plugin.getPlotManager().getPlotIds().stream()
                        .filter(id -> id.toLowerCase().startsWith(args[1].toLowerCase()))
                        .collect(Collectors.toList());
            }
            if (subCommand.equals("border") && sender.hasPermission("plotslone.admin")) {
                return plugin.getPlotManager().getPlotIds().stream()
                        .filter(id -> id.toLowerCase().startsWith(args[1].toLowerCase()))
                        .collect(Collectors.toList());
            }
        }

        if (args.length == 3) {
            String subCommand = args[0].toLowerCase();
            if (subCommand.equals("biome")) {
                return Arrays.stream(Biome.values())
                        .map(Biome::name)
                        .filter(name -> name.toLowerCase().startsWith(args[2].toLowerCase()))
                        .collect(Collectors.toList());
            }
            if (subCommand.equals("setowner")) {
                return Bukkit.getOnlinePlayers().stream()
                        .map(Player::getName)
                        .filter(name -> name.toLowerCase().startsWith(args[2].toLowerCase()))
                        .collect(Collectors.toList());
            }
            if (subCommand.equals("disband")) {
                return Arrays.asList("confirm", "cancel").stream()
                        .filter(option -> option.startsWith(args[2].toLowerCase()))
                        .collect(Collectors.toList());
            }
            if (subCommand.equals("rate")) {
                return Arrays.asList("1", "2", "3", "4", "5");
            }
            if (subCommand.equals("pvp")) {
                return Arrays.asList("on", "off").stream()
                        .filter(option -> option.startsWith(args[2].toLowerCase()))
                        .collect(Collectors.toList());
            }
            if (subCommand.equals("takeownership") || subCommand.equals("takeowner")) {
                return Arrays.asList("clear").stream()
                        .filter(option -> option.startsWith(args[2].toLowerCase()))
                        .collect(Collectors.toList());
            }
        }

        return completions;
    }

    private void addCommand(List<String> completions, CommandSender sender, String command, String permission) {
        if (sender.hasPermission(permission)) {
            completions.add(command);
        }
    }
}
