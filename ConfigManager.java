package com.coverdash.autoquiz.manager;

import com.coverdash.autoquiz.CoverDashAutoQuiz;
import org.bukkit.configuration.file.FileConfiguration;
import java.util.List;

public class ConfigManager {
    private final CoverDashAutoQuiz plugin;
    private String databaseFile;
    private int saveInterval;
    private boolean quizEnabled;
    private int quizInterval;
    private int quizDuration;
    private int minPlayers;
    private boolean caseSensitive;
    private int minChars;
    private double antiSpamCooldown;
    private boolean stripColors;
    private boolean bossBarEnabled;
    private String bossBarTitle;
    private String bossBarColor;
    private String bossBarStyle;
    private boolean actionBarEnabled;
    private String actionBarMessage;
    private boolean titleEnabled;
    private int titleFadeIn;
    private int titleStay;
    private int titleFadeOut;
    private String titleStartHeader;
    private String titleStartFooter;
    private String titleEndHeader;
    private String titleEndFooter;
    private boolean fireworkEnabled;
    private int fireworkAmount;
    private int fireworkDelay;

    public ConfigManager(CoverDashAutoQuiz plugin) { this.plugin = plugin; }

    public void reload() {
        FileManager fm = plugin.getFileManager();
        fm.reload("config.yml");
        fm.reload("questions.yml");
        fm.reload("rewards.yml");
        fm.reload("messages.yml");

        FileConfiguration config = fm.get("config.yml");
        this.databaseFile = config.getString("database.file", "database.db");
        this.saveInterval = config.getInt("database.save-interval", 300);
        this.quizEnabled = config.getBoolean("quiz.enabled", true);
        this.quizInterval = config.getInt("quiz.interval", 600);
        this.quizDuration = config.getInt("quiz.duration", 30);
        this.minPlayers = config.getInt("quiz.min-players", 2);
        this.caseSensitive = config.getBoolean("quiz.case-sensitive", false);
        this.minChars = config.getInt("anti-spam.min-chars", 1);
        this.antiSpamCooldown = config.getDouble("anti-spam.cooldown", 1.5);
        this.stripColors = config.getBoolean("anti-spam.strip-colors", true);
        this.bossBarEnabled = config.getBoolean("visuals.bossbar.enabled", true);
        this.bossBarTitle = config.getString("visuals.bossbar.title", "Quiz active: %question%");
        this.bossBarColor = config.getString("visuals.bossbar.color", "YELLOW");
        this.bossBarStyle = config.getString("visuals.bossbar.style", "PROGRESS");
        this.actionBarEnabled = config.getBoolean("visuals.actionbar.enabled", true);
        this.actionBarMessage = config.getString("visuals.actionbar.message", "Time left: %time%s");
        this.titleEnabled = config.getBoolean("visuals.title.enabled", true);
        this.titleFadeIn = config.getInt("visuals.title.fade-in", 10);
        this.titleStay = config.getInt("visuals.title.stay", 40);
        this.titleFadeOut = config.getInt("visuals.title.fade-out", 10);
        this.titleStartHeader = config.getString("visuals.title.start-header", "QUIZ TIME!");
        this.titleStartFooter = config.getString("visuals.title.start-footer", "Check chat!");
        this.titleEndHeader = config.getString("visuals.title.end-header", "QUIZ FINISHED");
        this.titleEndFooter = config.getString("visuals.title.end-footer", "Winner: %winner%");
        this.fireworkEnabled = config.getBoolean("celebration.fireworks.enabled", true);
        this.fireworkAmount = config.getInt("celebration.fireworks.amount", 5);
        this.fireworkDelay = config.getInt("celebration.fireworks.delay", 5);
    }

    public String getDatabaseFile() { return databaseFile; }
    public int getSaveInterval() { return saveInterval; }
    public boolean isQuizEnabled() { return quizEnabled; }
    public int getQuizInterval() { return quizInterval; }
    public int getQuizDuration() { return quizDuration; }
    public int getMinPlayers() { return minPlayers; }
    public boolean isCaseSensitive() { return caseSensitive; }
    public int getMinChars() { return minChars; }
    public double getAntiSpamCooldown() { return antiSpamCooldown; }
    public boolean isStripColors() { return stripColors; }
    public boolean isBossBarEnabled() { return bossBarEnabled; }
    public String getBossBarTitle() { return bossBarTitle; }
    public String getBossBarColor() { return bossBarColor; }
    public String getBossBarStyle() { return bossBarStyle; }
    public boolean isActionBarEnabled() { return actionBarEnabled; }
    public String getActionBarMessage() { return actionBarMessage; }
    public boolean isTitleEnabled() { return titleEnabled; }
    public int getTitleFadeIn() { return titleFadeIn; }
    public int getTitleStay() { return titleStay; }
    public int getTitleFadeOut() { return titleFadeOut; }
    public String getTitleStartHeader() { return titleStartHeader; }
    public String getTitleStartFooter() { return titleStartFooter; }
    public String getTitleEndHeader() { return titleEndHeader; }
    public String getTitleEndFooter() { return titleEndFooter; }
    public boolean isFireworkEnabled() { return fireworkEnabled; }
    public int getFireworkAmount() { return fireworkAmount; }
    public int getFireworkDelay() { return fireworkDelay; }

    public String getMessage(String path) { return plugin.getFileManager().get("messages.yml").getString(path, ""); }
    public List<String> getMessageList(String path) { return plugin.getFileManager().get("messages.yml").getStringList(path); }
}