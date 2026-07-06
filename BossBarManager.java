package com.coverdash.autoquiz.manager;

import com.coverdash.autoquiz.CoverDashAutoQuiz;
import com.coverdash.autoquiz.utils.Utils;
import net.kyori.adventure.bossbar.BossBar;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;

public class BossBarManager {
    private final CoverDashAutoQuiz plugin;
    private BossBar activeBar;

    public BossBarManager(CoverDashAutoQuiz plugin) { this.plugin = plugin; }

    public void showBossBar(String qText, float progress) {
        ConfigManager cm = plugin.getConfigManager();
        if (!cm.isBossBarEnabled()) return;

        String title = cm.getBossBarTitle().replace("%question%", qText);
        BossBar.Color color = BossBar.Color.YELLOW;
        BossBar.Overlay overlay = BossBar.Overlay.PROGRESS;

        if (activeBar == null) {
            activeBar = BossBar.bossBar(Utils.parseMiniMessage(title), progress, color, overlay);
        } else {
            activeBar.name(Utils.parseMiniMessage(title));
            activeBar.progress(progress);
        }
        for (Player p : Bukkit.getOnlinePlayers()) p.showBossBar(activeBar);
    }

    public void removeBossBar() {
        if (activeBar == null) return;
        for (Player p : Bukkit.getOnlinePlayers()) p.hideBossBar(activeBar);
        activeBar = null;
    }
}