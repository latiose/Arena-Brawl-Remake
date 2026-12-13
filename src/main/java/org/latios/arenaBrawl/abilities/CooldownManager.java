package org.latios.arenaBrawl.abilities;

import org.bukkit.entity.Player;

import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

public class CooldownManager {

    private final Map<UUID, Map<String, Long>> cooldowns = new HashMap<>();

    public boolean isOnCooldown(Player player, String abilityKey) {
        Map<String, Long> playerCooldowns = cooldowns.get(player.getUniqueId());
        if (playerCooldowns == null) return false;
        Long readyAt = playerCooldowns.get(abilityKey);
        return readyAt != null && System.currentTimeMillis() < readyAt;
    }

    public long getRemainingSeconds(Player player, String abilityKey) {
        Map<String, Long> playerCooldowns = cooldowns.get(player.getUniqueId());
        if (playerCooldowns == null) return 0;
        Long readyAt = playerCooldowns.get(abilityKey);
        if (readyAt == null) return 0;
        return Math.max(0, (readyAt - System.currentTimeMillis()) / 1000);
    }

    public void setCooldown(Player player, String abilityKey, long cooldownMillis) {
        cooldowns
                .computeIfAbsent(player.getUniqueId(), k -> new HashMap<>())
                .put(abilityKey, System.currentTimeMillis() + cooldownMillis);
    }

    /**
     * Pushes every active cooldown forward by a fraction of the elapsed time,
     * making it tick down more slowly instead of extending it all at once.
     */
    public void slowCooldowns(Player player, long elapsedMillis, double fraction) {
        if (fraction <= 0.0 || elapsedMillis <= 0) return;

        Map<String, Long> playerCooldowns = cooldowns.get(player.getUniqueId());
        if (playerCooldowns == null) return;

        long now = System.currentTimeMillis();
        long extra = (long) (elapsedMillis * fraction);
        if (extra <= 0) return;

        for (Map.Entry<String, Long> entry : playerCooldowns.entrySet()) {
            if (entry.getValue() > now) {
                entry.setValue(entry.getValue() + extra);
            }
        }
    }

    public void reduceCooldown(Player player, String key, long reductionMs) {
        Map<String, Long> playerCooldowns = cooldowns.get(player.getUniqueId());
        if (playerCooldowns == null) return;

        Long expiry = playerCooldowns.get(key);
        if (expiry == null) return;

        long now = System.currentTimeMillis();
        if (expiry <= now) return;

        long newExpiry = expiry - reductionMs;
        if (newExpiry <= now) {
            playerCooldowns.remove(key);
        } else {
            playerCooldowns.put(key, newExpiry);
        }
    }

    public void clearPlayer(Player player) {
        cooldowns.remove(player.getUniqueId());
    }

    /**
     * Clears all cooldowns of a player except the given ability keys.
     */
    public void clearPlayerExcept(Player player, String... excludedKeys) {
        if (excludedKeys.length == 0) {
            clearPlayer(player);
            return;
        }

        Map<String, Long> playerCooldowns = cooldowns.get(player.getUniqueId());
        if (playerCooldowns == null) return;

        Set<String> excluded = Set.of(excludedKeys);
        playerCooldowns.keySet().removeIf(key -> !excluded.contains(key));
        if (playerCooldowns.isEmpty()) {
            cooldowns.remove(player.getUniqueId());
        }
    }
}
