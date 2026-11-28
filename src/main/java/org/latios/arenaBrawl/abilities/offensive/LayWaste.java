package org.latios.arenaBrawl.abilities.offensive;

import org.bukkit.FluidCollisionMode;
import org.bukkit.Location;
import org.bukkit.Particle;
import org.bukkit.Sound;
import org.bukkit.block.Block;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.util.RayTraceResult;
import org.latios.arenaBrawl.ArenaBrawlPlugin;
import org.latios.arenaBrawl.abilities.Ability;
import org.latios.arenaBrawl.abilities.AbilityCost;
import org.latios.arenaBrawl.abilities.AbilityStat;
import org.latios.arenaBrawl.abilities.config.AbilityConfig;
import org.latios.arenaBrawl.abilities.cost.EnergyCost;
import org.latios.arenaBrawl.general.CombatService;
import org.latios.arenaBrawl.general.EnergyManager;
import org.latios.arenaBrawl.general.MessageUtils;
import org.latios.arenaBrawl.team.TeamManager;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class LayWaste implements Ability {

    private final double damage;
    private final double energyCost;
    private final double maxTargetDistance;
    private final double radius;
    private final double multiTargetDamageMultiplier;
    private final long delayTicks;
    private final AbilityConfig config;
    private final AbilityCost cost;
    private final TeamManager teamManager;
    private final CombatService combatService;

    public LayWaste(EnergyManager energyManager, TeamManager teamManager,
                    CombatService combatService, AbilityConfig config) {
        this.damage = config.getDouble("damage", 110.0);
        this.energyCost = config.getDouble("energy-cost", 30.0);
        this.maxTargetDistance = config.getDouble("max-target-distance", 15.0);
        this.radius = config.getDouble("radius", 1.5);
        this.multiTargetDamageMultiplier = Math.max(
                0.0,
                Math.min(1.0, config.getDouble("multi-target-damage-multiplier", 0.75))
        );
        this.delayTicks = config.getLong("delay-ticks", 10L);
        this.cost = new EnergyCost(energyManager, energyCost);
        this.teamManager = teamManager;
        this.combatService = combatService;
        this.config = config;
    }

    @Override
    public String getName() { return "Lay Waste"; }

    @Override
    public AbilityCost getCost() { return cost; }

    @Override
    public String getDescription() {
        return "Marks a targeted block that explodes after " + (delayTicks * 0.05) + " seconds, dealing damage to enemies in the area.";
    }

    @Override
    public List<AbilityStat> getStats() {
        return List.of(
                new AbilityStat("Damage", String.valueOf((int) damage)),
                new AbilityStat("Energy Cost", String.valueOf((int) energyCost)),
                new AbilityStat("Delay", (delayTicks * 0.05) + "s"),
                new AbilityStat("Radius", radius + " blocks"),
                new AbilityStat("Multi-target Damage",
                        (int) (multiTargetDamageMultiplier * 100) + "% per additional target")
        );
    }

    @Override
    public boolean activate(Player player) {
        RayTraceResult result = player.getWorld().rayTraceBlocks(
                player.getEyeLocation(),
                player.getEyeLocation().getDirection(),
                maxTargetDistance,
                FluidCollisionMode.NEVER,
                true
        );

        if (result == null || result.getHitBlock() == null) {
           player.sendMessage(MessageUtils.arenaPrefix() + MessageUtils.noValidBlock());
            return false;
        }

        Block hitBlock = result.getHitBlock();

        if (result.getHitBlockFace() != null && result.getHitBlockFace().getModY() < 0) {
            player.sendMessage(MessageUtils.arenaPrefix() + MessageUtils.noValidBlock());
            return false;
        }

        Location targetLocation = result.getHitPosition().toLocation(player.getWorld());

        player.getWorld().playSound(player.getLocation(), Sound.BLOCK_CONDUIT_ATTACK_TARGET, 10.0f, 1.8f);

        new BukkitRunnable() {
            int ticksElapsed = 0;

            @Override
            public void run() {
                ticksElapsed++;

                if (ticksElapsed < delayTicks) {
                    drawIndicatorCircle(targetLocation, radius);
                    if (ticksElapsed % 3 == 0) {
                        targetLocation.getWorld().playSound(targetLocation, Sound.BLOCK_AMETHYST_BLOCK_CHIME, 0.4f, 2.0f);
                    }
                    return;
                }

                cancel();

                targetLocation.getWorld().spawnParticle(Particle.SOUL_FIRE_FLAME, targetLocation, 35, 0.6, 0.4, 0.6, 0.08);
                targetLocation.getWorld().spawnParticle(Particle.EXPLOSION, targetLocation, 2, 0.2, 0.2, 0.2, 0.0);
                player.getWorld().playSound(player.getLocation(), Sound.ENTITY_GENERIC_EXPLODE, 10.0f, 1.8f);
                player.getWorld().playSound(player.getLocation(), Sound.ENTITY_EVOKER_CAST_SPELL, 10.0f, 1.2f);

                Set<Player> targetsToHit = new HashSet<>();
                for (Entity entity : targetLocation.getWorld().getNearbyEntities(targetLocation, radius, radius + 1.5, radius)) {
                    if (entity instanceof Player victim && !victim.equals(player)) {
                        if (teamManager.isEnemy(player, victim)) {
                            targetsToHit.add(victim);
                        }
                    }
                }

                double targetDamage = damage;
                for (int i = 1; i < targetsToHit.size(); i++) {
                    targetDamage *= multiTargetDamageMultiplier;
                }

                for (Player victim : targetsToHit) {
                    combatService.applyAbilityDamage(
                            player,
                            victim,
                            targetDamage,
                            getName(),
                            targetLocation
                    );
                }
            }
        }.runTaskTimer(ArenaBrawlPlugin.getInstance(), 0L, 1L);

        return true;
    }

    private void drawIndicatorCircle(Location center, double radius) {
        int points = 20;
        for (int i = 0; i < points; i++) {
            double angle = i * (2 * Math.PI / points);
            double x = radius * Math.cos(angle);
            double z = radius * Math.sin(angle);

            Location pLoc = center.clone().add(x, 0.05, z);
            pLoc.getWorld().spawnParticle(
                    Particle.DUST,
                    pLoc,
                    1,
                    new Particle.DustOptions(org.bukkit.Color.fromRGB(220, 40, 40), 1.0f)
            );
        }
    }
}