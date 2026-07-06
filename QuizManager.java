package com.coverdash.autoquiz.manager;

import com.coverdash.autoquiz.CoverDashAutoQuiz;
import com.coverdash.autoquiz.model.Question;
import com.coverdash.autoquiz.utils.Utils;
import net.kyori.adventure.title.Title;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.scheduler.BukkitTask;
import java.time.Duration;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

public class QuizManager {
    private final CoverDashAutoQuiz plugin;
    private final QuestionLoader questionLoader;
    private final Map<UUID, Long> lastSubmitTime = new ConcurrentHashMap<>();
    private Question activeQuestion;
    private BukkitTask schedulerTask, activeQuizTask;
    private long questionStartTime;
    private int timeLeft, totalDuration;

    public QuizManager(CoverDashAutoQuiz plugin) {
        this.plugin = plugin;
        this.questionLoader = new QuestionLoader(plugin);
        this.questionLoader.loadQuestions();
    }

    public void startScheduler() {
        if (schedulerTask != null) schedulerTask.cancel();
        schedulerTask = new BukkitRunnable() {
            @Override
            public void run() {
                ConfigManager cm = plugin.getConfigManager();
                if (!cm.isQuizEnabled()) return;
                if (Bukkit.getOnlinePlayers().size() < cm.getMinPlayers()) return;
                if (isQuizRunning()) return;
                Bukkit.getScheduler().runTask(plugin, () -> startNewQuiz());
            }
        }.runTaskTimerAsynchronously(plugin, plugin.getConfigManager().getQuizInterval() * 20L, plugin.getConfigManager().getQuizInterval() * 20L);
    }

    public void cancelScheduler() { if (schedulerTask != null) schedulerTask.cancel(); }

    public synchronized boolean startNewQuiz() {
        if (isQuizRunning()) return false;
        Question q = questionLoader.getRandomQuestion();
        if (q == null) return false;

        this.activeQuestion = q;
        this.totalDuration = plugin.getConfigManager().getQuizDuration();
        this.timeLeft = totalDuration;
        this.questionStartTime = System.currentTimeMillis();
        this.lastSubmitTime.clear();

        announceQuestionToChat();
        announceTitle();
        plugin.getSoundManager().playSoundToAll("quiz-start");

        runActiveQuizTimer();
        return true;
    }

    private void runActiveQuizTimer() {
        if (activeQuizTask != null) activeQuizTask.cancel();
        activeQuizTask = new BukkitRunnable() {
            @Override
            public void run() {
                if (timeLeft <= 0) { endQuizTimeout(); cancel(); return; }
                float prog = (float) timeLeft / totalDuration;
                plugin.getBossBarManager().showBossBar(activeQuestion.getQuestionText(), prog);
                plugin.getActionBarManager().sendActionBarToAll(timeLeft);
                if (timeLeft <= 5) plugin.getSoundManager().playSoundToAll("countdown-tick");
                timeLeft--;
            }
        }.runTaskTimer(plugin, 0L, 20L);
    }

    public synchronized void stopCurrentQuiz(boolean manual) {
        if (!isQuizRunning()) return;
        plugin.getBossBarManager().removeBossBar();
        if (activeQuizTask != null) activeQuizTask.cancel();
        this.activeQuestion = null;
        if (manual) Utils.broadcast(plugin.getConfigManager().getMessage("quiz-stopped"));
    }

    public synchronized void skipCurrentQuestion() {
        if (!isQuizRunning()) return;
        stopCurrentQuiz(false);
        Utils.broadcast(plugin.getConfigManager().getMessage("quiz-skipped"));
        startNewQuiz();
    }

    private void endQuizTimeout() {
        if (!isQuizRunning()) return;
        plugin.getBossBarManager().removeBossBar();
        plugin.getSoundManager().playSoundToAll("quiz-fail");
        List<String> lines = plugin.getConfigManager().getMessageList("quiz-ended-timeout");
        String answersJoined = String.join(", ", activeQuestion.getAnswers());
        for (String line : lines) Utils.broadcast(line.replace("%answers%", answersJoined));
        this.activeQuestion = null;
    }

    public synchronized void handleAnswerAttempt(Player player, String msg) {
        if (!isQuizRunning()) return;
        ConfigManager cm = plugin.getConfigManager();
        if (msg.length() < cm.getMinChars()) return;
        if (cm.isStripColors()) msg = Utils.stripColor(msg);

        UUID uuid = player.getUniqueId();
        long now = System.currentTimeMillis();
        if (lastSubmitTime.containsKey(uuid)) {
            double diff = (now - lastSubmitTime.get(uuid)) / 1000.0;
            if (diff < cm.getAntiSpamCooldown()) {
                Utils.sendMessage(player, cm.getMessage("spam-warning"));
                return;
            }
        }
        lastSubmitTime.put(uuid, now);

        if (activeQuestion.isCorrect(msg, cm.isCaseSensitive())) {
            processQuizWinner(player, msg);
        }
    }

    private synchronized void processQuizWinner(Player p, String ans) {
        if (!isQuizRunning()) return;
        double responseTimeSecs = (System.currentTimeMillis() - questionStartTime) / 1000.0;
        plugin.getStatisticsManager().addWin(p);

        List<String> lines = plugin.getConfigManager().getMessageList("quiz-ended-winner");
        for (String line : lines) {
            Utils.broadcast(line.replace("%winner%", p.getName()).replace("%answer%", ans).replace("%time%", String.format("%.2f", responseTimeSecs)));
        }

        if (plugin.getConfigManager().isTitleEnabled()) {
            ConfigManager cm = plugin.getConfigManager();
            Title.Times times = Title.Times.times(Duration.ofMillis(cm.getTitleFadeIn() * 50L), Duration.ofMillis(cm.getTitleStay() * 50L), Duration.ofMillis(cm.getTitleFadeOut() * 50L));
            p.showTitle(Title.title(Utils.parseMiniMessage(cm.getTitleEndHeader().replace("%winner%", p.getName())), Utils.parseMiniMessage(cm.getTitleEndFooter().replace("%winner%", p.getName())), times));
        }

        plugin.getSoundManager().playSoundToAll("quiz-win");
        plugin.getAnimationManager().sendWinnerCelebration(p);
        plugin.getRewardManager().giveReward(p);
        stopCurrentQuiz(false);
    }

    private void announceQuestionToChat() {
        List<String> lines = plugin.getConfigManager().getMessageList("quiz-started-announcement");
        for (String line : lines) {
            Utils.broadcast(line.replace("%question%", activeQuestion.getQuestionText()).replace("%time%", String.valueOf(totalDuration)));
        }
    }

    private void announceTitle() {
        ConfigManager cm = plugin.getConfigManager();
        if (!cm.isTitleEnabled()) return;
        Title.Times times = Title.Times.times(Duration.ofMillis(cm.getTitleFadeIn() * 50L), Duration.ofMillis(cm.getTitleStay() * 50L), Duration.ofMillis(cm.getTitleFadeOut() * 50L));
        Title t = Title.title(Utils.parseMiniMessage(cm.getTitleStartHeader()), Utils.parseMiniMessage(cm.getTitleStartFooter()), times);
        for (Player player : Bukkit.getOnlinePlayers()) player.showTitle(t);
    }

    public boolean isQuizRunning() { return activeQuestion != null; }
    public Question getActiveQuestion() { return activeQuestion; }
    public int getTimeLeft() { return timeLeft; }
    public QuestionLoader getQuestionLoader() { return questionLoader; }
}