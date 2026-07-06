package com.coverdash.autoquiz.listener;

import com.coverdash.autoquiz.CoverDashAutoQuiz;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;

public class JoinListener implements Listener {
    private final CoverDashAutoQuiz plugin;

    public JoinListener(CoverDashAutoQuiz plugin) { this.plugin = plugin; }

    @EventHandler
    public void onPlayerJoin(PlayerJoinEvent event) {
        plugin.getStatisticsManager().forceUpdateUsername(event.getPlayer().getUniqueId(), event.getPlayer().getName());
    }
}