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
import org.latios.arenaBrawl.debuffs.DebuffManager;
import org.latios.arenaBrawl.debuffs.DebuffType;
import org.latios.arenaBrawl.general.CombatService;
import org.latios.arenaBrawl.general.MessageUtils;
import org.latios.arenaBrawl.general.PlayerHealthManager;
import org.latios.arenaBrawl.team.TeamManager;

import java.util.List;
import java.util.UUID;

/**
 * Map-wide plague: damages every enemy, slows them briefly, and disables their
 * healing for a few seconds. It is the ultimate-level answer to sustain teams.
 */
public class PlagueWind implements Ability {

    private final long chargeTimeMillis;
    private final double damage;
    private final long antiHealDurationMs;
    private final long slowDurationMs;
    private final double antiHealPercent;

    private final Plugin plugin;
    private final CooldownManager cooldownManager;
    private final TeamManager teamManager;
    private final CombatService combatService;
    private final DebuffManager debuffManager;
    private final PlayerHealthManager healthManager;
    private final AbilityConfig config;
    private final AbilityCost cost;

    public PlagueWind(Plugin plugin, CooldownManager cooldownManager, UsageManager usageManager,
                      TeamManager teamManager, CombatService combatService,
                      DebuffManager debuffManager, PlayerHealthManager healthManager,
                      AbilityConfig config) {
        this.plugin = plugin;
        this.cooldownManager = cooldownManager;
        this.teamManager = teamManager;
        this.combatService = combatService;
        this.debuffManager = debuffManager;
        this.healthManager = healthManager;
        this.config = config;

        this.chargeTimeMillis = config.getLong("charge-time-ms", 60000L);
        this.damage = config.getDouble("damage", 150.0);
        this.antiHealDurationMs = config.getLong("antiheal-duration-ms", 5000L);
        this.slowDurationMs = config.getLong("slow-duration-ms", 2000L);
        this.antiHealPercent = config.getDouble("antiheal-percent", 100.0);

        this.cost = new UltimateCost(cooldownManager, usageManager, "plaguewind");
    }

    @Override
    public String getName() {
        return "Plague Wind";
    }

    @Override
    public AbilityCost getCost() {
        return cost;
    }

    @Override
    public void onMatchStart(Player player) {
        cooldownManager.setCooldown(player, "plaguewind", chargeTimeMillis);
    }

    @Override
    public boolean activate(Player player) {
        player.getWorld().playSound(player.getLocation(), Sound.ENTITY_WITHER_SPAWN, 6.0f, 0.6f);
        player.getWorld().playSound(player.getLocation(), Sound.ENTITY_ELDER_GUARDIAN_CURSE, 6.0f, 0.9f);
        player.getWorld().spawnParticle(Particle.SQUID_INK, player.getLocation().add(0, 1.0, 0),
                80, 2.0, 1.0, 2.0, 0.05);

        for (Player enemy : getEnemies(player)) {
            combatService.applyAbilityDamage(player, enemy, damage, getName());
            healthManager.addHealReduction(enemy, antiHealPercent, antiHealDurationMs);
            debuffManager.tryApply(player, enemy, DebuffType.ANTIHEAL, antiHealDurationMs, antiHealPercent);
            debuffManager.tryApply(player, enemy, DebuffType.SLOW, slowDurationMs);

            Location center = enemy.getLocation().add(0, 1.0, 0);
            enemy.getWorld().playSound(enemy.getLocation(), Sound.ENTITY_HOGLIN_RETREAT, 2.0f, 0.6f);
            enemy.getWorld().spawnParticle(Particle.ITEM_SLIME, center, 30, 0.5, 0.8, 0.5, 0.04);
            enemy.getWorld().spawnParticle(Particle.SQUID_INK, center, 20, 0.4, 0.6, 0.4, 0.03);


            scheduleHealReductionRemoval(enemy.getUniqueId());
        }

        return true;
    }

    private void scheduleHealReductionRemoval(UUID enemyId) {
        new BukkitRunnable() {
            @Override
            public void run() {
                Player enemy = Bukkit.getPlayer(enemyId);
                if (enemy != null && enemy.isOnline()) {
                    healthManager.removeHealReduction(enemy, antiHealPercent, antiHealDurationMs);
                }
            }
        }.runTaskLater(plugin, Math.max(1L, antiHealDurationMs / 50L));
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

    @Override
    public String getDescription() {
        return "Sends a plague across the whole arena. Every enemy takes " + (int) damage
                + " damage, is slowed for " + (slowDurationMs / 1000.0) + "s, and cannot heal for "
                + (antiHealDurationMs / 1000.0) + "s.";
    }

    @Override
    public List<AbilityStat> getStats() {
        return List.of(
                new AbilityStat("Damage", String.valueOf((int) damage)),
                new AbilityStat("Anti-Heal", (int) antiHealPercent + "% for "
                        + (antiHealDurationMs / 1000.0) + "s"),
                new AbilityStat("Slow", (slowDurationMs / 1000.0) + "s"),
                new AbilityStat("Targets", "All enemies"),
                new AbilityStat("Uses", "1 per match")
        );
    }
}
