package com.coverdash.autoquiz.manager;

import com.coverdash.autoquiz.CoverDashAutoQuiz;
import org.bukkit.Bukkit;
import org.bukkit.Sound;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.entity.Player;

public class SoundManager {
    private final CoverDashAutoQuiz plugin;

    public SoundManager(CoverDashAutoQuiz plugin) { this.plugin = plugin; }

    public void playSoundToAll(String pathSuffix) {
        FileConfiguration config = plugin.getFileManager().get("config.yml");
        String path = "sounds." + pathSuffix;
        if (!config.getBoolean(path + ".enabled", true)) return;
        String soundStr = config.getString(path + ".sound", "");
        if (soundStr.isEmpty()) return;

        try {
            Sound sound = Sound.valueOf(soundStr.toUpperCase());
            float vol = (float) config.getDouble(path + ".volume", 1.0);
            float pitch = (float) config.getDouble(path + ".pitch", 1.0);
            for (Player p : Bukkit.getOnlinePlayers()) p.playSound(p.getLocation(), sound, vol, pitch);
        } catch (IllegalArgumentException ignored) {}
    }
}