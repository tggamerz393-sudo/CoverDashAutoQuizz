package com.coverdash.autoquiz.utils;

import com.coverdash.autoquiz.CoverDashAutoQuiz;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.minimessage.MiniMessage;
import org.bukkit.Bukkit;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import java.util.regex.Pattern;

public final class Utils {
    private static final MiniMessage MM = MiniMessage.miniMessage();
    private static final Pattern STRIP_COLOR_PATTERN = Pattern.compile("(?i)&[0-9A-FK-ORX]");

    private Utils() {}

    public static Component parseMiniMessage(String in) { return in == null ? Component.empty() : MM.deserialize(in); }

    public static void sendMessage(CommandSender sender, String msg) {
        if (msg == null || msg.isEmpty()) return;
        String prefix = CoverDashAutoQuiz.getInstance().getConfigManager().getMessage("prefix");
        sender.sendMessage(parseMiniMessage(prefix + msg));
    }

    public static void broadcast(String msg) {
        if (msg == null || msg.isEmpty()) return;
        String prefix = CoverDashAutoQuiz.getInstance().getConfigManager().getMessage("prefix");
        Component c = parseMiniMessage(prefix + msg);
        for (Player p : Bukkit.getOnlinePlayers()) p.sendMessage(c);
        Bukkit.getConsoleSender().sendMessage(c);
    }

    public static String stripColor(String input) {
        return input == null ? "" : STRIP_COLOR_PATTERN.matcher(input).replaceAll("");
    }
}