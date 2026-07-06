package com.coverdash.autoquiz;

import com.coverdash.autoquiz.manager.*;
import org.bukkit.Bukkit;
import org.bukkit.plugin.RegisteredServiceProvider;
import org.bukkit.plugin.java.JavaPlugin;
import net.milkbowl.vault.economy.Economy;

public final class CoverDashAutoQuiz extends JavaPlugin {
    private static CoverDashAutoQuiz instance;
    private Economy econ = null;
    private boolean papiHooked = false;

    private FileManager fileManager;
    private ConfigManager configManager;
    private DatabaseManager databaseManager;
    private StatisticsManager statisticsManager;
    private RewardManager rewardManager;
    private QuizManager quizManager;
    private SoundManager soundManager;
    private AnimationManager animationManager;
    private BossBarManager bossBarManager;
    private ActionBarManager actionBarManager;
    private PlaceholderManager placeholderManager;

    @Override
    public void onEnable() {
        instance = this;
        this.fileManager = new FileManager(this);
        this.configManager = new ConfigManager(this);
        this.configManager.reload();

        setupEconomy();
        setupPlaceholderAPI();

        this.databaseManager = new DatabaseManager(this);
        if (!this.databaseManager.connect()) {
            getLogger().severe("Could not establish database! Disabling CoverDashAutoQuiz.");
            getServer().getPluginManager().disablePlugin(this);
            return;
        }

        this.statisticsManager = new StatisticsManager(this);
        this.rewardManager = new RewardManager(this);
        this.soundManager = new SoundManager(this);
        this.animationManager = new AnimationManager(this);
        this.bossBarManager = new BossBarManager(this);
        this.actionBarManager = new ActionBarManager(this);
        this.quizManager = new QuizManager(this);

        CommandManager commandManager = new CommandManager(this);
        getCommand("quiz").setExecutor(commandManager);
        getCommand("quiz").setTabCompleter(commandManager);

        new ListenerManager(this).registerListeners();

        if (this.papiHooked) {
            this.placeholderManager = new PlaceholderManager(this);
            this.placeholderManager.register();
        }

        this.statisticsManager.startAutoSaveTask();
        this.quizManager.startScheduler();
    }

    @Override
    public void onDisable() {
        if (this.quizManager != null) {
            this.quizManager.stopCurrentQuiz(false);
            this.quizManager.cancelScheduler();
        }
        if (this.statisticsManager != null) this.statisticsManager.saveAllPendingData();
        if (this.databaseManager != null) this.databaseManager.disconnect();
    }

    private void setupEconomy() {
        if (getServer().getPluginManager().getPlugin("Vault") == null) return;
        RegisteredServiceProvider<Economy> rsp = getServer().getServicesManager().getRegistration(Economy.class);
        if (rsp != null) econ = rsp.getProvider();
    }

    private void setupPlaceholderAPI() {
        if (getServer().getPluginManager().getPlugin("PlaceholderAPI") != null) papiHooked = true;
    }

    public static CoverDashAutoQuiz getInstance() { return instance; }
    public Economy getEconomy() { return econ; }
    public boolean isPapiHooked() { return papiHooked; }
    public FileManager getFileManager() { return fileManager; }
    public ConfigManager getConfigManager() { return configManager; }
    public DatabaseManager getDatabaseManager() { return databaseManager; }
    public StatisticsManager getStatisticsManager() { return statisticsManager; }
    public RewardManager getRewardManager() { return rewardManager; }
    public QuizManager getQuizManager() { return quizManager; }
    public SoundManager getSoundManager() { return soundManager; }
    public AnimationManager getAnimationManager() { return animationManager; }
    public BossBarManager getBossBarManager() { return bossBarManager; }
    public ActionBarManager getActionBarManager() { return actionBarManager; }
}