package org.latios.arenaBrawl.abilities.utility;

import org.bukkit.Location;
import org.bukkit.Particle;
import org.bukkit.Sound;
import org.bukkit.entity.Player;
import org.latios.arenaBrawl.abilities.Ability;
import org.latios.arenaBrawl.abilities.AbilityCost;
import org.latios.arenaBrawl.abilities.AbilityStat;
import org.latios.arenaBrawl.abilities.CooldownManager;
import org.latios.arenaBrawl.abilities.TeleportSafety;
import org.latios.arenaBrawl.abilities.config.AbilityConfig;
import org.latios.arenaBrawl.abilities.cost.CooldownCost;
import org.latios.arenaBrawl.general.MessageUtils;
import org.latios.arenaBrawl.upgrades.CombatUpgradeManager;

import java.util.List;

public class Blink implements Ability {

    private final double maxDistance;
    private final long cooldownMs;
    private final AbilityCost cost;
    private final AbilityConfig config;

    public Blink(CooldownManager cooldownManager, CombatUpgradeManager combatUpgradeManager,
                 AbilityConfig config) {
        this.maxDistance = config.getDouble("max-distance", 10.0);
        this.cooldownMs = config.getLong("cooldown-ms", 18000L);
        this.cost = new CooldownCost(cooldownManager, "blink", cooldownMs, combatUpgradeManager);
        this.config = config;
    }

    @Override
    public String getName() {
        return "Blink";
    }

    @Override
    public AbilityCost getCost() {
        return cost;
    }

    @Override
    public String getDescription() {
        return "Instantly teleports a short distance in the direction you are looking. Stops at walls.";
    }

    @Override
    public List<AbilityStat> getStats() {
        return List.of(
                new AbilityStat("Distance", (int) maxDistance + " blocks"),
                new AbilityStat("Cooldown", (cooldownMs / 1000L) + "s")
        );
    }

    @Override
    public boolean activate(Player player) {
        Location origin = player.getLocation();

        // Walk forward from the feet, stopping before any block, so it cannot
        // clip through the floor when looking down. It only lands where there
        // is solid ground below instead of over the void.
        Location lastSafe = TeleportSafety.findFeetDestination(player, maxDistance, 1.0);
        if (lastSafe == null) {
            player.sendMessage(MessageUtils.arenaPrefix() + MessageUtils.noValidBlock());
            return false;
        }

        lastSafe.setYaw(origin.getYaw());
        lastSafe.setPitch(origin.getPitch());

        origin.getWorld().spawnParticle(Particle.PORTAL, origin.clone().add(0, 1, 0), 25, 0.3, 0.6, 0.3, 0.2);
        player.teleport(lastSafe);
        player.setFallDistance(0);
        lastSafe.getWorld().spawnParticle(Particle.PORTAL, lastSafe.clone().add(0, 1, 0), 25, 0.3, 0.6, 0.3, 0.2);
        player.getWorld().playSound(player.getLocation(), Sound.ENTITY_ENDERMAN_TELEPORT, 10.0f, 1.6f);

        return true;
    }
}
