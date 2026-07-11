package me.fishymc.plotslone.utils;

import me.fishymc.plotslone.PlotsLone;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer;
import org.bukkit.command.CommandSender;

public class MessageUtil {
    private final PlotsLone plugin;
    private final String prefix;

    public MessageUtil(PlotsLone plugin) {
        this.plugin = plugin;
        this.prefix = colorize(plugin.getConfig().getString("messages.prefix", "&6&l[PlotsLone] &r"));
    }

    public void send(CommandSender sender, String message) {
        sender.sendMessage(Component.text(prefix + colorize(message)));
    }
    public void sendRaw(CommandSender sender, String message) {
        sender.sendMessage(Component.text(colorize(message)));
    }
    public String colorize(String message) {
        return message.replace("&", "§");
    }
    public void error(CommandSender sender, String message) {
        send(sender, "&c" + message);
    }
    public void success(CommandSender sender, String message) {
        send(sender, "&a" + message);
    }
    public void warning(CommandSender sender, String message) {
        send(sender, "&e" + message);
    }
    public void info(CommandSender sender, String message) {
        send(sender, "&7" + message);
    }
}