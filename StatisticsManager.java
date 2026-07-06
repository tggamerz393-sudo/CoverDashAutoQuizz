package com.coverdash.autoquiz.manager;

import com.coverdash.autoquiz.CoverDashAutoQuiz;
import org.bukkit.Bukkit;
import org.bukkit.OfflinePlayer;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitTask;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

public class StatisticsManager {
    private final CoverDashAutoQuiz plugin;
    private final Map<UUID, Integer> cache = new ConcurrentHashMap<>();
    private final Set<UUID> dirty = ConcurrentHashMap.newKeySet();
    private BukkitTask autoSaveTask;

    public StatisticsManager(CoverDashAutoQuiz plugin) {
        this.plugin = plugin;
        loadCache();
    }

    private void loadCache() {
        Bukkit.getScheduler().runTaskAsynchronously(plugin, () -> {
            Map<UUID, Integer> databaseData = plugin.getDatabaseManager().loadAllStats();
            cache.putAll(databaseData);
        });
    }

    public int getWins(UUID uuid) { return cache.getOrDefault(uuid, 0); }

    public void addWin(Player player) {
        UUID uuid = player.getUniqueId();
        cache.put(uuid, getWins(uuid) + 1);
        dirty.add(uuid);
    }

    public void forceUpdateUsername(UUID uuid, String name) {}

    public void startAutoSaveTask() {
        int ticks = plugin.getConfigManager().getSaveInterval() * 20;
        autoSaveTask = Bukkit.getScheduler().runTaskTimerAsynchronously(plugin, this::saveAllPendingData, ticks, ticks);
    }

    public void saveAllPendingData() {
        if (dirty.isEmpty()) return;
        Set<UUID> toSave = new HashSet<>(dirty);
        dirty.clear();
        for (UUID uuid : toSave) {
            OfflinePlayer op = Bukkit.getOfflinePlayer(uuid);
            String name = op.getName() != null ? op.getName() : "UnknownPlayer";
            int wins = cache.getOrDefault(uuid, 0);
            plugin.getDatabaseManager().saveStat(uuid, name, wins);
        }
    }

    public Map<String, Integer> getCachedLeaderboard(int limit) {
        List<Map.Entry<UUID, Integer>> sorted = new ArrayList<>(cache.entrySet());
        sorted.sort((a, b) -> Integer.compare(b.getValue(), a.getValue()));
        Map<String, Integer> leaderboard = new LinkedHashMap<>();
        int count = 0;
        for (Map.Entry<UUID, Integer> entry : sorted) {
            if (count >= limit) break;
            OfflinePlayer op = Bukkit.getOfflinePlayer(entry.getKey());
            if (op.getName() != null) {
                leaderboard.put(op.getName(), entry.getValue());
                count++;
            }
        }
        return leaderboard;
    }
}