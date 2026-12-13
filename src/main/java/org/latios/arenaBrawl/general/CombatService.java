package org.latios.arenaBrawl.general;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.TextColor;
import org.bukkit.*;
import org.bukkit.block.data.BlockData;
import org.bukkit.entity.Display;
import org.bukkit.entity.Player;
import org.bukkit.entity.TextDisplay;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.util.Vector;
import org.latios.arenaBrawl.ArenaBrawlPlugin;
import org.latios.arenaBrawl.abilities.OrbitShieldManager;
import org.latios.arenaBrawl.abilities.OrbitShieldType;
import org.latios.arenaBrawl.abilities.ReflectStance;
import org.latios.arenaBrawl.abilities.offensive.GraveMark;
import org.latios.arenaBrawl.abilities.support.*;
import org.latios.arenaBrawl.abilities.ultimate.Berserk;
import org.latios.arenaBrawl.abilities.ultimate.BloodMoon;
import org.latios.arenaBrawl.abilities.ultimate.ThunderArmor;
import org.latios.arenaBrawl.abilities.ultimate.SoulLinkManager;
import org.latios.arenaBrawl.abilities.ultimate.Treason;
import org.latios.arenaBrawl.abilities.ultimate.TrialByCombat;
import org.latios.arenaBrawl.abilities.utility.TauntingGlare;
import org.latios.arenaBrawl.debuffs.DebuffManager;
import org.latios.arenaBrawl.debuffs.DebuffType;
import org.latios.arenaBrawl.game.Match;
import org.latios.arenaBrawl.game.MatchManager;
import org.latios.arenaBrawl.powerups.DamageBuffManager;
import org.latios.arenaBrawl.runes.RuneManager;
import org.latios.arenaBrawl.team.TeamManager;

import java.util.*;
import java.util.concurrent.ThreadLocalRandom;

public class CombatService {

    private static final String MELEE = "Melee";

    private final PlayerHealthManager healthManager;
    private final ShieldManager shieldManager;
    private final DebuffManager debuffManager;
    private final OrbitShieldManager orbitShieldManager;
    private final DamageBuffManager damageBuffManager;
    private final MatchManager matchManager;
    private static final long HOLOGRAM_LIFETIME_TICKS = 30;
    private static final long STAR_SHIELD_EFFECT_DURATION_MILLIS = 3_000;
    private static final List<DebuffType> STAR_SHIELD_POSSIBLE_DEBUFFS =
            List.of(DebuffType.STUN, DebuffType.IMMOBILIZE, DebuffType.SLOW);
    private final EtherealBodyManager etherealBodyManager;
    private final DamageVulnerabilityManager damageVulnerabilityManager;
    private final SoulLinkManager soulLinkManager;
    private final EnergyManager energyManager;
    private final TeamManager teamManager;
    private final RuneManager runeManager;
    private final List<MeleeHitEffect> meleeHitEffects = new ArrayList<>();

    public void registerMeleeHitEffect(MeleeHitEffect effect) {
        meleeHitEffects.add(effect);
    }

    public CombatService(PlayerHealthManager healthManager, ShieldManager shieldManager,
                         DebuffManager debuffManager, OrbitShieldManager orbitShieldManager,
                         DamageBuffManager damageBuffManager, MatchManager matchManager, EtherealBodyManager etherealBodyManager,
                         DamageVulnerabilityManager damageVulnerabilityManager, SoulLinkManager soulLinkManager,
                         EnergyManager energyManager, TeamManager teamManager, RuneManager runeManager) {
        this.healthManager = healthManager;
        this.shieldManager = shieldManager;
        this.debuffManager = debuffManager;
        this.orbitShieldManager = orbitShieldManager;
        this.damageBuffManager = damageBuffManager;
        this.matchManager = matchManager;
        this.etherealBodyManager = etherealBodyManager;
        this.damageVulnerabilityManager = damageVulnerabilityManager;
        this.soulLinkManager = soulLinkManager;
        this.energyManager = energyManager;
        this.teamManager = teamManager;
        this.runeManager = runeManager;
    }

    public void applyAbilityDamage(Player attacker, Player victim, double rawDamage, String abilityName) {
        applyAbilityDamage(attacker, victim, rawDamage, abilityName, null);
    }

    public void applyAbilityDamage(Player attacker, Player victim, double rawDamage, String abilityName, Location impactLocation) {
        applyAbilityDamage(attacker, victim, rawDamage, abilityName, impactLocation, false);
    }


    private void applyAbilityDamage(Player attacker, Player victim, double rawDamage, String abilityName,
                                    Location impactLocation, boolean silent) {
        if (victim == null || victim.getGameMode() == GameMode.SPECTATOR
                || healthManager.isEliminated(victim)) {
            return;
        }

        boolean melee = abilityName.equals(MELEE);

        double multiplier = attacker != null ? damageBuffManager.getAndConsumeMultiplier(attacker) : 1.0;

        if (melee && attacker != null) {
            for (MeleeHitEffect effect : meleeHitEffects) {
                double effectMultiplier = effect.getMultiplier(attacker);
                multiplier *= effectMultiplier;
            }
        }

        Match match = attacker != null ? matchManager.getMatchFor(attacker) : null;
        if (match != null && match.isDoubleDamageActive()) {
            multiplier *= 2.0;
        }

        double adjustedDamage = rawDamage * multiplier;

        if (attacker != null) {
            adjustedDamage *= TrialByCombat.getDamageMultiplier(attacker, victim);
        }

        ReflectStance.ReflectState stance = ReflectStance.getActiveState(victim);
        if (stance != null) {
            resolveReflectStance(attacker, victim, adjustedDamage, stance, abilityName, false);
            return;
        }

        if (orbitShieldManager.hasActiveShield(victim)) {
            OrbitShieldType type = orbitShieldManager.getActiveType(victim);
            if (type != null) {
                orbitShieldManager.consumeCharge(victim);
                resolveShieldEffect(type, attacker, victim);
                return;
            }
        }

        double reduction = shieldManager.getDamageReduction(victim);
        double finalDamage = reduction > 0 ? adjustedDamage * (1 - reduction) : adjustedDamage;

        double vulnerabilityBonus = damageVulnerabilityManager.getBonusMultiplier(victim);
        if (vulnerabilityBonus > 0) {
            finalDamage *= (1 + vulnerabilityBonus);
            victim.getWorld().spawnParticle(Particle.CRIT, victim.getLocation().add(0, 1.0, 0), 10, 0.3, 0.5, 0.3, 0.1);
        }

        if (attacker != null && teamManager != null) {
            finalDamage *= TauntingGlare.getDamageMultiplier(attacker, victim, teamManager, finalDamage);
        }

        if (etherealBodyManager.processIncomingDamage(victim, finalDamage)) {
            return;
        }

        finalDamage = applyLifeBond(victim, attacker, finalDamage);
        finalDamage = Treason.redirectDamage(attacker, victim, finalDamage, teamManager, this);

        healthManager.damage(victim, finalDamage, attacker);
        if (attacker != null) {
            GraveMark.onDamageDealt(attacker, victim, finalDamage, teamManager);
        }
        applySoulLink(victim, attacker, finalDamage);
        if (melee && attacker != null) {
            Thornheart.onMeleeDamageTaken(victim, attacker, healthManager);
            ThunderArmor.onMeleeDamageTaken(victim, attacker, debuffManager);
            runeManager.onMeleeDamageTaken(victim, attacker, finalDamage);
        }
        if (attacker != null) {
            Bloodthirst.onDamageDealt(attacker, victim, finalDamage, healthManager);
            BloodMoon.onDamageDealt(attacker, victim, finalDamage, healthManager);
        }
        if (melee) {
            playDamageFeedback(victim);

            Location impactLoc = impactLocation != null ? impactLocation : victim.getLocation().add(0, 1.0, 0);
            for (MeleeHitEffect effect : meleeHitEffects) {
                effect.onMeleeHit(attacker, victim, finalDamage, impactLoc);
            }
        }

        applyPolymorphDamage(victim, finalDamage);

        if (!melee && !silent) {
            int roundedDamage = (int) Math.round(finalDamage);

            if (attacker != null) {
                attacker.sendMessage(MessageUtils.positive() + String.format(
                        "§3Your %s hit §3%s §3for §c%d §3damage.",
                        abilityName, victim.getName(), roundedDamage
                ));
            }

            victim.sendMessage(MessageUtils.negative() + String.format(
                    "§3%s's %s hit §3you §3for §c%d §3damage.",
                    attacker != null ? attacker.getName() : "Unknown", abilityName, roundedDamage
            ));
        }

        spawnHologram(victim, String.valueOf((int) Math.round(finalDamage)));
    }

    private void resolveReflectStance(Player source, Player holder, double adjustedDamage,
                                      ReflectStance.ReflectState stance, String damageSourceName,
                                      boolean freeShieldBlock) {
        String stanceName = stance.sourceName();

        double takenDamage = adjustedDamage * (1 - stance.damageReduction());
        double reflectedDamage = adjustedDamage * stance.reflectMultiplier();

        double shieldReduction = shieldManager.getDamageReduction(holder);
        if (shieldReduction > 0) {
            takenDamage *= (1 - shieldReduction);
            reflectedDamage *= (1 - shieldReduction);
        }

        double holderVulnerability = damageVulnerabilityManager.getBonusMultiplier(holder);
        if (holderVulnerability > 0) {
            reflectedDamage *= (1 + holderVulnerability);
        }

        Location stanceLoc = holder.getLocation().add(0, 1.0, 0);
        holder.getWorld().spawnParticle(Particle.ENCHANTED_HIT, stanceLoc, 25, 0.3, 0.5, 0.3, 0.1);
        holder.getWorld().spawnParticle(Particle.SWEEP_ATTACK, stanceLoc, 4, 0.4, 0.4, 0.4, 0.0);
        holder.getWorld().playSound(holder.getLocation(), Sound.ITEM_SHIELD_BLOCK, 1.2f, 1.0f);
        holder.getWorld().playSound(holder.getLocation(), Sound.ENTITY_ZOMBIE_ATTACK_IRON_DOOR, 1.0f, 1.4f);

        if (takenDamage > 0) {
            double finalTaken = applyLifeBond(holder, source, takenDamage);

            healthManager.damage(holder, finalTaken, source);
            applySoulLink(holder, source, finalTaken);
            applyPolymorphDamage(holder, finalTaken);
            spawnHologram(holder, String.valueOf((int) Math.round(finalTaken)));

            int roundedTaken = (int) Math.round(finalTaken);

            if (source != null) {
                source.sendMessage(MessageUtils.positive() + String.format(
                        "§3Your %s hit §3%s §3for §c%d §3damage.",
                        damageSourceName, holder.getName(), roundedTaken
                ));
            }

            holder.sendMessage(MessageUtils.negative() + String.format(
                    "§3%s's %s hit §3you §3for §c%d §3damage.",
                    source != null ? source.getName() : "Unknown", damageSourceName, roundedTaken
            ));
        }

        if (source != null && !source.equals(holder)) {
            if (orbitShieldManager.hasActiveShield(source)) {
                OrbitShieldType sourceShield = orbitShieldManager.getActiveType(source);
                if (sourceShield != null) {
                    if (!freeShieldBlock) {
                        orbitShieldManager.consumeCharge(source);
                        resolveShieldEffect(sourceShield, holder, source, true);
                    }

                    return;
                }
            }

            double dealt = damageReflectedTarget(source, holder, reflectedDamage);
            if (dealt < 0) {
                return;
            }

            int roundedReflected = (int) Math.round(dealt);
            spawnHologram(source, String.valueOf(roundedReflected));

            holder.sendMessage(MessageUtils.positive() + String.format(
                    "§3Your %s hit §3%s §3for §c%d §3damage.",
                    stanceName, source.getName(), roundedReflected
            ));
            source.sendMessage(MessageUtils.negative() + String.format(
                    "§3%s's %s hit §3you §3for §c%d §3damage.",
                    holder.getName(), stanceName, roundedReflected
            ));
        }
    }


    private double damageReflectedTarget(Player receiver, Player source, double damage) {
        if (receiver.getGameMode() == GameMode.SPECTATOR || healthManager.isEliminated(receiver)) {
            return -1;
        }
        if (etherealBodyManager.processIncomingDamage(receiver, damage)) {
            return -1;
        }

        double finalDamage = applyLifeBond(receiver, source, damage);

        healthManager.damage(receiver, finalDamage, source);
        applySoulLink(receiver, source, finalDamage);
        applyPolymorphDamage(receiver, finalDamage);
        return finalDamage;
    }

    private double applyLifeBond(Player victim, Player attacker, double finalDamage) {
        UUID casterUUID = LifeBond.ACTIVE_BONDS.get(victim.getUniqueId());
        if (casterUUID == null) {
            return finalDamage;
        }

        Player caster = Bukkit.getPlayer(casterUUID);
        if (caster == null || !caster.isOnline() || caster.isDead()) {
            return finalDamage;
        }

        double redirectedDamage = finalDamage * 0.30;

        healthManager.damage(caster, redirectedDamage, attacker);
        caster.getWorld().spawnParticle(Particle.DAMAGE_INDICATOR, caster.getLocation().add(0, 1, 0), 3);

        caster.sendMessage(MessageUtils.negative() + String.format(
                "§3You absorbed §c%d §3damage for §a%s §3via Life Bond!",
                (int) Math.round(redirectedDamage), victim.getName()
        ));

        victim.sendMessage(MessageUtils.positive() + String.format(
                "§a%s §3absorbed §c%d §3of your damage via Life Bond!",
                caster.getName(), (int) Math.round(redirectedDamage)
        ));

        return finalDamage * 0.70;
    }

    private void applySoulLink(Player victim, Player attacker, double damage) {
        if (soulLinkManager != null && !healthManager.isEliminated(victim)) {
            soulLinkManager.applyMirrorDamage(victim, attacker, damage);
        }
    }

    private void applyPolymorphDamage(Player victim, double damage) {
        if (debuffManager.hasDebuff(victim, DebuffType.POLYMORPH)) {
            boolean shouldBreak = debuffManager.addAccumulatedDamage(victim, damage, 30.0);
            if (shouldBreak) {
                debuffManager.clear(victim);
            }
        }
    }

    public void resolveShieldEffect(OrbitShieldType type, Player attacker, Player victim) {
        resolveShieldEffect(type, attacker, victim, false);
    }


    private void resolveShieldEffect(OrbitShieldType type, Player attacker, Player victim, boolean reflected) {
        if (type == null) return;

        int remainingCharges = orbitShieldManager.hasActiveShield(victim) ? orbitShieldManager.getCharges(victim) : 0;
        int maxCharges = orbitShieldManager.hasActiveShield(victim)
                ? Math.max(1, orbitShieldManager.getMaxCharges(victim))
                : type.getChargeCount();
        if (remainingCharges > 0) {
            int healthPercent = (int) Math.round(((double) remainingCharges / maxCharges) * 100.0);
            victim.sendMessage(MessageUtils.arenaPrefix() + String.format("§e%s Health: §a%d%%", type.getDisplayName(), healthPercent));
        } else {
            victim.sendMessage(MessageUtils.arenaPrefix() + String.format("§eYour %s was destroyed.", type.getDisplayName()));
        }

        if (type.getHealPerCharge() > 0) {
            healVictim(victim, type.getHealPerCharge(), type.getDisplayName());
        }

        restoreEnergy(victim, type.getEnergyPerCharge(), type.getDisplayName());

        if (attacker == null) return;

        if (type.isRandom()) {
            org.latios.arenaBrawl.general.GamblerEffects.Entry result = org.latios.arenaBrawl.general.GamblerEffects.roll();
            victim.sendMessage(MessageUtils.arenaPrefix() + "§6" + type.getDisplayName() + " rolled: §e" + result.name());
            result.effect().apply(this, attacker, victim, reflected);
        }

        if (type.getDamagePerCharge() > 0 && !reflected) {
            reflectDamage(attacker, victim, type.getDamagePerCharge(), type.getDisplayName(), reflected);
        }
        if (type.rollsDebuffOnBlock()) {
            applyGuaranteedRandomDebuff(attacker);
        }
        if (type.doesKnockback()) {
            applyKnockbackEffect(attacker, victim);
        }
    }

    private List<DebuffType> getRandomDebuffPriorityOrder() {
        double roll = ThreadLocalRandom.current().nextDouble();
        DebuffType primary;

        if (roll < 0.50) {
            primary = DebuffType.SLOW;
        } else if (roll < 0.75) {
            primary = DebuffType.STUN;
        } else {
            primary = DebuffType.IMMOBILIZE;
        }

        List<DebuffType> order = new ArrayList<>();
        order.add(primary);

        List<DebuffType> remaining = new ArrayList<>(STAR_SHIELD_POSSIBLE_DEBUFFS);
        remaining.remove(primary);
        Collections.shuffle(remaining);
        order.addAll(remaining);

        return order;
    }

    private void playDamageFeedback(Player victim) {
        victim.playHurtAnimation(90f);
        victim.getWorld().playSound(victim.getLocation(), org.bukkit.Sound.ENTITY_PLAYER_HURT, 1f, 1f);
    }

    public void applyMinionDamage(Player owner, Player victim, double rawDamage, String sourceName, Location impactLocation) {
        applyMinionDamage(owner, victim, rawDamage, sourceName, impactLocation, true);
    }

    /**
     * Minion damage that cannot be reflected back by Counter, Reflect Damage or
     * similar stances. Used by projectiles that must always hit their intended
     * target, such as the Infernal Ghast fireballs.
     */
    public void applyUnreflectableMinionDamage(Player owner, Player victim, double rawDamage,
                                               String sourceName, Location impactLocation) {
        applyMinionDamage(owner, victim, rawDamage, sourceName, impactLocation, false);
    }

    private void applyMinionDamage(Player owner, Player victim, double rawDamage, String sourceName,
                                   Location impactLocation, boolean reflectable) {
        if (victim == null || victim.getGameMode() == GameMode.SPECTATOR || owner == null) {
            return;
        }

        double ownerMultiplier = damageBuffManager.getMultiplier(owner);

        Match match = matchManager.getMatchFor(owner);
        if (match != null && match.isDoubleDamageActive()) {
            ownerMultiplier *= 2.0;
        }

        if (reflectable) {
            ReflectStance.ReflectState stance = ReflectStance.getActiveState(victim);
            if (stance != null) {
                resolveReflectStance(owner, victim, rawDamage * ownerMultiplier, stance, sourceName, false);
                return;
            }
        }

        double reduction = shieldManager.getDamageReduction(victim);

        double finalDamage = rawDamage * ownerMultiplier * (1 - Math.max(0, reduction));
        double vulnerabilityBonus = damageVulnerabilityManager.getBonusMultiplier(victim);
        if (vulnerabilityBonus > 0) {
            finalDamage *= (1 + vulnerabilityBonus);
        }

        if (owner != null && teamManager != null) {
            finalDamage *= TauntingGlare.getDamageMultiplier(owner, victim, teamManager, finalDamage);
        }

        if (orbitShieldManager.hasActiveShield(victim)) {
            OrbitShieldType type = orbitShieldManager.getActiveType(victim);
            if (type != null) {
                orbitShieldManager.consumeCharge(victim);
                resolveShieldEffect(type, owner, victim);
                return;
            }
        }

        if (etherealBodyManager.processIncomingDamage(victim, finalDamage)) {
            return;
        }

        finalDamage = applyLifeBond(victim, owner, finalDamage);
        finalDamage = Treason.redirectDamage(owner, victim, finalDamage, teamManager, this);
        int roundedDamage = (int) Math.round(finalDamage);

        healthManager.damageSilent(victim, finalDamage, owner);
        applySoulLink(victim, owner, finalDamage);
        Bloodthirst.onDamageDealt(owner, victim, finalDamage, healthManager);
        BloodMoon.onDamageDealt(owner, victim, finalDamage, healthManager);
        applyPolymorphDamage(victim, finalDamage);

        owner.sendMessage(MessageUtils.positive() + String.format(
                "§3Your %s hit §3%s §3for §c%d §3damage.",
                sourceName, victim.getName(), roundedDamage
        ));

        victim.sendMessage(MessageUtils.negative() + String.format(
                "§3%s's %s hit §3you §3for §c%d §3damage.",
                owner.getName(), sourceName, roundedDamage
        ));

        spawnHologram(victim, String.valueOf(roundedDamage));
    }

    private void spawnHologram(Player victim, String phrase) {
        Location spawnLoc = HologramUtils.randomAround(victim);
        TextColor color = TextColor.color(0xFF474C);

        TextDisplay hologram = victim.getWorld().spawn(spawnLoc, TextDisplay.class, d -> {
            d.text(Component.text(phrase, color));
            d.setBillboard(Display.Billboard.CENTER);
            d.setSeeThrough(true);
            d.setShadowed(true);
            d.setBackgroundColor(org.bukkit.Color.fromARGB(100, 40, 0, 10));
        });
        EntityCleanupUtils.markAsArenaEntity(hologram);

        new BukkitRunnable() {
            int ticksElapsed = 0;

            @Override
            public void run() {
                if (hologram.isDead()) {
                    cancel();
                    return;
                }

                if (ticksElapsed >= HOLOGRAM_LIFETIME_TICKS) {
                    hologram.remove();
                    cancel();
                    return;
                }

                ticksElapsed++;
            }
        }.runTaskTimer(ArenaBrawlPlugin.getInstance(), 0L, 1L);
    }


    void reflectDamage(Player attacker, Player victim, double baseDamage, String sourceName, boolean reflected) {
        if (attacker == null || attacker.getGameMode() == GameMode.SPECTATOR || healthManager.isEliminated(attacker)) {
            return;
        }

        double damageAmount = baseDamage * damageBuffManager.getMultiplier(victim);

        Match match = matchManager.getMatchFor(victim);
        if (match != null && match.isDoubleDamageActive()) {
            damageAmount *= 2.0;
        }

        ReflectStance.ReflectState stance = ReflectStance.getActiveState(attacker);
        if (stance != null) {
            resolveReflectStance(victim, attacker, damageAmount, stance, sourceName, true);
            return;
        }

        OrbitShieldType attackerShield = (!reflected && orbitShieldManager.hasActiveShield(attacker))
                ? orbitShieldManager.getActiveType(attacker)
                : null;
        if (attackerShield != null) {
            orbitShieldManager.consumeCharge(attacker);
            resolveShieldEffect(attackerShield, victim, attacker, true);
            return;
        }

        double reduction = shieldManager.getDamageReduction(attacker);
        if (reduction > 0) {
            damageAmount *= (1 - reduction);
        }

        double vulnerabilityBonus = damageVulnerabilityManager.getBonusMultiplier(attacker);
        if (vulnerabilityBonus > 0) {
            damageAmount *= (1 + vulnerabilityBonus);
            attacker.getWorld().spawnParticle(Particle.CRIT, attacker.getLocation().add(0, 1.0, 0), 10, 0.3, 0.5, 0.3, 0.1);
        }

        double dealt = damageReflectedTarget(attacker, victim, damageAmount);
        if (dealt < 0) {
            return;
        }

        Bloodthirst.onDamageDealt(victim, attacker, dealt, healthManager);
        BloodMoon.onDamageDealt(victim, attacker, dealt, healthManager);

        int roundedDamage = (int) Math.round(dealt);
        spawnHologram(attacker, String.valueOf(roundedDamage));

        victim.sendMessage(MessageUtils.positive() + String.format(
                "§3Your %s hit §3%s §3for §c%d §3damage.", sourceName, attacker.getName(), roundedDamage));
        attacker.sendMessage(MessageUtils.negative() + String.format(
                "§3%s's %s hit §3you §3for §c%d §3damage.", victim.getName(), sourceName, roundedDamage));
    }

    void applyKnockbackEffect(Player attacker, Player victim) {
        Vector push = attacker.getLocation().toVector().subtract(victim.getLocation().toVector());
        push.setY(0);
        if (push.lengthSquared() < 0.0001) push = new Vector(1, 0, 0);
        push.normalize().multiply(1.3);
        push.setY(0.4);
        attacker.setVelocity(push);
    }

    void healVictim(Player victim, double amount, String source) {
        healthManager.heal(victim, amount, source);
    }

    /** Refunds regeneration energy to a shield holder (used by Absorption Shield and the gamblers roll). */
    public void restoreEnergy(Player victim, double amount, String source) {
        if (amount <= 0.0) return;

        energyManager.addEnergy(victim, amount);
        victim.getWorld().playSound(victim.getLocation(), Sound.ENTITY_EXPERIENCE_ORB_PICKUP, 0.8f, 1.6f);
    }

    void applyGuaranteedRandomDebuff(Player attacker) {
        for (DebuffType debuffType : getRandomDebuffPriorityOrder()) {
            if (debuffManager.tryApply(attacker, debuffType, STAR_SHIELD_EFFECT_DURATION_MILLIS)) return;
        }
    }
}