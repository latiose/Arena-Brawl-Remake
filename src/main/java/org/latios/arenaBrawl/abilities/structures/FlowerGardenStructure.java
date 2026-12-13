package org.latios.arenaBrawl.abilities.structures;

import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.Particle;
import org.bukkit.Sound;
import org.bukkit.World;
import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.latios.arenaBrawl.general.PlayerHealthManager;
import org.latios.arenaBrawl.team.TeamManager;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class FlowerGardenStructure extends PlacedStructure implements DestructibleStructure {

    private final double healPerSecond;
    private final double healRadius;
    private final long durationMillis;
    private final int meleeHitsToDestroy;

    private final List<Block> placedBlocks = new ArrayList<>();
    private final TeamManager teamManager;
    private final PlayerHealthManager healthManager;

    private long lastHealAt;
    private int remainingHits;

    public FlowerGardenStructure(Player owner, Location center, TeamManager teamManager,
                                 PlayerHealthManager healthManager, double healPerSecond,
                                 int durationSeconds, double ringRadius, int roseCount,
                                 double healRadius, int hitsToDestroy) {
        super(owner, center.getBlock().getLocation());
        this.teamManager = teamManager;
        this.healthManager = healthManager;
        this.healPerSecond = healPerSecond;
        this.healRadius = healRadius;
        this.durationMillis = Math.max(1, durationSeconds) * 1000L;
        this.meleeHitsToDestroy = Math.max(1, hitsToDestroy);
        this.remainingHits = this.meleeHitsToDestroy;
        this.lastHealAt = System.currentTimeMillis();

        build(center, ringRadius, roseCount);
    }

    private void build(Location center, double ringRadius, int roseCount) {
        World world = center.getWorld();
        if (world == null) return;

        int count = Math.max(1, roseCount);
        for (int i = 0; i < count; i++) {
            double angle = (2 * Math.PI * i) / count;
            int x = center.getBlockX() + (int) Math.round(Math.cos(angle) * ringRadius);
            int z = center.getBlockZ() + (int) Math.round(Math.sin(angle) * ringRadius);

            Block ground = findGround(world, x, center.getBlockY(), z);
            if (ground == null) continue;

            Block rose = ground.getRelative(BlockFace.UP);
            if (!isReplaceable(rose.getType())) continue;
            if (StructureBlockRegistry.isOwnedByOther(rose, this)) continue;

            StructureBlockRegistry.claim(rose, this);
            rose.setType(Material.POPPY, false);
            placedBlocks.add(rose);
        }
    }

    private Block findGround(World world, int x, int baseY, int z) {
        for (int dy = 1; dy >= -3; dy--) {
            Block candidate = world.getBlockAt(x, baseY + dy, z);
            if (!candidate.getType().isSolid()) continue;

            Block above = candidate.getRelative(BlockFace.UP);
            if (isReplaceable(above.getType())) {
                return candidate;
            }
        }
        return null;
    }

    private static boolean isReplaceable(Material material) {
        return material.isAir()
                || material == Material.SHORT_GRASS
                || material == Material.TALL_GRASS
                || material == Material.SNOW
                || material.name().endsWith("_CARPET");
    }

    public boolean hasBlocks() {
        return !placedBlocks.isEmpty();
    }

    @Override
    public boolean tick() {
        long now = System.currentTimeMillis();

        if (now - lastHealAt >= 1000L) {
            lastHealAt = now;
            healNearbyAllies();
        }

        return now - getPlacedAt() >= durationMillis;
    }

    private void healNearbyAllies() {
        Player owner = getOwner();
        if (owner == null) return;
        if (placedBlocks.isEmpty()) return;

        Location center = getLocation().clone().add(0.5, 1, 0.5);
        Set<Player> healed = new HashSet<>();

        for (Entity nearby : center.getWorld().getNearbyEntities(center, healRadius, healRadius, healRadius)) {
            if (nearby instanceof Player candidate
                    && (candidate.equals(owner) || teamManager.isAlly(owner, candidate))
                    && !healed.contains(candidate)) {
                if (candidate.equals(owner)) {
                    healthManager.heal(owner, healPerSecond, "Flower Garden");
                } else {
                    healthManager.healAlly(owner, candidate, healPerSecond, "Flower Garden");
                }
                healed.add(candidate);
            }
        }

        if (healed.isEmpty()) return;

        center.getWorld().spawnParticle(Particle.HEART, center, 12, 1, 0.5, 1, 0.02);
        center.getWorld().spawnParticle(Particle.HAPPY_VILLAGER, center, 10, 1, 0.5, 1);
    }

    @Override
    public boolean registerHit(Player attacker) {
        if (!canHit(attacker)) return false;

        remainingHits--;
        getLocation().getWorld().spawnParticle(Particle.CRIT,
                getLocation().clone().add(0.5, 0.5, 0.5), 10, 1.0, 0.5, 1.0, 0.05);
        getLocation().getWorld().playSound(getLocation(), Sound.BLOCK_GRASS_HIT, 1f, 1f);

        return remainingHits <= 0;
    }

    @Override
    public boolean canHit(Player attacker) {
        Player owner = getOwner();
        return owner == null || teamManager.isEnemy(owner, attacker);
    }

    @Override
    public int getHealthPercentage() {
        return (int) Math.ceil(((double) remainingHits / meleeHitsToDestroy) * 100);
    }

    @Override
    public String getStructureName() {
        return "Flower Garden";
    }

    @Override
    public void remove() {
        for (Block block : placedBlocks) {
            StructureBlockRegistry.release(block, this);
        }
        StructureBlockRegistry.releaseAll(this);
        placedBlocks.clear();

        if (getLocation().getWorld() != null) {
            getLocation().getWorld().spawnParticle(Particle.POOF,
                    getLocation().clone().add(0.5, 0.5, 0.5), 20, 1.0, 0.5, 1.0, 0.01);
            getLocation().getWorld().playSound(getLocation(), Sound.BLOCK_GRASS_BREAK, 1f, 1f);
        }
    }

    @Override
    public List<Block> getOccupiedBlocks() {
        return placedBlocks;
    }
}
