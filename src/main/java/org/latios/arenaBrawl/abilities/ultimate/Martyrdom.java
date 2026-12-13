package org.latios.arenaBrawl.abilities.ultimate;

import org.bukkit.Location;
import org.bukkit.Particle;
import org.bukkit.Sound;
import org.bukkit.entity.Player;
import org.latios.arenaBrawl.abilities.Ability;
import org.latios.arenaBrawl.abilities.AbilityCost;
import org.latios.arenaBrawl.abilities.AbilityStat;
import org.latios.arenaBrawl.abilities.CooldownManager;
import org.latios.arenaBrawl.abilities.UsageManager;
import org.latios.arenaBrawl.abilities.config.AbilityConfig;
import org.latios.arenaBrawl.abilities.cost.UltimateCost;
import org.latios.arenaBrawl.general.MessageUtils;
import org.latios.arenaBrawl.general.PlayerHealthManager;
import org.latios.arenaBrawl.general.ShieldManager;
import org.latios.arenaBrawl.powerups.DamageBuffManager;

import java.util.List;

/**
 * The caster sacrifices half of their current health to empower themselves
 * with a large damage boost and a damage-reduction shield. It cannot be used
 * on allies.
 */
public class Martyrdom implements Ability {

    private final long chargeTimeMillis;
    private final double sacrificePercent;
    private final double damageBonus;
    private final double damageReduction;
    private final long buffDurationMs;

    private final CooldownManager cooldownManager;
    private final PlayerHealthManager healthManager;
    private final DamageBuffManager damageBuffManager;
    private final ShieldManager shieldManager;
    private final AbilityCost cost;

    public Martyrdom(CooldownManager cooldownManager, UsageManager usageManager,
                     PlayerHealthManager healthManager, DamageBuffManager damageBuffManager,
                     ShieldManager shieldManager, AbilityConfig config) {
        this.cooldownManager = cooldownManager;
        this.healthManager = healthManager;
        this.damageBuffManager = damageBuffManager;
        this.shieldManager = shieldManager;

        this.chargeTimeMillis = config.getLong("charge-time-ms", 60000L);
        this.sacrificePercent = config.getDouble("sacrifice-percent", 0.5);
        this.damageBonus = config.getDouble("damage-bonus", 0.80);
        this.damageReduction = config.getDouble("damage-reduction", 0.80);
        this.buffDurationMs = config.getLong("buff-duration-ms", 10000L);

        this.cost = new UltimateCost(cooldownManager, usageManager, "martyrdom");
    }

    @Override
    public String getName() {
        return "Martyrdom";
    }

    @Override
    public AbilityCost getCost() {
        return cost;
    }

    @Override
    public void onMatchStart(Player player) {
        cooldownManager.setCooldown(player, "martyrdom", chargeTimeMillis);
    }

    @Override
    public boolean activate(Player player) {
        double before = healthManager.getHealth(player);
        double sacrifice = before * sacrificePercent;

        double lostAmount = 0.0;
        if (sacrifice > 0.0) {
            healthManager.damage(player, sacrifice);
            lostAmount = before - healthManager.getHealth(player);
        }

        damageBuffManager.applyBuff(player, 1.0 + damageBonus, buffDurationMs, "Martyrdom");
        shieldManager.applyShield(player, damageReduction, buffDurationMs, "Martyrdom");

        Location center = player.getLocation().add(0, 1.0, 0);
        player.getWorld().playSound(player.getLocation(), Sound.ITEM_TOTEM_USE, 1.0f, 0.8f);
        player.getWorld().playSound(player.getLocation(), Sound.BLOCK_BEACON_ACTIVATE, 1.0f, 1.4f);
        player.getWorld().spawnParticle(Particle.TOTEM_OF_UNDYING, center, 50, 0.5, 0.8, 0.5, 0.2);
        player.getWorld().spawnParticle(Particle.HEART, center, 20, 0.4, 0.5, 0.4, 0.0);
        player.getWorld().spawnParticle(Particle.END_ROD, center, 30, 0.4, 0.7, 0.4, 0.02);
        return true;
    }

    @Override
    public String getDescription() {
        return "Sacrifices half of your current HP to gain +"
                + (int) (damageBonus * 100) + "% damage and a "
                + (int) (damageReduction * 100) + "% damage-reduction shield for "
                + (buffDurationMs / 1000.0) + "s.";
    }

    @Override
    public List<AbilityStat> getStats() {
        return List.of(
                new AbilityStat("Self Sacrifice", (int) (sacrificePercent * 100) + "% current HP"),
                new AbilityStat("Damage", "+" + (int) (damageBonus * 100) + "%"),
                new AbilityStat("Shield", (int) (damageReduction * 100) + "% reduction"),
                new AbilityStat("Duration", (buffDurationMs / 1000.0) + "s"),
                new AbilityStat("Uses", "1 per match")
        );
    }
}
