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
            List<String> commands = new ArrayList<>(Arrays.asList(
                    "help", "version", "buy", "members", "disband", "info", "list",
                    "border", "biome", "tp", "home", "sethome"
            ));

            if (sender.hasPermission("plotslone.admin")) {
                commands.addAll(Arrays.asList(
                        "setcurrency", "wand", "create", "select", "setprice",
                        "sign", "remove", "takeownership", "setowner", "debug"
                ));
            }

            return commands.stream()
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
                if ("confirm".startsWith(args[2].toLowerCase())) {
                    return Arrays.asList("confirm");
                }
            }
            if (subCommand.equals("rate")) {
                return Arrays.asList("1", "2", "3", "4", "5");
            }
        }

        return completions;
    }
}