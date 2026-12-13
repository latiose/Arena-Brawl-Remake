package org.latios.arenaBrawl.ranks;

import io.papermc.paper.event.player.AsyncChatEvent;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerCommandPreprocessEvent;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.event.server.ServerCommandEvent;

import java.util.Locale;

/**
 * Applies ranks to chat and keeps the tab list / permissions up to date.
 */
public final class RankListener implements Listener {

    private final RankManager rankManager;

    public RankListener(RankManager rankManager) {
        this.rankManager = rankManager;
    }

    @EventHandler(priority = EventPriority.MONITOR)
    public void onJoin(PlayerJoinEvent event) {
        rankManager.handleJoin(event.getPlayer());
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onQuit(PlayerQuitEvent event) {
        rankManager.handleQuit(event.getPlayer());
    }

    /** Refresh ranks right after someone is opped/deopped from the game. */
    @EventHandler(priority = EventPriority.MONITOR)
    public void onPlayerCommand(PlayerCommandPreprocessEvent event) {
        if (isOpCommand(event.getMessage())) {
            rankManager.scheduleRefresh();
        }
    }

    /** Refresh ranks right after someone is opped/deopped from the console. */
    @EventHandler(priority = EventPriority.MONITOR)
    public void onServerCommand(ServerCommandEvent event) {
        if (isOpCommand(event.getCommand())) {
            rankManager.scheduleRefresh();
        }
    }

    private static boolean isOpCommand(String command) {
        String lower = command.trim().toLowerCase(Locale.ROOT);
        while (lower.startsWith("/")) {
            lower = lower.substring(1);
        }
        if (lower.startsWith("minecraft:")) {
            lower = lower.substring("minecraft:".length());
        }
        return lower.equals("op") || lower.startsWith("op ")
                || lower.equals("deop") || lower.startsWith("deop ");
    }

    @EventHandler(priority = EventPriority.NORMAL, ignoreCancelled = true)
    public void onChat(AsyncChatEvent event) {
        Rank rank = rankManager.getRank(event.getPlayer());
        if (rank == null) {
            return;
        }

        Component displayName = rank.formatName(event.getPlayer().getName());

        event.renderer((source, sourceDisplayName, message, viewer) ->
                displayName
                        .append(Component.text(": ", NamedTextColor.WHITE))
                        .append(message.colorIfAbsent(NamedTextColor.WHITE)));
    }
}
