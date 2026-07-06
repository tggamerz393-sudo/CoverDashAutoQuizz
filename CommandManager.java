package com.coverdash.autoquiz.manager;

import com.coverdash.autoquiz.CoverDashAutoQuiz;
import com.coverdash.autoquiz.utils.Utils;
import org.bukkit.Bukkit;
import org.bukkit.OfflinePlayer;
import org.bukkit.command.*;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;
import java.util.*;

public class CommandManager implements CommandExecutor, TabCompleter {
    private final CoverDashAutoQuiz plugin;

    public CommandManager(CoverDashAutoQuiz plugin) { this.plugin = plugin; }

    @Override
    public boolean onCommand(@NotNull CommandSender sender, @NotNull Command cmd, @NotNull String label, @NotNull String[] args) {
        ConfigManager cm = plugin.getConfigManager();
        if (args.length == 0 || args[0].equalsIgnoreCase("help")) {
            for (String line : cm.getMessageList("help-menu")) Utils.sendMessage(sender, line);
            return true;
        }

        String sub = args[0].toLowerCase();
        switch (sub) {
            case "reload":
                if (!sender.hasPermission("coverdash.quiz.reload")) { Utils.sendMessage(sender, cm.getMessage("no-permission")); return true; }
                plugin.getConfigManager().reload();
                plugin.getQuizManager().getQuestionLoader().loadQuestions();
                plugin.getQuizManager().startScheduler();
                Utils.sendMessage(sender, cm.getMessage("reload-success"));
                break;
            case "start":
                if (!sender.hasPermission("coverdash.quiz.admin")) { Utils.sendMessage(sender, cm.getMessage("no-permission")); return true; }
                if (plugin.getQuizManager().startNewQuiz()) Utils.sendMessage(sender, cm.getMessage("quiz-forced"));
                else Utils.sendMessage(sender, cm.getMessage("quiz-already-running"));
                break;
            case "stop":
                if (!sender.hasPermission("coverdash.quiz.admin")) { Utils.sendMessage(sender, cm.getMessage("no-permission")); return true; }
                plugin.getQuizManager().stopCurrentQuiz(true);
                break;
            case "skip":
                if (!sender.hasPermission("coverdash.quiz.admin")) { Utils.sendMessage(sender, cm.getMessage("no-permission")); return true; }
                plugin.getQuizManager().skipCurrentQuestion();
                break;
            case "stats":
                String target = args.length > 1 ? args[1] : sender.getName();
                OfflinePlayer op = Bukkit.getOfflinePlayer(target);
                int wins = plugin.getStatisticsManager().getWins(op.getUniqueId());
                for (String line : cm.getMessageList("stats-format")) {
                    Utils.sendMessage(sender, line.replace("%player%", target).replace("%wins%", String.valueOf(wins)).replace("%last_active%", "Recently"));
                }
                break;
            case "top":
                Map<String, Integer> top = plugin.getStatisticsManager().getCachedLeaderboard(10);
                Utils.sendMessage(sender, cm.getMessage("top-header"));
                int rank = 1;
                for (Map.Entry<String, Integer> entry : top.entrySet()) {
                    Utils.sendMessage(sender, cm.getMessage("top-row").replace("%rank%", String.valueOf(rank)).replace("%player%", entry.getKey()).replace("%wins%", String.valueOf(entry.getValue())));
                    rank++;
                }
                Utils.sendMessage(sender, cm.getMessage("top-footer"));
                break;
        }
        return true;
    }

    @Override
    public List<String> onTabComplete(@NotNull CommandSender s, @NotNull Command c, @NotNull String a, @NotNull String[] args) {
        if (args.length == 1) return Arrays.asList("help", "stats", "top", "start", "stop", "skip", "reload");
        return Collections.emptyList();
    }
}