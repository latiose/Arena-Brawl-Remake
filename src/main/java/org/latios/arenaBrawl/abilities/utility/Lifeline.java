package org.latios.arenaBrawl.abilities.utility;

import org.bukkit.Bukkit;
import org.bukkit.GameMode;
import org.bukkit.Location;
import org.bukkit.Particle;
import org.bukkit.Sound;
import org.bukkit.entity.Player;
import org.bukkit.plugin.Plugin;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.util.Vector;
import org.latios.arenaBrawl.abilities.Ability;
import org.latios.arenaBrawl.abilities.AbilityCost;
import org.latios.arenaBrawl.abilities.AbilitySlot;
import org.latios.arenaBrawl.abilities.AbilityStat;
import org.latios.arenaBrawl.abilities.AbilityTargeting;
import org.latios.arenaBrawl.abilities.CooldownManager;
import org.latios.arenaBrawl.abilities.config.AbilityConfig;
import org.latios.arenaBrawl.abilities.cost.CooldownCost;
import org.latios.arenaBrawl.game.MatchManager;
import org.latios.arenaBrawl.general.MessageUtils;
import org.latios.arenaBrawl.general.SpeedBuffManager;
import org.latios.arenaBrawl.team.TeamManager;
import org.latios.arenaBrawl.upgrades.CombatUpgradeManager;

import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

/**
 * Tethers the caster to an ally. While the tether lasts both players move
 * slightly faster. Pressing the ability again pulls the ally to the caster and
 * ends the tether without paying the cooldown a second time.
 */
public class Lifeline implements Ability {

    private record Tether(UUID allyId, long expiresAt) {}

    private final long cooldownMs;
    private final double maxRange;
    private final long durationMs;
    private final int speedAmplifier;
    private final double pullDistance;

    private final Plugin plugin;
    private final TeamManager teamManager;
    private final SpeedBuffManager speedBuffManager;
    private final AbilityConfig config;
    private final AbilityCost cost;

    private final Map<UUID, Tether> tethers = new HashMap<>();
    private final Set<UUID> skipPayment = new HashSet<>();

    public Lifeline(Plugin plugin, CooldownManager cooldownManager, TeamManager teamManager,
                    SpeedBuffManager speedBuffManager, CombatUpgradeManager combatUpgradeManager,
                    AbilityConfig config) {
        this.plugin = plugin;
        this.teamManager = teamManager;
        this.speedBuffManager = speedBuffManager;
        this.config = config;

        this.cooldownMs = config.getLong("cooldown-ms", 30000L);
        this.maxRange = config.getDouble("max-range", 20.0);
        this.durationMs = config.getLong("duration-ms", 5000L);
        this.speedAmplifier = config.getInt("speed-amplifier", 1);
        this.pullDistance = config.getDouble("pull-distance", 1.5);

        this.cost = new LifelineCost(new CooldownCost(cooldownManager, "lifeline",
                cooldownMs, combatUpgradeManager));
    }

    @Override
    public String getName() {
        return "Lifeline";
    }

    @Override
    public AbilityCost getCost() {
        return cost;
    }

    @Override
    public boolean activate(Player player) {
        UUID playerId = player.getUniqueId();
        Tether active = tethers.get(playerId);

        if (active != null && hasActiveTether(player)) {
            Player ally = Bukkit.getPlayer(active.allyId());
            if (ally != null && ally.isOnline() && !ally.isDead()) {
                pullAlly(player, ally);
                tethers.remove(playerId);
                skipPayment.add(playerId);
                return true;
            }
            tethers.remove(playerId);
        }

        Player ally = AbilityTargeting.findAllyAlongRay(player, teamManager, maxRange);
        if (ally == null) {
            ally = findNearestAlly(player);
        }
        if (ally == null) {
            player.sendMessage(MessageUtils.arenaPrefix() + MessageUtils.noValidPlayer());
            return false;
        }

        tethers.put(playerId, new Tether(ally.getUniqueId(), System.currentTimeMillis() + durationMs));
        speedBuffManager.applyBuff(player, speedAmplifier, durationMs, "Lifeline");
        speedBuffManager.applyBuff(ally, speedAmplifier, durationMs, "Lifeline");

        player.getWorld().playSound(player.getLocation(), Sound.BLOCK_BEACON_ACTIVATE, 0.7f, 1.7f);
        ally.getWorld().playSound(ally.getLocation(), Sound.BLOCK_BEACON_ACTIVATE, 0.7f, 1.7f);
        player.getWorld().spawnParticle(Particle.END_ROD, player.getLocation().add(0, 1.0, 0),
                16, 0.3, 0.5, 0.3, 0.02);
        ally.getWorld().spawnParticle(Particle.END_ROD, ally.getLocation().add(0, 1.0, 0),
                16, 0.3, 0.5, 0.3, 0.02);


        startTetherVisuals(player, ally);
        return true;
    }

    private Player findNearestAlly(Player player) {
        MatchManager matchManager = config.getMatchManager();
        if (matchManager == null) return null;

        Player best = null;
        double bestDistance = maxRange * maxRange;

        for (Player candidate : matchManager.getMatchPlayers(player)) {
            if (candidate.equals(player) || candidate.isDead()
                    || candidate.getGameMode() == GameMode.SPECTATOR
                    || !candidate.getWorld().equals(player.getWorld())
                    || !teamManager.isAlly(player, candidate)) {
                continue;
            }

            double distance = candidate.getLocation().distanceSquared(player.getLocation());
            if (distance < bestDistance) {
                bestDistance = distance;
                best = candidate;
            }
        }
        return best;
    }

    private void pullAlly(Player player, Player ally) {
        Location destination = player.getLocation().clone();
        Vector offset = ally.getLocation().toVector().subtract(player.getLocation().toVector());
        offset.setY(0);
        if (offset.lengthSquared() > 1.0E-4) {
            offset.normalize().multiply(Math.max(0.5, pullDistance));
            destination.add(offset);
        }
        destination.setYaw(ally.getLocation().getYaw());
        destination.setPitch(ally.getLocation().getPitch());

        ally.teleport(destination);
        ally.getWorld().playSound(destination, Sound.ENTITY_ENDERMAN_TELEPORT, 1.0f, 1.5f);
        ally.getWorld().spawnParticle(Particle.REVERSE_PORTAL, destination.clone().add(0, 1.0, 0),
                24, 0.3, 0.5, 0.3, 0.05);


    }

    private void startTetherVisuals(Player player, Player ally) {
        UUID playerId = player.getUniqueId();
        UUID allyId = ally.getUniqueId();

        new BukkitRunnable() {
            @Override
            public void run() {
                Tether tether = tethers.get(playerId);
                Player currentAlly = Bukkit.getPlayer(allyId);

                if (tether == null
                        || System.currentTimeMillis() >= tether.expiresAt()
                        || !player.isOnline() || player.isDead()
                        || currentAlly == null || !currentAlly.isOnline() || currentAlly.isDead()
                        || !player.getWorld().equals(currentAlly.getWorld())) {
                    cancel();
                    return;
                }

                drawTether(player.getLocation().add(0, 1.0, 0),
                        currentAlly.getLocation().add(0, 1.0, 0));
            }
        }.runTaskTimer(plugin, 0L, 5L);
    }

    private void drawTether(Location from, Location to) {
        double distance = from.distance(to);
        int points = Math.max(2, (int) Math.ceil(distance / 0.6));
        Vector step = to.toVector().subtract(from.toVector()).multiply(1.0 / points);

        Location point = from.clone();
        for (int i = 0; i <= points; i++) {
            point.getWorld().spawnParticle(Particle.END_ROD, point, 1, 0.0, 0.0, 0.0, 0.0);
            point.add(step);
        }
    }

    private boolean hasActiveTether(Player player) {
        Tether tether = tethers.get(player.getUniqueId());
        if (tether == null) return false;

        if (System.currentTimeMillis() >= tether.expiresAt() || !player.isOnline()) {
            tethers.remove(player.getUniqueId());
            return false;
        }

        Player ally = Bukkit.getPlayer(tether.allyId());
        if (ally == null || !ally.isOnline() || ally.isDead()) {
            tethers.remove(player.getUniqueId());
            return false;
        }
        return true;
    }

    @Override
    public String getDescription() {
        return "Tethers you to an ally for " + (durationMs / 1000.0) + "s, granting both a small speed boost. "
                + "Press the ability again to pull your ally to your side.";
    }

    @Override
    public List<AbilityStat> getStats() {
        return List.of(
                new AbilityStat("Cooldown", (cooldownMs / 1000L) + "s"),
                new AbilityStat("Range", (int) maxRange + " blocks"),
                new AbilityStat("Tether Duration", (durationMs / 1000.0) + "s"),
                new AbilityStat("Reactivation", "Pull ally to you"),
                new AbilityStat("Speed", "Speed " + roman(speedAmplifier + 1))
        );
    }

    private static String roman(int level) {
        return switch (level) {
            case 1 -> "I";
            case 2 -> "II";
            case 3 -> "III";
            case 4 -> "IV";
            case 5 -> "V";
            default -> String.valueOf(level);
        };
    }

    /**
     * Reactivating an active tether is free: the cooldown already started when
     * the tether was first created.
     */
    private final class LifelineCost implements AbilityCost {

        private final CooldownCost delegate;

        private LifelineCost(CooldownCost delegate) {
            this.delegate = delegate;
        }

        @Override
        public boolean canPay(Player player) {
            return canPay(player, null);
        }

        @Override
        public boolean canPay(Player player, AbilitySlot slot) {
            if (hasActiveTether(player)) return true;
            return delegate.canPay(player, slot);
        }

        @Override
        public void pay(Player player) {
            pay(player, null);
        }

        @Override
        public void pay(Player player, AbilitySlot slot) {
            if (skipPayment.remove(player.getUniqueId())) {
                return;
            }
            delegate.pay(player, slot);
        }

        @Override
        public String describeRemaining(Player player) {
            return delegate.describeRemaining(player);
        }

        @Override
        public int getRemainingSeconds(Player player) {
            return delegate.getRemainingSeconds(player);
        }

        @Override
        public String getBaseCostDescription() {
            return delegate.getBaseCostDescription();
        }
    }
}
