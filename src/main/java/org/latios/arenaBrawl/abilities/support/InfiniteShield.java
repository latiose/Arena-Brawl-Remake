package org.latios.arenaBrawl.abilities.support;

import org.bukkit.entity.Player;
import org.latios.arenaBrawl.abilities.Ability;
import org.latios.arenaBrawl.abilities.AbilityCost;
import org.latios.arenaBrawl.abilities.AbilityStat;
import org.latios.arenaBrawl.abilities.CooldownManager;
import org.latios.arenaBrawl.abilities.OrbitShieldManager;
import org.latios.arenaBrawl.abilities.OrbitShieldType;
import org.latios.arenaBrawl.abilities.config.AbilityConfig;
import org.latios.arenaBrawl.abilities.cost.CooldownCost;
import org.latios.arenaBrawl.upgrades.CombatUpgradeManager;

import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public class InfiniteShield implements Ability {

    private static final Map<UUID, Integer> MAX_CHARGES = new ConcurrentHashMap<>();

    public static void clear(Player player) {
        MAX_CHARGES.remove(player.getUniqueId());
    }

    private final long cooldownMs;
    private final int chargeGainPerUse;
    private final AbilityCost cost;
    private final OrbitShieldManager orbitShieldManager;

    public InfiniteShield(CooldownManager cooldownManager, OrbitShieldManager orbitShieldManager,
                          CombatUpgradeManager combatUpgradeManager, AbilityConfig config) {
        this.cooldownMs = config.getLong("cooldown-ms", 30000L);
        this.chargeGainPerUse = Math.max(0, config.getInt("charge-gain-per-use", 1));
        this.cost = new CooldownCost(cooldownManager, "infiniteshield", cooldownMs, combatUpgradeManager);
        this.orbitShieldManager = orbitShieldManager;
    }

    @Override
    public String getName() { return OrbitShieldType.INFINITE_SHIELD.getDisplayName(); }

    @Override
    public AbilityCost getCost() { return cost; }

    @Override
    public void onMatchStart(Player player) {
        clear(player);
    }

    @Override
    public boolean activate(Player player) {
        int currentMax = MAX_CHARGES.getOrDefault(player.getUniqueId(),
                OrbitShieldType.INFINITE_SHIELD.getChargeCount());

        orbitShieldManager.activate(player, OrbitShieldType.INFINITE_SHIELD, currentMax);
        MAX_CHARGES.put(player.getUniqueId(), currentMax + chargeGainPerUse);

        player.getWorld().spawnParticle(
                OrbitShieldType.INFINITE_SHIELD.getActivationParticle(), player.getLocation(), 20, 0.5, 1, 0.5
        );
        return true;
    }

    @Override
    public String getDescription() {
        return "Blocks the next attacks and heals the user on every hit. Each use increases its maximum charges.";
    }

    @Override
    public List<AbilityStat> getStats() {
        return List.of(
                new AbilityStat("Heal", (int) OrbitShieldType.INFINITE_SHIELD.getHealPerCharge() + " HP"),
                new AbilityStat("Starting charges", String.valueOf(OrbitShieldType.INFINITE_SHIELD.getChargeCount())),
                new AbilityStat("Charge growth", "+" + chargeGainPerUse + " per use"),
                new AbilityStat("Duration", (OrbitShieldType.INFINITE_SHIELD.getDurationMillis() / 1000L) + "s"),
                new AbilityStat("Cooldown", (cooldownMs / 1000L) + "s")
        );
    }
}
