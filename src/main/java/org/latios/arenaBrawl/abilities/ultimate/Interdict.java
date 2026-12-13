package org.latios.arenaBrawl.abilities.ultimate;

import org.bukkit.Bukkit;
import org.bukkit.GameMode;
import org.bukkit.Location;
import org.bukkit.Particle;
import org.bukkit.Sound;
import org.bukkit.entity.Player;
import org.bukkit.plugin.Plugin;
import org.bukkit.scheduler.BukkitRunnable;
import org.latios.arenaBrawl.abilities.Ability;
import org.latios.arenaBrawl.abilities.AbilityCost;
import org.latios.arenaBrawl.abilities.AbilityStat;
import org.latios.arenaBrawl.abilities.CooldownManager;
import org.latios.arenaBrawl.abilities.UsageManager;
import org.latios.arenaBrawl.abilities.config.AbilityConfig;
import org.latios.arenaBrawl.abilities.cost.UltimateCost;
import org.latios.arenaBrawl.general.MessageUtils;
import org.latios.arenaBrawl.team.TeamManager;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * Denies enemy resources: for a short window enemies cannot use ultimates,
 * their cooldowns advance more slowly, and their energy regeneration is cut.
 */
public class Interdict implements Ability {

    private record ActiveInterdict(long expiresAt, double energyRegenMultiplier) {}

    private static final Map<UUID, ActiveInterdict> ACTIVE = new HashMap<>();

    private final long chargeTimeMillis;
    private final long durationMs;
    private final double energyRegenMultiplier;
    private final double cooldownSlowExtra;

    private final Plugin plugin;
    private final CooldownManager cooldownManager;
    private final TeamManager teamManager;
    private final AbilityConfig config;
    private final AbilityCost cost;

    public Interdict(Plugin plugin, CooldownManager cooldownManager, UsageManager usageManager,
                     TeamManager teamManager, AbilityConfig config) {
        this.plugin = plugin;
        this.cooldownManager = cooldownManager;
        this.teamManager = teamManager;
        this.config = config;

        this.chargeTimeMillis = config.getLong("charge-time-ms", 60000L);
        this.durationMs = config.getLong("duration-ms", 8000L);
        this.energyRegenMultiplier = config.getDouble("energy-regen-multiplier", 0.5);
        this.cooldownSlowExtra = config.getDouble("cooldown-slow-extra", 0.5);

        this.cost = new UltimateCost(cooldownManager, usageManager, "interdict");
    }

    @Override
    public String getName() {
        return "Interdict";
    }

    @Override
    public AbilityCost getCost() {
        return cost;
    }

    @Override
    public void onMatchStart(Player player) {
        ACTIVE.remove(player.getUniqueId());
        cooldownManager.setCooldown(player, "interdict", chargeTimeMillis);
    }

    @Override
    public boolean activate(Player player) {
        long expiresAt = System.currentTimeMillis() + durationMs;

        player.getWorld().playSound(player.getLocation(), Sound.ENTITY_ELDER_GUARDIAN_CURSE, 6.0f, 0.7f);
        player.getWorld().spawnParticle(Particle.SCULK_SOUL, player.getLocation().add(0, 1.0, 0),
                100, 1.5, 1.0, 1.5, 0.05);

        List<Player> enemies = getEnemies(player);
        for (Player enemy : enemies) {
            ACTIVE.put(enemy.getUniqueId(), new ActiveInterdict(expiresAt, energyRegenMultiplier));

            Location center = enemy.getLocation().add(0, 1.0, 0);
            enemy.getWorld().playSound(enemy.getLocation(), Sound.BLOCK_SCULK_SHRIEKER_SHRIEK, 2.0f, 0.7f);
            enemy.getWorld().spawnParticle(Particle.SCULK_SOUL, center, 30, 0.6, 0.8, 0.6, 0.02);
            enemy.sendMessage(MessageUtils.arenaPrefix() + "§c" + player.getName()
                    + "§e interdicted you! Ultimates are sealed for "
                    + (durationMs / 1000.0) + "s.");
        }

        List<UUID> enemyIds = enemies.stream().map(Player::getUniqueId).toList();
        if (!enemyIds.isEmpty()) {
            startCooldownSlow(enemyIds, expiresAt);
        }

        return true;
    }

    /**
     * While the interdiction lasts, enemy cooldowns tick down at a reduced
     * rate. Each tick we push their remaining time forward by a fraction of
     * the elapsed time, which slows the countdown without extending it up
     * front.
     */
    private void startCooldownSlow(List<UUID> enemyIds, long expiresAt) {
        new BukkitRunnable() {
            private long last = System.currentTimeMillis();

            @Override
            public void run() {
                long now = System.currentTimeMillis();
                if (now >= expiresAt) {
                    cancel();
                    return;
                }

                long elapsed = now - last;
                last = now;
                if (elapsed <= 0) return;

                for (UUID enemyId : enemyIds) {
                    Player enemy = Bukkit.getPlayer(enemyId);
                    if (enemy == null || !enemy.isOnline()) continue;
                    cooldownManager.slowCooldowns(enemy, elapsed, cooldownSlowExtra);
                }
            }
        }.runTaskTimer(plugin, 1L, 1L);
    }

    private List<Player> getEnemies(Player player) {
        if (config.getMatchManager() == null) return List.of();

        return config.getMatchManager().getMatchPlayers(player).stream()
                .filter(enemy -> !enemy.equals(player))
                .filter(enemy -> !enemy.isDead())
                .filter(enemy -> enemy.getGameMode() != GameMode.SPECTATOR)
                .filter(enemy -> teamManager.isEnemy(player, enemy))
                .toList();
    }

    public static boolean isActive(Player player) {
        return getState(player) != null;
    }

    public static boolean blocksUltimate(Player player) {
        return isActive(player);
    }

    public static double getEnergyRegenMultiplier(Player player) {
        ActiveInterdict state = getState(player);
        return state != null ? state.energyRegenMultiplier() : 1.0;
    }

    public static int getRemainingSeconds(Player player) {
        ActiveInterdict state = getState(player);
        if (state == null) return 0;
        return (int) Math.max(0, (state.expiresAt() - System.currentTimeMillis()) / 1000L);
    }

    private static ActiveInterdict getState(Player player) {
        ActiveInterdict state = ACTIVE.get(player.getUniqueId());
        if (state == null) return null;

        if (System.currentTimeMillis() >= state.expiresAt()) {
            ACTIVE.remove(player.getUniqueId(), state);
            return null;
        }
        return state;
    }

    @Override
    public String getDescription() {
        return "Interdicts every enemy for " + (durationMs / 1000.0) + "s. They cannot use ultimates, "
                + "their ability cooldowns advance " + (int) (cooldownSlowExtra * 100)
                + "% slower, and their energy regeneration is reduced by "
                + (int) ((1.0 - energyRegenMultiplier) * 100) + "%.";
    }

    @Override
    public List<AbilityStat> getStats() {
        return List.of(
                new AbilityStat("Ultimates", "Sealed"),
                new AbilityStat("Cooldown Slow", "+" + (int) (cooldownSlowExtra * 100) + "%"),
                new AbilityStat("Energy Regen", (int) (energyRegenMultiplier * 100) + "%"),
                new AbilityStat("Duration", (durationMs / 1000.0) + "s"),
                new AbilityStat("Targets", "All enemies"),
                new AbilityStat("Uses", "1 per match")
        );
    }
}
