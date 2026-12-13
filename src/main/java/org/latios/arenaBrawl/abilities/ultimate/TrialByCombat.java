package org.latios.arenaBrawl.abilities.ultimate;

import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Particle;
import org.bukkit.Sound;
import org.bukkit.entity.Player;
import org.bukkit.plugin.Plugin;
import org.bukkit.scheduler.BukkitRunnable;
import org.latios.arenaBrawl.abilities.Ability;
import org.latios.arenaBrawl.abilities.AbilityCost;
import org.latios.arenaBrawl.abilities.AbilityStat;
import org.latios.arenaBrawl.abilities.AbilityTargeting;
import org.latios.arenaBrawl.abilities.CooldownManager;
import org.latios.arenaBrawl.abilities.UsageManager;
import org.latios.arenaBrawl.abilities.config.AbilityConfig;
import org.latios.arenaBrawl.abilities.cost.UltimateCost;
import org.latios.arenaBrawl.general.MessageUtils;
import org.latios.arenaBrawl.general.PlayerHealthManager;
import org.latios.arenaBrawl.team.TeamManager;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * Isolates the caster and one enemy in a duel. Both deal bonus damage to each
 * other and neither can be healed while the trial lasts. Killing the opponent
 * rewards the winner; losing the duel rewards the opponent.
 */
public class TrialByCombat implements Ability {

    private record Duel(UUID first, UUID second, long expiresAt, double damageBonus) {}

    private static final Map<UUID, Duel> ACTIVE = new HashMap<>();

    private final long chargeTimeMillis;
    private final double maxRange;
    private final long durationMs;
    private final double damageBonus;
    private final double healBlockPercent;
    private final double winHeal;
    private final double loseHeal;


    private final Plugin plugin;
    private final CooldownManager cooldownManager;
    private final TeamManager teamManager;
    private final PlayerHealthManager healthManager;
    private final AbilityConfig config;
    private final AbilityCost cost;

    public TrialByCombat(Plugin plugin, CooldownManager cooldownManager, UsageManager usageManager,
                         TeamManager teamManager, PlayerHealthManager healthManager,
                         AbilityConfig config) {
        this.plugin = plugin;
        this.cooldownManager = cooldownManager;
        this.teamManager = teamManager;
        this.healthManager = healthManager;
        this.config = config;

        this.chargeTimeMillis = config.getLong("charge-time-ms", 60000L);
        this.maxRange = config.getDouble("max-range", 20.0);
        this.durationMs = config.getLong("duration-ms", 8000L);
        this.damageBonus = config.getDouble("damage-bonus", 0.30);
        this.healBlockPercent = config.getDouble("heal-block-percent", 100.0);
        this.winHeal = config.getDouble("win-heal", 600.0);
        this.loseHeal = config.getDouble("lose-heal", 300.0);

        this.cost = new UltimateCost(cooldownManager, usageManager, "trialbycombat");
    }

    @Override
    public String getName() {
        return "Trial by Combat";
    }

    @Override
    public AbilityCost getCost() {
        return cost;
    }

    @Override
    public void onMatchStart(Player player) {
        ACTIVE.entrySet().removeIf(entry ->
                entry.getValue().first().equals(player.getUniqueId())
                        || entry.getValue().second().equals(player.getUniqueId()));
        cooldownManager.setCooldown(player, "trialbycombat", chargeTimeMillis);
    }

    @Override
    public boolean activate(Player player) {
        Player enemy = AbilityTargeting.findEnemyAlongRay(player, teamManager, maxRange);
        if (enemy == null) {
            player.sendMessage(MessageUtils.arenaPrefix() + MessageUtils.noValidPlayer());
            return false;
        }

        Duel duel = new Duel(player.getUniqueId(), enemy.getUniqueId(),
                System.currentTimeMillis() + durationMs, damageBonus);
        ACTIVE.put(player.getUniqueId(), duel);
        ACTIVE.put(enemy.getUniqueId(), duel);

        healthManager.addHealReduction(player, healBlockPercent, durationMs);
        healthManager.addHealReduction(enemy, healBlockPercent, durationMs);

        player.getWorld().playSound(player.getLocation(), Sound.ITEM_TRIDENT_THUNDER, 2.0f, 0.8f);
        player.getWorld().playSound(enemy.getLocation(), Sound.ITEM_TRIDENT_THUNDER, 2.0f, 0.8f);
        player.getWorld().spawnParticle(Particle.CRIT, player.getLocation().add(0, 1.0, 0),
                40, 0.5, 0.8, 0.5, 0.1);
        enemy.getWorld().spawnParticle(Particle.CRIT, enemy.getLocation().add(0, 1.0, 0),
                40, 0.5, 0.8, 0.5, 0.1);


        enemy.sendMessage(MessageUtils.arenaPrefix() + "§c" + player.getName()
                + "§c challenged you to a Trial by Combat!");

        startWatcher(duel);
        return true;
    }

    private void startWatcher(Duel duel) {
        new BukkitRunnable() {
            @Override
            public void run() {
                if (ACTIVE.get(duel.first()) != duel) {
                    cancel();
                    return;
                }

                Player first = Bukkit.getPlayer(duel.first());
                Player second = Bukkit.getPlayer(duel.second());

                if (first == null || second == null || !first.isOnline() || !second.isOnline()
                        || System.currentTimeMillis() >= duel.expiresAt()) {
                    finishDuel(duel);
                    cancel();
                    return;
                }

                boolean firstDown = healthManager.isEliminated(first);
                boolean secondDown = healthManager.isEliminated(second);

                if (firstDown || secondDown) {
                    finishDuel(duel);

                    if (firstDown && !secondDown) {
                        second.sendMessage(MessageUtils.arenaPrefix() + "§6You won the Trial by Combat!");
                        healthManager.heal(second, loseHeal, getName());
                    } else if (secondDown && !firstDown) {
                        first.sendMessage(MessageUtils.arenaPrefix() + "§6You won the Trial by Combat!");
                        healthManager.heal(first, winHeal, getName());

                    }

                    cancel();
                    return;
                }

                drawDuel(first, second);
            }
        }.runTaskTimer(plugin, 0L, 5L);
    }

    private void drawDuel(Player first, Player second) {
        Location a = first.getLocation().add(0, 1.0, 0);
        Location b = second.getLocation().add(0, 1.0, 0);

        if (!a.getWorld().equals(b.getWorld())) return;

        a.getWorld().spawnParticle(Particle.CRIT, a, 3, 0.3, 0.5, 0.3, 0.02);
        b.getWorld().spawnParticle(Particle.CRIT, b, 3, 0.3, 0.5, 0.3, 0.02);

        double distance = a.distance(b);
        int points = Math.max(2, (int) Math.ceil(distance / 1.0));
        Location point = a.clone();
        for (int i = 0; i < points; i++) {
            point.add((b.getX() - a.getX()) / points, (b.getY() - a.getY()) / points,
                    (b.getZ() - a.getZ()) / points);
            point.getWorld().spawnParticle(Particle.END_ROD, point, 1, 0.0, 0.0, 0.0, 0.0);
        }
    }

    private void finishDuel(Duel duel) {
        ACTIVE.remove(duel.first(), duel);
        ACTIVE.remove(duel.second(), duel);

        Player first = Bukkit.getPlayer(duel.first());
        Player second = Bukkit.getPlayer(duel.second());

        if (first != null) {
            healthManager.removeHealReduction(first, healBlockPercent, durationMs);
        }
        if (second != null) {
            healthManager.removeHealReduction(second, healBlockPercent, durationMs);
        }
    }

    /**
     * Called from the damage pipeline. Only damage between the two duelists is
     * amplified.
     */
    public static double getDamageMultiplier(Player attacker, Player victim) {
        if (attacker == null || victim == null) return 1.0;

        Duel duel = ACTIVE.get(attacker.getUniqueId());
        if (duel == null) return 1.0;
        if (System.currentTimeMillis() >= duel.expiresAt()) return 1.0;

        boolean firstAttacking = attacker.getUniqueId().equals(duel.first())
                && victim.getUniqueId().equals(duel.second());
        boolean secondAttacking = attacker.getUniqueId().equals(duel.second())
                && victim.getUniqueId().equals(duel.first());

        return firstAttacking || secondAttacking ? 1.0 + duel.damageBonus() : 1.0;
    }

    @Override
    public String getDescription() {
        return "Challenges one enemy to a duel for " + (durationMs / 1000.0) + "s. You both deal +"
                + (int) (damageBonus * 100) + "% damage to each other and neither can be healed. "
                + "Killing them heals you " + (int) winHeal
                + " if you die, they heal " + (int) loseHeal + ".";
    }

    @Override
    public List<AbilityStat> getStats() {
        return List.of(
                new AbilityStat("Range", (int) maxRange + " blocks"),
                new AbilityStat("Duration", (durationMs / 1000.0) + "s"),
                new AbilityStat("Mutual Damage", "+" + (int) (damageBonus * 100) + "%"),
                new AbilityStat("Healing", "Blocked during duel"),
                new AbilityStat("Win Heal", String.valueOf((int) winHeal)),
                new AbilityStat("Uses", "1 per match")
        );
    }
}
