package com.coverdash.autoquiz.manager;

import com.coverdash.autoquiz.CoverDashAutoQuiz;
import org.bukkit.Color;
import org.bukkit.FireworkEffect;
import org.bukkit.Location;
import org.bukkit.entity.Firework;
import org.bukkit.entity.Player;
import org.bukkit.inventory.meta.FireworkMeta;
import org.bukkit.scheduler.BukkitRunnable;
import java.util.Random;

public class AnimationManager {
    private final CoverDashAutoQuiz plugin;
    private final Random random = new Random();

    public AnimationManager(CoverDashAutoQuiz plugin) { this.plugin = plugin; }

    public void sendWinnerCelebration(Player winner) {
        ConfigManager cm = plugin.getConfigManager();
        if (!cm.isFireworkEnabled()) return;

        new BukkitRunnable() {
            int spawned = 0;
            @Override
            public void run() {
                if (spawned >= cm.getFireworkAmount() || !winner.isOnline()) { cancel(); return; }
                Location loc = winner.getLocation().add(random.nextDouble() * 4 - 2, 0, random.nextDouble() * 4 - 2);
                spawnFirework(loc);
                spawned++;
            }
        }.runTaskTimer(plugin, 0L, cm.getFireworkDelay());
    }

    private void spawnFirework(Location loc) {
        Firework fw = loc.getWorld().spawn(loc, Firework.class);
        FireworkMeta meta = fw.getFireworkMeta();
        meta.addEffect(FireworkEffect.builder()
            .with(FireworkEffect.Type.BALL_LARGE)
            .withColor(Color.fromRGB(random.nextInt(256), random.nextInt(256), random.nextInt(256)))
            .trail(true).flicker(true).build());
        meta.setPower(1);
        fw.setFireworkMeta(meta);
    }
}