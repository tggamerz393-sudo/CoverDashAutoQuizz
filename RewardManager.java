package com.coverdash.autoquiz.manager;

import com.coverdash.autoquiz.CoverDashAutoQuiz;
import org.bukkit.Bukkit;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.entity.Player;
import java.util.*;

public class RewardManager {
    private final CoverDashAutoQuiz plugin;
    private final Random random = new Random();

    public RewardManager(CoverDashAutoQuiz plugin) { this.plugin = plugin; }

    public void giveReward(Player player) {
        FileConfiguration rewardsConfig = plugin.getFileManager().get("rewards.yml");
        ConfigurationSection root = rewardsConfig.getConfigurationSection("rewards");
        if (root == null) return;

        String selectedTier = "default";
        for (String tier : root.getKeys(false)) {
            if (tier.equalsIgnoreCase("default")) continue;
            ConfigurationSection sec = root.getConfigurationSection(tier);
            if (sec != null && sec.contains("chance")) {
                if (random.nextDouble() < sec.getDouble("chance")) {
                    selectedTier = tier;
                    break;
                }
            }
        }

        ConfigurationSection finalSec = root.getConfigurationSection(selectedTier);
        if (finalSec == null) return;

        double money = finalSec.getDouble("economy", 0.0);
        if (money > 0.0 && plugin.getEconomy() != null) {
            plugin.getEconomy().depositPlayer(player, money);
        }

        List<String> commands = finalSec.getStringList("commands");
        Bukkit.getScheduler().runTask(plugin, () -> {
            for (String cmd : commands) {
                Bukkit.dispatchCommand(Bukkit.getConsoleSender(), cmd.replace("%player%", player.getName()));
            }
        });
    }
}