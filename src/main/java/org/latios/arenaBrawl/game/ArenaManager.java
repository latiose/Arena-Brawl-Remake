package org.latios.arenaBrawl.game;


import org.bukkit.Location;
import org.bukkit.Sound;
import org.bukkit.entity.Player;
import org.latios.arenaBrawl.abilities.*;
import org.latios.arenaBrawl.general.MessageUtils;
import org.latios.arenaBrawl.abilities.cost.EnergyModifierManager;
import org.latios.arenaBrawl.abilities.offensive.KingsGuardEntityManager;
import org.latios.arenaBrawl.abilities.offensive.SkeletonEntityManager;
import org.latios.arenaBrawl.abilities.structures.StructureDemolitionService;
import org.latios.arenaBrawl.abilities.structures.StructureManager;
import org.latios.arenaBrawl.abilities.support.EtherealBodyManager;
import org.latios.arenaBrawl.abilities.support.LifeLeechManager;
import org.latios.arenaBrawl.abilities.OrbitShieldManager;
import org.latios.arenaBrawl.abilities.support.SongOfPowerManager;
import org.latios.arenaBrawl.abilities.ultimate.BroodMotherEntityManager;
import org.latios.arenaBrawl.abilities.ultimate.GuardianColossusEntityManager;
import org.latios.arenaBrawl.abilities.ultimate.InfernalGhastEntityManager;
import org.latios.arenaBrawl.abilities.ultimate.SoulLinkManager;
import org.latios.arenaBrawl.abilities.UsageManager;
import org.latios.arenaBrawl.abilities.ultimate.ZombieEntityManager;
import org.latios.arenaBrawl.abilities.utility.ScavengerManager;
import org.latios.arenaBrawl.abilities.utility.ShadowCloakManager;
import org.latios.arenaBrawl.cosmetics.ArmorTierManager;
import org.latios.arenaBrawl.cosmetics.CosmeticEffectManager;
import org.latios.arenaBrawl.cosmetics.SwordSelectionManager;
import org.latios.arenaBrawl.debuffs.DebuffManager;
import org.latios.arenaBrawl.general.*;
import org.latios.arenaBrawl.hats.HatEquipUtils;
import org.latios.arenaBrawl.hats.HatSelectionManager;
import org.latios.arenaBrawl.powerups.DamageBuffManager;
import org.latios.arenaBrawl.powerups.PowerupType;
import org.latios.arenaBrawl.runes.RuneManager;
import org.latios.arenaBrawl.runes.RuneSelectionManager;
import org.latios.arenaBrawl.runes.RuneType;
import org.latios.arenaBrawl.team.Team;
import org.latios.arenaBrawl.team.TeamManager;
import org.latios.arenaBrawl.upgrades.CombatUpgradeManager;
import org.latios.arenaBrawl.upgrades.CombatUpgradeType;

import java.util.*;

public class ArenaManager {

    private final TeamManager teamManager;
    private final AbilityManager abilityManager;
    private final AbilityRegistry abilityRegistry;
    private final AbilitySelectionManager selectionManager;
    private final CooldownManager cooldownManager;
    private final UsageManager usageManager;
    private final ScoreboardManager scoreboardManager;
    private final org.bukkit.plugin.Plugin plugin;
    private final EnergyManager energyManager;
    private final PlayerHealthManager playerHealthManager;
    private final HungerManager hungerManager;
    private final MatchManager matchManager;
    private final ShieldManager shieldManager;
    private final DebuffManager debuffManager;
    private final ArmorTierManager armorTierManager;
    private final CombatService combatService;
    private final OrbitShieldManager orbitShieldManager;
    private final HatSelectionManager hatSelectionManager;
    private final CombatUpgradeManager combatUpgradeManager;
    private final BroodMotherEntityManager broodMotherEntityManager;
    private final ArenaMapManager arenaMapManager;
    private final StructureManager structureManager;
    private final MovementLockManager movementLockManager;
    private final SongOfPowerManager songOfPowerManager;
    private final LifeLeechManager lifeLeechManager;
    private final StructureDemolitionService demolitionService;
    private final EnergyModifierManager energyModifierManager;
    private final DamageBuffManager damageBuffManager;
    private final EtherealBodyManager etherealBodyManager;
    private final DamageVulnerabilityManager damageVulnerabilityManager;
    private final SpeedBuffManager speedBuffManager;
    private final ZombieEntityManager zombieEntityManager;
    private final ScavengerManager scavengerManager;
    private final SkeletonEntityManager skeletonEntityManager;
    private final SwordSelectionManager swordSelectionManager;
    private final CosmeticEffectManager cosmeticEffectManager;
    private final RuneSelectionManager runeSelectionManager;
    private final RuneManager runeManager;
    private final ShadowCloakManager shadowCloakManager;
    private final SoulLinkManager soulLinkManager;
    private final GuardianColossusEntityManager guardianColossusEntityManager;
    private final InfernalGhastEntityManager infernalGhastEntityManager;
    private final KingsGuardEntityManager kingsGuardEntityManager;
    public ArenaManager(TeamManager teamManager, AbilityManager abilityManager, AbilityRegistry abilityRegistry,
                        AbilitySelectionManager selectionManager, CooldownManager cooldownManager,
                        UsageManager usageManager, ScoreboardManager scoreboardManager,
                        org.bukkit.plugin.Plugin plugin, EnergyManager energyManager, PlayerHealthManager playerHealthManager, HungerManager hungerManager, MatchManager matchManager,ShieldManager shieldManager,
    DebuffManager debuffManager,ArmorTierManager armorTierManager, CombatService combatService,OrbitShieldManager orbitShieldManager, HatSelectionManager hatSelectionManager,
                        CombatUpgradeManager combatUpgradeManager,BroodMotherEntityManager broodMotherEntityManager, ArenaMapManager arenaMapManager, StructureManager structureManager, MovementLockManager movementLockManager, SongOfPowerManager songOfPowerManager,
                        LifeLeechManager lifeLeechManager, StructureDemolitionService demolitionService,EnergyModifierManager energyModifierManager, DamageBuffManager damageBuffManager,
                        EtherealBodyManager etherealBodyManager, DamageVulnerabilityManager damageVulnerabilityManager,SpeedBuffManager speedBuffManager,ZombieEntityManager zombieEntityManager,
                        ScavengerManager scavengerManager,SkeletonEntityManager skeletonEntityManager,
                        SwordSelectionManager swordSelectionManager, CosmeticEffectManager cosmeticEffectManager,
                        RuneSelectionManager runeSelectionManager, ShadowCloakManager shadowCloakManager,
                        SoulLinkManager soulLinkManager, GuardianColossusEntityManager guardianColossusEntityManager,
                        InfernalGhastEntityManager infernalGhastEntityManager,
                        KingsGuardEntityManager kingsGuardEntityManager,
                        RuneManager runeManager) {
        this.teamManager = teamManager;
        this.abilityManager = abilityManager;
        this.abilityRegistry = abilityRegistry;
        this.selectionManager = selectionManager;
        this.cooldownManager = cooldownManager;
        this.usageManager = usageManager;
        this.scoreboardManager = scoreboardManager;
        this.energyManager = energyManager;
        this.plugin = plugin;
        this.playerHealthManager = playerHealthManager;
        this.hungerManager = hungerManager;
        this.matchManager = matchManager;
        this.shieldManager = shieldManager;
        this.debuffManager = debuffManager;
        this.armorTierManager = armorTierManager;
        this.combatService = combatService;
        this.orbitShieldManager = orbitShieldManager;
        this.hatSelectionManager = hatSelectionManager;
        this.combatUpgradeManager = combatUpgradeManager;
        this.broodMotherEntityManager = broodMotherEntityManager;
        this.arenaMapManager = arenaMapManager;
        this.structureManager = structureManager;
        this.movementLockManager = movementLockManager;
        this.songOfPowerManager = songOfPowerManager;
        this.lifeLeechManager = lifeLeechManager;
        this.demolitionService = demolitionService;
        this.energyModifierManager = energyModifierManager;
        this.damageBuffManager = damageBuffManager;
        this.etherealBodyManager = etherealBodyManager;
        this.damageVulnerabilityManager = damageVulnerabilityManager;
        this.speedBuffManager = speedBuffManager;
        this.zombieEntityManager = zombieEntityManager;
        this.scavengerManager = scavengerManager;
        this.skeletonEntityManager = skeletonEntityManager;
        this.swordSelectionManager = swordSelectionManager;
        this.cosmeticEffectManager = cosmeticEffectManager;
        this.runeSelectionManager = runeSelectionManager;
        this.shadowCloakManager = shadowCloakManager;
        this.soulLinkManager = soulLinkManager;
        this.guardianColossusEntityManager = guardianColossusEntityManager;
        this.infernalGhastEntityManager = infernalGhastEntityManager;
        this.kingsGuardEntityManager = kingsGuardEntityManager;
        this.runeManager = runeManager;
    }

    public void startMatch(Player p1, Player p2, Player p3, Player p4) {
        startMatch(MatchType.TEAMS, List.of(p1, p2, p3, p4));
    }

    public void startMatch(MatchType type, List<Player> players) {
        startMatch(type, players, false);
    }

    /** Starts a test match: never affects rating/stats and never ends on its own. */
    public void startTestMatch(MatchType type, List<Player> players) {
        startMatch(type, players, true);
    }

    /** Starts a test match with explicitly assigned red and blue teams. */
    public void startTestMatch(MatchType type, List<Player> red, List<Player> blue) {
        Map<Team, List<Player>> teams = new LinkedHashMap<>();
        teams.put(Team.RED, List.copyOf(red));
        teams.put(Team.BLUE, List.copyOf(blue));
        startMatch(type, teams, true);
    }

    private void startMatch(MatchType type, List<Player> players, boolean test) {
        Team[] availableTeams = Team.values();
        Map<Team, List<Player>> teams = new LinkedHashMap<>();
        for (int i = 0; i < type.getTeamCount(); i++) {
            List<Player> teamPlayers = new ArrayList<>();
            for (int j = 0; j < type.getTeamSize(); j++) {
                int index = i * type.getTeamSize() + j;
                // Partial (e.g. only red) teams are allowed for test matches,
                // so missing slots are simply left empty instead of erroring.
                if (index >= players.size()) continue;
                teamPlayers.add(players.get(index));
            }
            teams.put(availableTeams[i], teamPlayers);
        }
        startMatch(type, teams, test);
    }

    private void startMatch(MatchType type, Map<Team, List<Player>> teams, boolean test) {
        List<Player> players = new ArrayList<>();
        for (List<Player> teamPlayers : teams.values()) {
            players.addAll(teamPlayers);
        }

        for (Player player : players) {
            if (matchManager.isInMatch(player)) {
                matchManager.leaveMatch(player);
            }
        }

        ArenaMap map = arenaMapManager.claimAvailableMap(type);

        if (map == null || !map.isValid(type)) {
            if (map != null) {
                arenaMapManager.releaseMap(map);
            }
            for (Player p : players) {
                p.sendMessage("§cAll arenas are currently occupied or invalid. Please wait.");
            }
            return;
        }

        for (Map.Entry<Team, List<Player>> entry : teams.entrySet()) {
            for (Player player : entry.getValue()) {
                teamManager.setTeam(player, entry.getKey());
            }
        }

        List<Player> allPlayers = List.copyOf(players);
        AbilityDependencies deps = new AbilityDependencies(cooldownManager, teamManager, usageManager, energyManager, shieldManager, debuffManager, playerHealthManager, combatService, orbitShieldManager,combatUpgradeManager,broodMotherEntityManager,structureManager,movementLockManager,songOfPowerManager,lifeLeechManager,demolitionService,
                energyModifierManager,damageBuffManager,etherealBodyManager,damageVulnerabilityManager,speedBuffManager,zombieEntityManager,scavengerManager,skeletonEntityManager,
                shadowCloakManager,soulLinkManager,guardianColossusEntityManager,matchManager,kingsGuardEntityManager,
                infernalGhastEntityManager, runeManager);

        for (Player player : allPlayers) {
            player.setCollidable(true);
            playerHealthManager.setMaxHealth(player, combatUpgradeManager.getValue(player, CombatUpgradeType.HEALTH));
            energyManager.setMaxEnergyOverride(player,combatUpgradeManager.getValue(player, CombatUpgradeType.ENERGY));
            usageManager.resetPlayer(player);
            energyManager.reset(player);
            hungerManager.reset(player);

            // Roll random cosmetics for this match before anything is applied.
            hatSelectionManager.resolveForMatch(player);
            swordSelectionManager.resolveForMatch(player);
            cosmeticEffectManager.resolveForMatch(player);

            boolean randomRune = runeSelectionManager.isRandom(player);
            RuneType rolledRune = runeSelectionManager.resolveForMatch(player);

            for (AbilitySlot slot : AbilitySlot.values()) {
                boolean randomRoll = selectionManager.isRandom(player, slot);
                String abilityId = selectionManager.resolveSelection(player, slot);
                Ability ability = abilityRegistry.create(slot, abilityId, deps);
                abilityManager.setAbility(player, slot, ability);
                ability.onMatchStart(player);

                if (randomRoll) {
                    Ability rolled = abilityRegistry.get(abilityId);
                    String displayName = (rolled != null) ? rolled.getName() : abilityId;
                    player.sendMessage(MessageUtils.arenaPrefix() + "§e✦ Random " + slot.name() + ": " + slot.getChatColor() + displayName);
                }
            }

            if (randomRune) {
                player.sendMessage(MessageUtils.arenaPrefix() + "§e✦ Random Rune: " + rolledRune.getChatColor() + rolledRune.getDisplayName());
            }

            AbilityKit.giveDefaultKit(player, abilityManager, swordSelectionManager);
            armorTierManager.equipCosmeticArmor(player);
            HatEquipUtils.applyEquippedHat(player, hatSelectionManager);
            player.updateInventory();
            player.getInventory().setHeldItemSlot(0);
            player.setGameMode(org.bukkit.GameMode.SURVIVAL);
            player.playSound(player.getLocation(), Sound.BLOCK_NOTE_BLOCK_HAT, 1.0f, 1.0f);
        }

        var match = new Match(type, teams, map);
        match.setTest(test);

        match.getPowerupManager().configureLocations(PowerupType.HEALTH,
                map.getHealthPowerupLocation() != null ? List.of(map.getHealthPowerupLocation()) : List.of());
        match.getPowerupManager().configureLocations(PowerupType.DAMAGE, map.getDamagePowerupLocations());
        match.getPowerupManager().reset();

        match.setIndividualScoreboards(scoreboardManager.createIndividualScoreboards(match));
        scoreboardManager.updateHealthDisplay(match);

        var task = new MatchScoreboardTask(match, scoreboardManager).runTaskTimer(plugin, 0L, 10L);
        matchManager.registerMatch(match, task);

        List<Location> spawns = map.getSpawns(type);
        int teamIndex = 0;
        for (List<Player> teamPlayers : teams.values()) {
            for (int j = 0; j < teamPlayers.size(); j++) {
                int spawnIndex = teamIndex * type.getTeamSize() + j;
                if (spawnIndex < spawns.size()) {
                    teamPlayers.get(j).teleport(spawns.get(spawnIndex));
                }
            }
            teamIndex++;
        }
        matchManager.announceMatchStart(match);

    }

}