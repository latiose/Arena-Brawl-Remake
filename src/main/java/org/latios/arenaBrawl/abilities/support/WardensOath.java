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

/**
 * Self-only orbit shield. Each Warden's Oath charge blocks one hit, heals the
 * caster, and strikes the attacker back for damage.
 */
public class WardensOath implements Ability {

    private final long cooldownMs;
    private final AbilityCost cost;
    private final OrbitShieldManager orbitShieldManager;

    public WardensOath(CooldownManager cooldownManager, OrbitShieldManager orbitShieldManager,
                       CombatUpgradeManager combatUpgradeManager, AbilityConfig config) {
        this.cooldownMs = config.getLong("cooldown-ms", 30000L);
        this.cost = new CooldownCost(cooldownManager, "wardensoath", cooldownMs, combatUpgradeManager);
        this.orbitShieldManager = orbitShieldManager;
    }

    @Override
    public String getName() {
        return OrbitShieldType.WARDENS_OATH.getDisplayName();
    }

    @Override
    public AbilityCost getCost() {
        return cost;
    }

    @Override
    public boolean activate(Player player) {
        orbitShieldManager.activate(player, OrbitShieldType.WARDENS_OATH);
        player.getWorld().spawnParticle(
                OrbitShieldType.WARDENS_OATH.getActivationParticle(),
                player.getLocation().add(0, 1.0, 0), 24, 0.5, 1.0, 0.5
        );
        return true;
    }

    @Override
    public String getDescription() {
        return "Surrounds you with " + OrbitShieldType.WARDENS_OATH.getChargeCount()
                + " oath charges. Each charge blocks one hit, heals you "
                + (int) OrbitShieldType.WARDENS_OATH.getHealPerCharge()
                + " HP, and deals " + (int) OrbitShieldType.WARDENS_OATH.getDamagePerCharge()
                + " damage to the attacker.";
    }

    @Override
    public List<AbilityStat> getStats() {
        return List.of(
                new AbilityStat("Cooldown", (cooldownMs / 1000L) + "s"),
                new AbilityStat("Charges", String.valueOf(OrbitShieldType.WARDENS_OATH.getChargeCount())),
                new AbilityStat("Heal per Charge", "+" + (int) OrbitShieldType.WARDENS_OATH.getHealPerCharge()),
                new AbilityStat("Thorns Damage", String.valueOf((int) OrbitShieldType.WARDENS_OATH.getDamagePerCharge())),
                new AbilityStat("Duration", (OrbitShieldType.WARDENS_OATH.getDurationMillis() / 1000L) + "s")
        );
    }
}
