package com.coverdash.autoquiz.manager;

import com.coverdash.autoquiz.CoverDashAutoQuiz;
import com.coverdash.autoquiz.listener.ChatListener;
import com.coverdash.autoquiz.listener.JoinListener;
import org.bukkit.Bukkit;

public class ListenerManager {
    private final CoverDashAutoQuiz plugin;

    public ListenerManager(CoverDashAutoQuiz plugin) { this.plugin = plugin; }

    public void registerListeners() {
        Bukkit.getPluginManager().registerEvents(new ChatListener(plugin), plugin);
        Bukkit.getPluginManager().registerEvents(new JoinListener(plugin), plugin);
    }
}