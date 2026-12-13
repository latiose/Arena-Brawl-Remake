package org.latios.arenaBrawl.abilities.support;

import org.bukkit.entity.Player;
import org.latios.arenaBrawl.abilities.Ability;
import org.latios.arenaBrawl.abilities.AbilityCost;
import org.latios.arenaBrawl.abilities.AbilityStat;
import org.latios.arenaBrawl.abilities.CooldownManager;
import org.latios.arenaBrawl.abilities.config.AbilityConfig;
import org.latios.arenaBrawl.abilities.cost.CooldownCost;
import org.latios.arenaBrawl.abilities.structures.FlowerGardenStructure;
import org.latios.arenaBrawl.abilities.structures.StructureManager;
import org.latios.arenaBrawl.general.MessageUtils;
import org.latios.arenaBrawl.general.PlayerHealthManager;
import org.latios.arenaBrawl.team.TeamManager;
import org.latios.arenaBrawl.upgrades.CombatUpgradeManager;

import java.util.List;

public class FlowerGarden implements Ability {

    private final long cooldownMs;
    private final double healPerSecond;
    private final int durationSeconds;
    private final double ringRadius;
    private final int roseCount;
    private final double healRadius;
    private final int hitsToDestroy;

    private final AbilityCost cost;
    private final StructureManager structureManager;
    private final TeamManager teamManager;
    private final PlayerHealthManager healthManager;

    public FlowerGarden(CooldownManager cooldownManager, CombatUpgradeManager upgradeManager,
                        StructureManager structureManager, TeamManager teamManager,
                        PlayerHealthManager healthManager, AbilityConfig config) {
        this.cooldownMs = config.getLong("cooldown-ms", 40000L);
        this.healPerSecond = config.getDouble("heal-per-second", 50.0);
        this.durationSeconds = config.getInt("duration-seconds", 20);
        this.ringRadius = config.getDouble("radius", 3.0);
        this.roseCount = config.getInt("rose-count", 8);
        this.healRadius = config.getDouble("heal-radius", 4.0);
        this.hitsToDestroy = config.getInt("hits-to-destroy", 16);

        this.cost = new CooldownCost(cooldownManager, "flowergarden", cooldownMs, upgradeManager);
        this.structureManager = structureManager;
        this.teamManager = teamManager;
        this.healthManager = healthManager;
    }

    @Override
    public String getName() { return "Flower Garden"; }

    @Override
    public AbilityCost getCost() { return cost; }

    @Override
    public String getDescription() {
        return "Grows roses around you that heal nearby allies every second. "
                + "The roses wither after a while and can be destroyed with melee attacks.";
    }

    @Override
    public List<AbilityStat> getStats() {
        return List.of(
                new AbilityStat("Heal per second", (int) healPerSecond + " HP"),
                new AbilityStat("Duration", durationSeconds + "s"),
                new AbilityStat("Radius", (int) ringRadius + " blocks"),
                new AbilityStat("Heal radius", (int) healRadius + " blocks"),
                new AbilityStat("Melee hits to destroy", String.valueOf(hitsToDestroy)),
                new AbilityStat("Cooldown", (cooldownMs / 1000L) + "s")
        );
    }

    @Override
    public boolean activate(Player player) {
        FlowerGardenStructure structure = new FlowerGardenStructure(
                player, player.getLocation(), teamManager, healthManager, healPerSecond,
                durationSeconds, ringRadius, roseCount, healRadius, hitsToDestroy
        );

        if (!structure.hasBlocks()) {
            player.sendMessage(MessageUtils.arenaPrefix() + MessageUtils.noValidBlock());
            structure.remove();
            return false;
        }

        structureManager.register(structure);
        return true;
    }
}
