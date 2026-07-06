package com.coverdash.autoquiz.manager;

import com.coverdash.autoquiz.CoverDashAutoQuiz;
import me.clip.placeholderapi.expansion.PlaceholderExpansion;
import org.bukkit.OfflinePlayer;
import org.jetbrains.annotations.NotNull;

public class PlaceholderManager extends PlaceholderExpansion {
    private final CoverDashAutoQuiz plugin;

    public PlaceholderManager(CoverDashAutoQuiz plugin) { this.plugin = plugin; }

    @Override public @NotNull String getAuthor() { return "CoverDash"; }
    @Override public @NotNull String getIdentifier() { return "coverdashquiz"; }
    @Override public @NotNull String getVersion() { return plugin.getDescription().getVersion(); }
    @Override public boolean persist() { return true; }

    @Override
    public String onRequest(OfflinePlayer player, @NotNull String params) {
        if (player == null) return "";
        switch (params.toLowerCase()) {
            case "wins": return String.valueOf(plugin.getStatisticsManager().getWins(player.getUniqueId()));
            case "active": return String.valueOf(plugin.getQuizManager().isQuizRunning());
            case "active_question": return plugin.getQuizManager().isQuizRunning() ? plugin.getQuizManager().getActiveQuestion().getQuestionText() : "None";
            case "time_left": return plugin.getQuizManager().isQuizRunning() ? String.valueOf(plugin.getQuizManager().getTimeLeft()) : "0";
        }
        return null;
    }
}