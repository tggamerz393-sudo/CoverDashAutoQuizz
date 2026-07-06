package com.coverdash.autoquiz.manager;

import com.coverdash.autoquiz.CoverDashAutoQuiz;
import java.io.File;
import java.sql.*;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import java.util.logging.Level;

public class DatabaseManager {
    private final CoverDashAutoQuiz plugin;
    private Connection connection;

    public DatabaseManager(CoverDashAutoQuiz plugin) { this.plugin = plugin; }

    public synchronized boolean connect() {
        try {
            if (connection != null && !connection.isClosed()) return true;
            File dataFolder = plugin.getDataFolder();
            if (!dataFolder.exists()) dataFolder.mkdirs();
            File dbFile = new File(dataFolder, plugin.getConfigManager().getDatabaseFile());
            Class.forName("org.sqlite.JDBC");
            this.connection = DriverManager.getConnection("jdbc:sqlite:" + dbFile.getAbsolutePath());
            createTables();
            return true;
        } catch (Exception e) {
            plugin.getLogger().log(Level.SEVERE, "Could not load SQLite Database!", e);
            return false;
        }
    }

    public synchronized void disconnect() {
        try { if (connection != null && !connection.isClosed()) connection.close(); } catch (SQLException ignored) {}
    }

    private void createTables() throws SQLException {
        String query = "CREATE TABLE IF NOT EXISTS quiz_stats (uuid VARCHAR(36) PRIMARY KEY, username VARCHAR(16) NOT NULL, wins INT DEFAULT 0, last_active TIMESTAMP DEFAULT CURRENT_TIMESTAMP);";
        try (Statement s = connection.createStatement()) { s.execute(query); }
    }

    public synchronized void saveStat(UUID uuid, String username, int wins) {
        if (!connect()) return;
        String query = "INSERT INTO quiz_stats(uuid, username, wins, last_active) VALUES(?, ?, ?, CURRENT_TIMESTAMP) ON CONFLICT(uuid) DO UPDATE SET username=?, wins=?, last_active=CURRENT_TIMESTAMP;";
        try (PreparedStatement ps = connection.prepareStatement(query)) {
            ps.setString(1, uuid.toString());
            ps.setString(2, username);
            ps.setInt(3, wins);
            ps.setString(4, username);
            ps.setInt(5, wins);
            ps.executeUpdate();
        } catch (SQLException e) {
            plugin.getLogger().log(Level.SEVERE, "Failed saving stat for " + uuid, e);
        }
    }

    public synchronized Map<UUID, Integer> loadAllStats() {
        Map<UUID, Integer> map = new HashMap<>();
        if (!connect()) return map;
        String query = "SELECT uuid, wins FROM quiz_stats;";
        try (PreparedStatement ps = connection.prepareStatement(query); ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                map.put(UUID.fromString(rs.getString("uuid")), rs.getInt("wins"));
            }
        } catch (SQLException ignored) {}
        return map;
    }

    public synchronized Map<String, Integer> getTopWinners(int limit) {
        Map<String, Integer> topMap = new HashMap<>();
        if (!connect()) return topMap;
        String query = "SELECT username, wins FROM quiz_stats ORDER BY wins DESC LIMIT ?;";
        try (PreparedStatement ps = connection.prepareStatement(query)) {
            ps.setInt(1, limit);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    topMap.put(rs.getString("username"), rs.getInt("wins"));
                }
            }
        } catch (SQLException ignored) {}
        return topMap;
    }
}