package com.coverdash.autoquiz.manager;

import com.coverdash.autoquiz.CoverDashAutoQuiz;
import com.coverdash.autoquiz.utils.Utils;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;

public class ActionBarManager {
    private final CoverDashAutoQuiz plugin;

    public ActionBarManager(CoverDashAutoQuiz plugin) { this.plugin = plugin; }

    public void sendActionBarToAll(int timeLeft) {
        ConfigManager cm = plugin.getConfigManager();
        if (!cm.isActionBarEnabled()) return;
        String parsed = cm.getActionBarMessage().replace("%time%", String.valueOf(timeLeft));
        for (Player p : Bukkit.getOnlinePlayers()) p.sendActionBar(Utils.parseMiniMessage(parsed));
    }
}