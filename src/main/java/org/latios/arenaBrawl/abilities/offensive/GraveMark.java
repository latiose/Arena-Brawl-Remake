package org.latios.arenaBrawl.abilities.offensive;

import org.bukkit.Bukkit;
import org.bukkit.Color;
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
import org.latios.arenaBrawl.abilities.AbilityTargeting;
import org.latios.arenaBrawl.abilities.config.AbilityConfig;
import org.latios.arenaBrawl.abilities.cost.EnergyCost;
import org.latios.arenaBrawl.general.CombatService;
import org.latios.arenaBrawl.general.EnergyManager;
import org.latios.arenaBrawl.general.MessageUtils;
import org.latios.arenaBrawl.general.PlayerHealthManager;
import org.latios.arenaBrawl.team.TeamManager;

import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * Brands an enemy. A portion of all damage the brand's caster and their ally
 * deal to the branded target is stored and then detonates when the brand ends.
 * Multiple marks can be active on the same target at the same time, and each
 * one stores and detonates independently.
 */
public class GraveMark implements Ability {

    private static final class Brand {
        private final UUID casterId;
        private final long expiresAt;
        private final double storedPercent;
        private final double maxStored;
        private double stored;

        private Brand(UUID casterId, long expiresAt, double storedPercent, double maxStored) {
            this.casterId = casterId;
            this.expiresAt = expiresAt;
            this.storedPercent = storedPercent;
            this.maxStored = maxStored;
        }
    }

    private static final Map<UUID, List<Brand>> BRANDS = new ConcurrentHashMap<>();

    private final double damage;
    private final double energyCost;
    private final double maxRange;
    private final long brandDurationMs;
    private final double storedPercent;
    private final double maxStored;

    private final Plugin plugin;
    private final AbilityCost cost;
    private final TeamManager teamManager;
    private final CombatService combatService;
    private final PlayerHealthManager healthManager;

    public GraveMark(Plugin plugin, EnergyManager energyManager, TeamManager teamManager,
                     CombatService combatService, PlayerHealthManager healthManager,
                     AbilityConfig config) {
        this.plugin = plugin;
        this.teamManager = teamManager;
        this.combatService = combatService;
        this.healthManager = healthManager;

        this.damage = config.getDouble("damage", 70.0);
        this.energyCost = config.getDouble("energy-cost", 65.0);
        this.maxRange = config.getDouble("max-range", 20.0);
        this.brandDurationMs = config.getLong("brand-duration-ms", 4000L);
        this.storedPercent = config.getDouble("stored-percent", 0.35);
        this.maxStored = config.getDouble("max-stored", 300.0);

        this.cost = new EnergyCost(energyManager, energyCost);
    }

    @Override
    public String getName() {
        return "Grave Mark";
    }

    @Override
    public void onMatchStart(Player player) {
        UUID playerId = player.getUniqueId();

        for (Map.Entry<UUID, List<Brand>> entry : BRANDS.entrySet()) {
            if (entry.getKey().equals(playerId)) {
                BRANDS.remove(entry.getKey(), entry.getValue());
                continue;
            }

            entry.getValue().removeIf(brand -> brand.casterId.equals(playerId));
            if (entry.getValue().isEmpty()) {
                BRANDS.remove(entry.getKey(), entry.getValue());
            }
        }
    }

    @Override
    public AbilityCost getCost() {
        return cost;
    }

    @Override
    public boolean activate(Player player) {
        Player target = AbilityTargeting.findEnemyAlongRay(player, teamManager, maxRange);
        if (target == null) {
            player.sendMessage(MessageUtils.arenaPrefix() + MessageUtils.noValidPlayer());
            return false;
        }

        Location impact = target.getLocation().add(0, target.getHeight() * 0.5, 0);
        player.getWorld().playSound(player.getLocation(), Sound.ITEM_TRIDENT_RIPTIDE_1, 1.1f, 1.5f);
        player.getWorld().playSound(player.getLocation(), Sound.ENTITY_WITHER_SHOOT, 0.6f, 1.7f);

        combatService.applyAbilityDamage(player, target, damage, getName(), impact);

        long now = System.currentTimeMillis();
        Brand brand = new Brand(player.getUniqueId(), now + brandDurationMs, storedPercent, maxStored);
        BRANDS.computeIfAbsent(target.getUniqueId(), ignored -> new CopyOnWriteArrayList<>()).add(brand);

        target.getWorld().playSound(target.getLocation(), Sound.ENTITY_WITHER_HURT, 1.0f, 0.8f);
        target.getWorld().spawnParticle(Particle.SOUL, impact, 20, 0.4, 0.6, 0.4, 0.02);
        target.getWorld().spawnParticle(Particle.DUST, impact, 18, 0.35, 0.5, 0.35, 0.0,
                new Particle.DustOptions(Color.fromRGB(110, 20, 150), 1.4f));

        startDetonation(target.getUniqueId(), brand);
        return true;
    }

    private void startDetonation(UUID victimId, Brand brand) {
        new BukkitRunnable() {
            @Override
            public void run() {
                List<Brand> brands = BRANDS.get(victimId);
                if (brands == null || !brands.remove(brand)) {
                    return;
                }
                if (brands.isEmpty()) {
                    BRANDS.remove(victimId, brands);
                }

                Player victim = Bukkit.getPlayer(victimId);
                if (victim == null || !victim.isOnline() || victim.isDead()
                        || victim.getGameMode() == GameMode.SPECTATOR
                        || healthManager.isEliminated(victim)) {
                    return;
                }

                double stored = brand.stored;
                if (stored <= 0.0) {
                    return;
                }

                Player caster = Bukkit.getPlayer(brand.casterId);
                Location impact = victim.getLocation().add(0, victim.getHeight() * 0.5, 0);

                combatService.applyAbilityDamage(caster, victim, stored, getName(), impact);

                victim.getWorld().playSound(victim.getLocation(), Sound.ENTITY_WITHER_DEATH, 0.7f, 1.4f);
                victim.getWorld().spawnParticle(Particle.SOUL_FIRE_FLAME, impact, 24, 0.4, 0.6, 0.4, 0.05);
                victim.getWorld().spawnParticle(Particle.DUST, impact, 30, 0.5, 0.7, 0.5, 0.02,
                        new Particle.DustOptions(Color.fromRGB(130, 0, 180), 1.6f));
            }
        }.runTaskLater(plugin, Math.max(1L, brandDurationMs / 50L));
    }

    /**
     * Called from the damage pipeline. Only each brand's owner and their ally
     * feed that brand, so enemy damage does not increase the stored detonation.
     */
    public static void onDamageDealt(Player attacker, Player victim, double damage,
                                     TeamManager teamManager) {
        if (attacker == null || victim == null || damage <= 0.0) return;

        List<Brand> brands = BRANDS.get(victim.getUniqueId());
        if (brands == null || brands.isEmpty()) return;

        long now = System.currentTimeMillis();

        for (Brand brand : brands) {
            if (now >= brand.expiresAt) {
                brands.remove(brand);
                continue;
            }

            if (attacker.getUniqueId().equals(brand.casterId)) {
                brand.stored = Math.min(brand.maxStored,
                        brand.stored + damage * brand.storedPercent);
                continue;
            }

            Player caster = Bukkit.getPlayer(brand.casterId);
            if (caster == null || !caster.isOnline()) continue;

            if (teamManager == null || !teamManager.isAlly(caster, attacker)) continue;

            brand.stored = Math.min(brand.maxStored,
                    brand.stored + damage * brand.storedPercent);
        }

        if (brands.isEmpty()) {
            BRANDS.remove(victim.getUniqueId(), brands);
        }
    }

    @Override
    public String getDescription() {
        return "Hurls a cursed bolt that deals " + (int) damage + " damage and brands the target for "
                + (brandDurationMs / 1000.0) + "s. "
                + (int) Math.round(storedPercent * 100) + "% of all damage you and your ally deal to the "
                + "branded target is stored (up to " + (int) maxStored + ") and detonates when the brand ends. "
                + "Multiple marks can be active at once.";
    }

    @Override
    public List<AbilityStat> getStats() {
        return List.of(
                new AbilityStat("Damage", String.valueOf((int) damage)),
                new AbilityStat("Energy Cost", String.valueOf((int) energyCost)),
                new AbilityStat("Range", (int) maxRange + " blocks"),
                new AbilityStat("Brand Duration", (brandDurationMs / 1000.0) + "s"),
                new AbilityStat("Stored Damage", (int) Math.round(storedPercent * 100) + "%"),
                new AbilityStat("Max Stored", String.valueOf((int) maxStored)),
                new AbilityStat("Stacking", "Multiple marks")
        );
    }
}
