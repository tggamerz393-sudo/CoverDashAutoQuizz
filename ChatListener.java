package com.coverdash.autoquiz.listener;

import com.coverdash.autoquiz.CoverDashAutoQuiz;
import io.papermc.paper.event.player.AsyncChatEvent;
import net.kyori.adventure.text.serializer.plain.PlainTextComponentSerializer;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;

public class ChatListener implements Listener {
    private final CoverDashAutoQuiz plugin;

    public ChatListener(CoverDashAutoQuiz plugin) { this.plugin = plugin; }

    @EventHandler(priority = EventPriority.LOWEST)
    public void onPlayerChat(AsyncChatEvent event) {
        if (!plugin.getQuizManager().isQuizRunning()) return;
        Player p = event.getPlayer();
        String msg = PlainTextComponentSerializer.plainText().serialize(event.message());
        plugin.getQuizManager().handleAnswerAttempt(p, msg);
    }
}