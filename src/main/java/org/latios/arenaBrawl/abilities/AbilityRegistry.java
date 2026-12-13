package org.latios.arenaBrawl.abilities;

import org.bukkit.plugin.Plugin;
import org.latios.arenaBrawl.abilities.config.AbilityConfigManager;
import org.latios.arenaBrawl.abilities.offensive.*;
import org.latios.arenaBrawl.abilities.offensive.Void;
import org.latios.arenaBrawl.abilities.support.*;
import org.latios.arenaBrawl.abilities.ultimate.*;
import org.latios.arenaBrawl.abilities.utility.*;

import java.util.*;

public class AbilityRegistry {
    private final AbilityConfigManager configManager;
    private final Map<AbilitySlot, Map<String, AbilityFactory>> registry = new EnumMap<>(AbilitySlot.class);
    private final Map<AbilitySlot, String> defaults = new EnumMap<>(AbilitySlot.class);
    private final Plugin plugin;
    private final Map<String, Ability> previewCache = new HashMap<>();
    private AbilityDependencies previewDependencies;
    public AbilityRegistry(Plugin plugin, AbilityConfigManager abilityConfigManager) {
        for (AbilitySlot slot : AbilitySlot.values()) {
            registry.put(slot, new LinkedHashMap<>());
        }
        this.plugin = plugin;
        this.configManager = abilityConfigManager;
        registerDefaults();
    }

    private void registerDefaults() {
        // --- OFFENSIVE ---
        register(AbilitySlot.OFFENSIVE, "fireball",
                deps -> new FireballAbility(deps.energyManager(), deps.teamManager(), deps.combatService(), configManager.get("fireball")));
        register(AbilitySlot.OFFENSIVE, "snowball",
                deps -> new SnowballAbility(deps.energyManager(), deps.teamManager(), deps.combatService(), deps.debuffManager(), configManager.get("snowball")));
        register(AbilitySlot.OFFENSIVE, "melonlauncher",
                deps -> new MelonLauncher(deps.energyManager(), deps.teamManager(), deps.combatService(), configManager.get("melonlauncher")));
        register(AbilitySlot.OFFENSIVE, "pumpkinlauncher",
                deps -> new PumpkinLauncher(deps.energyManager(), deps.teamManager(), deps.combatService(), configManager.get("pumpkinlauncher")));
        register(AbilitySlot.OFFENSIVE, "mushroomlauncher",
                deps -> new MushroomLauncher(deps.energyManager(), deps.teamManager(), deps.combatService(), configManager.get("mushroomlauncher")));
        register(AbilitySlot.OFFENSIVE, "groundslam",
                deps -> new GroundSlam(deps.teamManager(), deps.energyManager(), deps.combatService(), configManager.get("groundslam")));
        register(AbilitySlot.OFFENSIVE, "freezingbreath",
                deps -> new FreezingBreath(deps.energyManager(), deps.teamManager(), deps.combatService(), deps.debuffManager(), configManager.get("freezingbreath")));
        register(AbilitySlot.OFFENSIVE, "evilbreath",
                deps -> new EvilBreath(deps.energyManager(), deps.teamManager(), deps.combatService(), deps.debuffManager(), configManager.get("evilbreath")));
        register(AbilitySlot.OFFENSIVE, "feralscream",
                deps -> new FeralScream(deps.energyManager(), deps.teamManager(), deps.combatService(), deps.debuffManager(), configManager.get("feralscream")));
        register(AbilitySlot.OFFENSIVE, "smokebreath",
                deps -> new SmokeBreath(deps.energyManager(), deps.teamManager(), deps.combatService(), deps.debuffManager(), configManager.get("smokebreath")));
        register(AbilitySlot.OFFENSIVE, "heavensbreath",
                deps -> new HeavensBreath(deps.energyManager(), deps.teamManager(), deps.combatService(), deps.playerHealthManager(), configManager.get("heavensbreath")));
        register(AbilitySlot.OFFENSIVE, "dragonsbreath",
                deps -> new DragonsBreath(plugin, deps.energyManager(), deps.teamManager(), deps.combatService(), deps.debuffManager(), configManager.get("dragonsbreath")));
        register(AbilitySlot.OFFENSIVE, "ancientbreath",
                deps -> new AncientBreath(deps.energyManager(), deps.teamManager(), deps.combatService(), deps.debuffManager(), configManager.get("ancientbreath")));
        register(AbilitySlot.OFFENSIVE, "flamebreath",
                deps -> new FlameBreath(plugin, deps.energyManager(), deps.teamManager(), deps.combatService(), configManager.get("flamebreath")));
        register(AbilitySlot.OFFENSIVE, "flowerbreath",
                deps -> new FlowerBreath(plugin, deps.energyManager(), deps.teamManager(), deps.combatService(),
                        deps.debuffManager(), deps.structureManager(), configManager.get("flowerbreath")));
        register(AbilitySlot.OFFENSIVE, "enderbreath",
                deps -> new EnderBreath(deps.energyManager(), deps.teamManager(), deps.combatService(), deps.energyModifierManager(), configManager.get("enderbreath")));
        register(AbilitySlot.OFFENSIVE, "lightningstrike",
                deps -> new LightningStrike(deps.teamManager(), deps.energyManager(), deps.combatService(), deps.debuffManager(), configManager.get("lightningstrike")));
        register(AbilitySlot.OFFENSIVE, "consume", deps -> new Consume(deps.energyManager(), deps.teamManager(), deps.combatService(), deps.playerHealthManager(), configManager.get("consume")));
        register(AbilitySlot.OFFENSIVE, "dash", deps -> new DashAbility(deps.energyManager(), deps.teamManager(), deps.combatService(), configManager.get("dash")));
        register(AbilitySlot.OFFENSIVE, "rocketchicken", deps -> new RocketChicken(deps.energyManager(), deps.teamManager(), deps.combatService(), configManager.get("rocketchicken")));
        register(AbilitySlot.OFFENSIVE, "mysticshot", deps -> new MysticShot(deps.energyManager(), deps.teamManager(), deps.combatService(), configManager.get("mysticshot")));
        register(AbilitySlot.OFFENSIVE, "laywaste", deps -> new LayWaste(deps.energyManager(), deps.teamManager(), deps.combatService(), configManager.get("laywaste")));
        register(AbilitySlot.OFFENSIVE, "particlebeam", deps -> new ParticleBeam(deps.energyManager(), deps.teamManager(), deps.combatService(), configManager.get("particlebeam")));
        register(AbilitySlot.OFFENSIVE, "arcchain", deps -> new ArcChain(deps.energyManager(), deps.teamManager(), deps.combatService(), configManager.get("arcchain")));
        register(AbilitySlot.OFFENSIVE, "burstfire", deps -> new BurstFire(plugin, deps.energyManager(), deps.teamManager(), deps.combatService(), configManager.get("burstfire")));
        register(AbilitySlot.OFFENSIVE, "cookieshotgun", deps -> new CookieShotgun(deps.energyManager(), deps.teamManager(), deps.combatService(), configManager.get("cookieshotgun")));
        register(AbilitySlot.OFFENSIVE, "spikegrenade", deps -> new SpikeGrenade(plugin, deps.energyManager(), deps.teamManager(), deps.combatService(), configManager.get("spikegrenade")));
        register(AbilitySlot.OFFENSIVE, "void", deps -> new Void(plugin, deps.energyManager(), deps.teamManager(), deps.combatService(), configManager.get("void")));
        register(AbilitySlot.OFFENSIVE, "cowthrow", deps -> new CowThrow(plugin, deps.energyManager(), deps.teamManager(), deps.combatService(), configManager.get("cowthrow")));
        register(AbilitySlot.OFFENSIVE, "necromancy", deps -> new Necromancy(deps.energyManager(),deps.skeletonEntityManager(), configManager.get("necromancy")));
        register(AbilitySlot.OFFENSIVE, "seismicwave", deps -> new SeismicWave(plugin,deps.energyManager(),deps.teamManager(), deps.combatService(),deps.demolitionService(),configManager.get("seismicwave")));
        register(AbilitySlot.OFFENSIVE, "venombloom", deps -> new VenomBloom(deps.energyManager(), deps.teamManager(), deps.combatService(), deps.debuffManager(), configManager.get("venombloom")));
        register(AbilitySlot.OFFENSIVE, "icespear", deps -> new IceSpear(deps.energyManager(), deps.teamManager(), deps.combatService(), deps.debuffManager(), configManager.get("icespear")));
        register(AbilitySlot.OFFENSIVE, "soulcannon", deps -> new SoulCannon(deps.energyManager(), deps.teamManager(), deps.combatService(), configManager.get("soulcannon")));
        register(AbilitySlot.OFFENSIVE, "flamesword", deps -> new FlameSword(deps.energyManager(), deps.energyModifierManager(), deps.speedBuffManager(), configManager.get("flamesword")));
        register(AbilitySlot.OFFENSIVE, "boomerangaxe",
                deps -> new BoomerangAxe(deps.energyManager(), deps.teamManager(), deps.combatService(), configManager.get("boomerangaxe")));
        register(AbilitySlot.OFFENSIVE, "seekerbolt",
                deps -> new SeekerBolt(plugin, deps.energyManager(), deps.teamManager(), deps.combatService(), configManager.get("seekerbolt")));
        register(AbilitySlot.OFFENSIVE, "shockmine",
                deps -> new ShockMine(plugin, deps.energyManager(), deps.teamManager(), deps.structureManager(), deps.combatService(), deps.debuffManager(), configManager.get("shockmine")));
        register(AbilitySlot.OFFENSIVE, "backstabber",
                deps -> new Backstabber(deps.energyManager(), deps.teamManager(), deps.combatService(), deps.debuffManager(), deps.damageVulnerabilityManager(), configManager.get("backstabber")));
        register(AbilitySlot.OFFENSIVE, "ashenfield",
                deps -> new AshenField(deps.energyManager(), deps.teamManager(), deps.combatService(), configManager.get("ashenfield")));
        register(AbilitySlot.OFFENSIVE, "hemorrhage",
                deps -> new Hemorrhage(deps.energyManager(), deps.teamManager(), deps.combatService(), deps.debuffManager(), configManager.get("hemorrhage")));
        register(AbilitySlot.OFFENSIVE, "contagionbomb",
                deps -> new ContagionBomb(plugin, deps.energyManager(), deps.teamManager(), deps.combatService(), configManager.get("contagionbomb")));
        register(AbilitySlot.OFFENSIVE, "skyfall",
                deps -> new Skyfall(deps.energyManager(), deps.teamManager(), deps.combatService(), configManager.get("skyfall")));
        register(AbilitySlot.OFFENSIVE, "mortar",
                deps -> new Mortar(plugin, deps.energyManager(), deps.teamManager(), deps.combatService(), configManager.get("mortar")));
        register(AbilitySlot.OFFENSIVE, "plunge",
                deps -> new Plunge(plugin, deps.energyManager(), deps.teamManager(), deps.combatService(), configManager.get("plunge")));
        register(AbilitySlot.OFFENSIVE, "ricochet",
                deps -> new Ricochet(plugin, deps.energyManager(), deps.teamManager(), deps.combatService(), configManager.get("ricochet")));
        register(AbilitySlot.OFFENSIVE, "whirlwind",
                deps -> new Whirlwind(plugin, deps.energyManager(), deps.teamManager(), deps.combatService(),
                        deps.speedBuffManager(), configManager.get("whirlwind")));
        register(AbilitySlot.OFFENSIVE, "boombastic",
                deps -> new Boombastic(deps.energyManager(), deps.teamManager(), deps.combatService(),
                        deps.speedBuffManager(), configManager.get("boombastic")));
        register(AbilitySlot.OFFENSIVE, "cull",
                deps -> new Cull(deps.energyManager(), deps.teamManager(), deps.combatService(),
                        deps.playerHealthManager(), configManager.get("cull")));
        register(AbilitySlot.OFFENSIVE, "sentry",
                deps -> new Sentry(deps.energyManager(), deps.teamManager(), deps.combatService(),
                        deps.structureManager(), configManager.get("sentry")));
        register(AbilitySlot.OFFENSIVE, "guidedpig2000",
                deps -> new GuidedPig2000(deps.energyManager(), deps.teamManager(), deps.combatService(), configManager.get("guidedpig2000")));
        register(AbilitySlot.OFFENSIVE, "teleport",
                deps -> new Teleport(deps.energyManager(), deps.teamManager(), deps.combatService(), configManager.get("teleport")));
        register(AbilitySlot.OFFENSIVE, "anvilfall",
                deps -> new AnvilFall(plugin, deps.energyManager(), deps.teamManager(), deps.combatService(),
                        deps.demolitionService(), configManager.get("anvilfall")));
        register(AbilitySlot.OFFENSIVE, "kingsguard",
                deps -> new KingsGuard(deps.energyManager(), deps.teamManager(),
                        deps.kingsGuardManager(), configManager.get("kingsguard")));
        register(AbilitySlot.OFFENSIVE, "arcanesiphon",
                deps -> new ArcaneSiphon(deps.energyManager(), deps.teamManager(),
                        deps.combatService(), configManager.get("arcanesiphon")));
        register(AbilitySlot.OFFENSIVE, "disruptor",
                deps -> new Disruptor(plugin, deps.energyManager(), deps.teamManager(),
                        deps.combatService(), deps.debuffManager(), configManager.get("disruptor")));
        register(AbilitySlot.OFFENSIVE, "shackle",
                deps -> new Shackle(plugin, deps.energyManager(), deps.teamManager(),
                        deps.combatService(), deps.debuffManager(), configManager.get("shackle")));
        register(AbilitySlot.OFFENSIVE, "cosmicbinding",
                deps -> new CosmicBinding(plugin, deps.energyManager(), deps.teamManager(),
                        deps.combatService(), deps.debuffManager(), configManager.get("cosmicbinding")));
        register(AbilitySlot.OFFENSIVE, "phasedive",
                deps -> new PhaseDive(plugin,deps.energyManager(), deps.teamManager(),
                        deps.combatService(), configManager.get("phasedive")));
        register(AbilitySlot.OFFENSIVE, "rampage",
                deps -> new Rampage(deps.energyManager(), deps.teamManager(),
                        deps.combatService(), configManager.get("rampage")));
        register(AbilitySlot.OFFENSIVE, "seismicshard",
                deps -> new SeismicShard(deps.energyManager(), deps.teamManager(), deps.combatService(),
                        deps.debuffManager(), deps.speedBuffManager(), configManager.get("seismicshard")));
        register(AbilitySlot.OFFENSIVE, "duskbringer",
                deps -> new Duskbringer(plugin, deps.energyManager(), deps.teamManager(), deps.combatService(),
                        deps.speedBuffManager(), configManager.get("duskbringer")));
        register(AbilitySlot.OFFENSIVE, "gravemark",
                deps -> new GraveMark(plugin, deps.energyManager(), deps.teamManager(), deps.combatService(),
                        deps.playerHealthManager(), configManager.get("gravemark")));

        // --- UTILITY ---
        register(AbilitySlot.UTILITY, "shadowstep",
                deps -> new ShadowStep(deps.cooldownManager(), deps.teamManager(), deps.combatUpgradeManager(), configManager.get("shadowstep"),deps.speedBuffManager()));
        register(AbilitySlot.UTILITY, "salmonform",
                deps -> new SalmonForm(deps.cooldownManager(), deps.combatUpgradeManager(), deps.speedBuffManager(),configManager.get("salmon_form")));
        register(AbilitySlot.UTILITY, "sparkbolt",
                deps -> new SparkBolt(deps.cooldownManager(), deps.teamManager(), deps.combatUpgradeManager(), deps.energyModifierManager(), configManager.get("sparkbolt")));
        register(AbilitySlot.UTILITY, "sugarrush",
                deps -> new SugarRush(deps.cooldownManager(), deps.combatUpgradeManager(), deps.debuffManager(), configManager.get("sugarrush"),deps.speedBuffManager()));
        register(AbilitySlot.UTILITY, "sleepdart",
                deps -> new SleepDart(plugin, deps.cooldownManager(), deps.combatUpgradeManager(),
                        deps.teamManager(), deps.debuffManager(), deps.playerHealthManager(),
                        configManager.get("sleepdart")));
        register(AbilitySlot.UTILITY, "swap",
                deps -> new Swap(deps.cooldownManager(), deps.combatUpgradeManager(), configManager.get("swap")));
        register(AbilitySlot.UTILITY, "violentleap",
                deps -> new ViolentLeap(deps.cooldownManager(), deps.teamManager(), deps.combatUpgradeManager(), configManager.get("violentleap")));
        register(AbilitySlot.UTILITY, "wallofvines",
                deps -> new WallOfVines(deps.cooldownManager(), deps.combatUpgradeManager(), deps.structureManager(), deps.teamManager(), deps.debuffManager(), configManager.get("wallofvines")));
        register(AbilitySlot.UTILITY, "polymorph",
                deps -> new Polymorph(deps.cooldownManager(), deps.teamManager(), deps.debuffManager(), deps.combatUpgradeManager(), configManager.get("polymorph")));
        register(AbilitySlot.UTILITY, "barricade",
                deps -> new Barricade(deps.cooldownManager(), deps.combatUpgradeManager(), deps.structureManager(), configManager.get("barricade")));
        register(AbilitySlot.UTILITY, "phasewall",
                deps -> new PhaseWall(deps.cooldownManager(), deps.combatUpgradeManager(), deps.structureManager(), deps.teamManager(), configManager.get("phasewall")));
        register(AbilitySlot.UTILITY, "aegisscreen",
                deps -> new AegisScreen(plugin, deps.cooldownManager(), deps.combatUpgradeManager(), deps.structureManager(), deps.teamManager(), configManager.get("aegisscreen")));
        register(AbilitySlot.UTILITY, "cobwebfield",
                deps -> new CobwebField(deps.cooldownManager(), deps.combatUpgradeManager(), deps.structureManager(), deps.teamManager(), configManager.get("cobwebfield")));
        register(AbilitySlot.UTILITY, "golemfall",
                deps -> new GolemFall(plugin, deps.cooldownManager(), deps.combatUpgradeManager(), deps.teamManager(), deps.demolitionService(), configManager.get("golemfall")));
        register(AbilitySlot.UTILITY, "bullcharge",
                deps -> new BullCharge(plugin, deps.cooldownManager(), deps.combatUpgradeManager(), deps.demolitionService(), deps.movementLockManager(), configManager.get("bullcharge")));
        register(AbilitySlot.UTILITY, "corruption",
                deps -> new Corruption(deps.cooldownManager(), deps.teamManager(), deps.combatUpgradeManager(), deps.debuffManager(), configManager.get("corruption")));
        register(AbilitySlot.UTILITY, "magneticImpulse",
                deps -> new MagneticImpulse(plugin, deps.cooldownManager(), deps.debuffManager(), deps.combatUpgradeManager(), configManager.get("magneticImpulse")));
        register(AbilitySlot.UTILITY, "rocketgrab",
                deps -> new RocketGrab(plugin, deps.cooldownManager(), deps.teamManager(), deps.combatUpgradeManager(), configManager.get("rocketgrab")));
        register(AbilitySlot.UTILITY, "darkpassage",
                deps -> new DarkPassage(plugin, deps.cooldownManager(), deps.teamManager(), deps.combatUpgradeManager(), configManager.get("darkpassage")));
        register(AbilitySlot.UTILITY, "dodgeroll",
                deps -> new DodgeRoll(plugin, deps.cooldownManager(), deps.combatUpgradeManager(), deps.shieldManager(), configManager.get("dodgeroll")));
        register(AbilitySlot.UTILITY, "scavenger",
                deps -> new Scavenger(deps.cooldownManager(), deps.combatUpgradeManager(), deps.scavengerManager(), configManager.get("scavenger")));
        register(AbilitySlot.UTILITY, "primalroar",
                deps -> new PrimalRoar(plugin, deps.cooldownManager(), deps.combatUpgradeManager(), deps.shieldManager(), deps.debuffManager(), deps.teamManager(), configManager.get("primalroar")));
        register(AbilitySlot.UTILITY, "grit",
                deps -> new Grit(deps.cooldownManager(),deps.combatUpgradeManager(),deps.shieldManager(), configManager.get("grit")));
        register(AbilitySlot.UTILITY, "blink",
                deps -> new Blink(deps.cooldownManager(), deps.combatUpgradeManager(), configManager.get("blink")));
        register(AbilitySlot.UTILITY, "gust",
                deps -> new Gust(deps.cooldownManager(), deps.teamManager(), deps.combatUpgradeManager(), configManager.get("gust")));
        register(AbilitySlot.UTILITY, "echodecoy",
                deps -> new EchoDecoy(plugin, deps.cooldownManager(), deps.teamManager(), deps.debuffManager(), deps.combatUpgradeManager(), configManager.get("echodecoy")));
        register(AbilitySlot.UTILITY, "counter",
                deps -> new Counter(plugin, deps.cooldownManager(), deps.combatUpgradeManager(), configManager.get("counter")));
        register(AbilitySlot.UTILITY, "taunt",
                deps -> new Taunt(plugin, deps.cooldownManager(), deps.teamManager(), deps.combatUpgradeManager(), deps.combatService(), deps.debuffManager(), configManager.get("taunt")));
        register(AbilitySlot.UTILITY, "tether",
                deps -> new Tether(plugin, deps.cooldownManager(), deps.teamManager(), deps.debuffManager(), deps.combatUpgradeManager(), configManager.get("tether")));
        register(AbilitySlot.UTILITY, "shadowcloak",
                deps -> new ShadowCloak(deps.cooldownManager(), deps.shadowCloakManager(), deps.combatUpgradeManager(), configManager.get("shadowcloak")));
        register(AbilitySlot.UTILITY, "updraft",
                deps -> new Updraft(plugin, deps.cooldownManager(), deps.combatUpgradeManager(), configManager.get("updraft")));
        register(AbilitySlot.UTILITY, "cyclone",
                deps -> new Cyclone(plugin, deps.cooldownManager(), deps.teamManager(), deps.shieldManager(), deps.debuffManager(), deps.combatUpgradeManager(), configManager.get("cyclone")));
        register(AbilitySlot.UTILITY, "gravitywell",
                deps -> new GravityWell(plugin, deps.cooldownManager(), deps.teamManager(), deps.combatUpgradeManager(), configManager.get("gravitywell")));
        register(AbilitySlot.UTILITY, "tauntingglare",
                deps -> new TauntingGlare(plugin, deps.cooldownManager(), deps.teamManager(), deps.combatUpgradeManager(), configManager.get("tauntingglare")));
        register(AbilitySlot.UTILITY, "blackout",
                deps -> new Blackout(deps.cooldownManager(), deps.teamManager(), deps.debuffManager(), deps.combatUpgradeManager(), configManager.get("blackout")));
        register(AbilitySlot.UTILITY, "frenzy",
                deps -> new Frenzy(deps.cooldownManager(), deps.teamManager(), deps.debuffManager(), deps.speedBuffManager(), deps.combatUpgradeManager(), configManager.get("frenzy")));
        register(AbilitySlot.UTILITY, "metallicshove",
                deps -> new MetallicShove(plugin, deps.cooldownManager(), deps.teamManager(), deps.debuffManager(), deps.speedBuffManager(), deps.combatUpgradeManager(), configManager.get("metallicshove")));
        register(AbilitySlot.UTILITY, "phantomundertow",
                deps -> new PhantomUndertow(plugin, deps.cooldownManager(), deps.teamManager(),
                        deps.debuffManager(), deps.combatUpgradeManager(), configManager.get("phantomundertow")));
        register(AbilitySlot.UTILITY, "lightningrush",
                deps -> new LightningRush(plugin, deps.cooldownManager(), deps.teamManager(),
                        deps.debuffManager(), deps.speedBuffManager(), deps.combatUpgradeManager(),
                        configManager.get("lightningrush")));
        register(AbilitySlot.UTILITY, "purify",
                deps -> new Purify(plugin, deps.cooldownManager(), deps.teamManager(),
                        deps.debuffManager(), deps.combatUpgradeManager(), configManager.get("purify")));
        register(AbilitySlot.UTILITY, "glacialpath",
                deps -> new GlacialPath(plugin, deps.cooldownManager(), deps.teamManager(),
                        deps.debuffManager(), deps.combatUpgradeManager(), configManager.get("glacialpath")));
        register(AbilitySlot.UTILITY, "luckystrikes",
                deps -> new LuckyStrikes(deps.cooldownManager(), deps.runeManager(),
                        deps.combatUpgradeManager(), configManager.get("luckystrikes")));
        register(AbilitySlot.UTILITY, "flashback",
                deps -> new Flashback(plugin, deps.cooldownManager(), deps.teamManager(),
                        deps.debuffManager(), deps.combatUpgradeManager(), configManager.get("flashback")));
        register(AbilitySlot.UTILITY, "lifeline",
                deps -> new Lifeline(plugin, deps.cooldownManager(), deps.teamManager(),
                        deps.speedBuffManager(), deps.combatUpgradeManager(), configManager.get("lifeline")));


        // --- SUPPORT ---
        register(AbilitySlot.SUPPORT, "holywater",
                deps -> new HolyWater(deps.cooldownManager(), deps.teamManager(), deps.playerHealthManager(), deps.debuffManager(), deps.combatUpgradeManager(), configManager.get("holywater")));
        register(AbilitySlot.SUPPORT, "boneshield",
                deps -> new BoneShield(deps.cooldownManager(), deps.orbitShieldManager(), deps.combatUpgradeManager(), configManager.get("boneshield")));
        register(AbilitySlot.SUPPORT, "cactusshield",
                deps -> new CactusShield(deps.cooldownManager(), deps.orbitShieldManager(), deps.combatUpgradeManager(), configManager.get("cactusshield")));
        register(AbilitySlot.SUPPORT, "starshield",
                deps -> new StarShield(deps.cooldownManager(), deps.orbitShieldManager(), deps.combatUpgradeManager(), configManager.get("starshield")));
        register(AbilitySlot.SUPPORT, "spongeshield",
                deps -> new SpongeShield(deps.cooldownManager(), deps.orbitShieldManager(), deps.combatUpgradeManager(), configManager.get("spongeshield")));
        register(AbilitySlot.SUPPORT, "lifebond",
                deps -> new LifeBond(plugin, deps.cooldownManager(), deps.teamManager(), deps.playerHealthManager(), deps.combatUpgradeManager(), configManager.get("lifebond")));
        register(AbilitySlot.SUPPORT, "healingtotem",
                deps -> new HealingTotem(deps.cooldownManager(), deps.combatUpgradeManager(), deps.structureManager(), deps.teamManager(), deps.playerHealthManager(), configManager.get("healingtotem")));
        register(AbilitySlot.SUPPORT, "treeoflife",
                deps -> new TreeOfLife(deps.cooldownManager(), deps.combatUpgradeManager(), deps.structureManager(), deps.teamManager(), deps.playerHealthManager(), configManager.get("treeoflife")));
        register(AbilitySlot.SUPPORT, "songofpower",
                deps -> new SongOfPower(deps.cooldownManager(), deps.combatUpgradeManager(), deps.teamManager(), deps.songOfPowerManager(), deps.energyModifierManager(), deps.debuffManager(), configManager.get("songofpower")));
        register(AbilitySlot.SUPPORT, "lifeleech",
                deps -> new LifeLeech(deps.cooldownManager(), deps.combatUpgradeManager(), deps.lifeLeechManager(), configManager.get("lifeleech")));
        register(AbilitySlot.SUPPORT, "etheralbody",
                deps -> new EtherealBody(deps.cooldownManager(), deps.etherealBodyManager(), deps.combatUpgradeManager(), configManager.get("etheralbody")));
        register(AbilitySlot.SUPPORT, "healingrain",
                deps -> new HealingRain(plugin, deps.cooldownManager(), deps.teamManager(), deps.playerHealthManager(), deps.combatUpgradeManager(), configManager.get("healingrain")));
        register(AbilitySlot.SUPPORT, "suzu",
                deps -> new Suzu(plugin, deps.cooldownManager(), deps.teamManager(), deps.playerHealthManager(), deps.shieldManager(), deps.combatUpgradeManager(), configManager.get("suzu")));
        register(AbilitySlot.SUPPORT, "blackshield",
                deps -> new BlackShield(deps.cooldownManager(), deps.combatUpgradeManager(), deps.teamManager(),
                        deps.shieldManager(), deps.debuffManager(), deps.playerHealthManager(),
                        configManager.get("blackshield")));
        register(AbilitySlot.SUPPORT, "bloodoffering",
                deps -> new BloodOffering(deps.cooldownManager(), deps.combatUpgradeManager(), deps.teamManager(),
                        deps.playerHealthManager(), configManager.get("bloodoffering")));
        register(AbilitySlot.SUPPORT, "discordorb",
                deps -> new DiscordOrb(plugin, deps.cooldownManager(), deps.teamManager(), deps.combatUpgradeManager(), deps.damageVulnerabilityManager(), configManager.get("discordorb")));
        register(AbilitySlot.SUPPORT, "healingbeam",
                deps -> new HealingBeam(deps.cooldownManager(), deps.teamManager(), deps.playerHealthManager(), deps.combatUpgradeManager(), configManager.get("healingbeam")));
        register(AbilitySlot.SUPPORT, "berserkerrage",
                deps -> new BerserkerRage(deps.playerHealthManager(), deps.damageBuffManager(), deps.cooldownManager(), deps.combatUpgradeManager(), configManager.get("berserkerrage")));
        register(AbilitySlot.SUPPORT, "magictable",
                deps -> new MagicTable(deps.cooldownManager(), deps.combatUpgradeManager(), deps.structureManager(), deps.teamManager(), deps.playerHealthManager(), configManager.get("magictable")));
        register(AbilitySlot.SUPPORT, "skittles",
                deps -> new Skittles(deps.cooldownManager(), deps.combatUpgradeManager(), deps.playerHealthManager(), deps.damageBuffManager(), deps.energyManager(), deps.debuffManager(), deps.speedBuffManager(), configManager.get("skittles")));
        register(AbilitySlot.SUPPORT, "gamblersheal",
                deps -> new GamblersHeal(deps.cooldownManager(),deps.playerHealthManager(), deps.combatUpgradeManager(), configManager.get("gamblersheal")));
        register(AbilitySlot.SUPPORT, "bloodthirst",
                deps -> new Bloodthirst(deps.cooldownManager(), deps.playerHealthManager(), deps.combatUpgradeManager(), configManager.get("bloodthirst")));
        register(AbilitySlot.SUPPORT, "meditation",
                deps -> new Meditation(deps.cooldownManager(), deps.playerHealthManager(), deps.combatUpgradeManager(), configManager.get("meditation")));
        register(AbilitySlot.SUPPORT, "rallybanner",
                deps -> new RallyBanner(plugin, deps.cooldownManager(), deps.combatUpgradeManager(), deps.teamManager(), deps.damageBuffManager(), deps.speedBuffManager(), deps.playerHealthManager(), configManager.get("rallybanner")));
        register(AbilitySlot.SUPPORT, "gamblersshield", deps -> new GamblersShield(deps.cooldownManager(), deps.orbitShieldManager(), deps.combatUpgradeManager(), configManager.get("gamblersshield")));
        register(AbilitySlot.SUPPORT, "secondwind",
                deps -> new SecondWind(plugin, deps.cooldownManager(), deps.playerHealthManager(), deps.combatUpgradeManager(), configManager.get("secondwind")));
        register(AbilitySlot.SUPPORT, "overcharge",
                deps -> new Overcharge(deps.energyManager(), deps.playerHealthManager(), configManager.get("overcharge")));
        register(AbilitySlot.SUPPORT, "bloodprojectile",
                deps -> new BloodProjectile(plugin, deps.cooldownManager(), deps.playerHealthManager(), deps.combatUpgradeManager(), deps.teamManager(),configManager.get("bloodprojectile")));
        register(AbilitySlot.SUPPORT, "momentum",
                deps -> new Momentum(plugin, deps.cooldownManager(), deps.playerHealthManager(), deps.combatUpgradeManager(), configManager.get("momentum")));
        register(AbilitySlot.SUPPORT, "lonewolf",
                deps -> new LoneWolf(plugin, deps.cooldownManager(), deps.teamManager(), deps.playerHealthManager(), deps.damageBuffManager(), deps.combatUpgradeManager(), configManager.get("lonewolf")));
        register(AbilitySlot.SUPPORT, "thornheart",
                deps -> new Thornheart(plugin, deps.cooldownManager(), deps.playerHealthManager(), deps.combatUpgradeManager(), configManager.get("thornheart")));
        register(AbilitySlot.SUPPORT, "vitalsiphon",
                deps -> new VitalSiphon(plugin, deps.cooldownManager(), deps.teamManager(), deps.playerHealthManager(), deps.combatService(), deps.combatUpgradeManager(), configManager.get("vitalsiphon")));
        register(AbilitySlot.SUPPORT, "adrenalinesurge",
                deps -> new AdrenalineSurge(deps.cooldownManager(), deps.energyManager(), deps.damageVulnerabilityManager(), deps.combatUpgradeManager(), configManager.get("adrenalinesurge")));
        register(AbilitySlot.SUPPORT, "woundrot",
                deps -> new WoundRot(plugin, deps.cooldownManager(), deps.teamManager(), deps.playerHealthManager(), deps.combatUpgradeManager(), configManager.get("woundrot")));
        register(AbilitySlot.SUPPORT, "timewarp",
                deps -> new TimeWarp(plugin, deps.cooldownManager(), deps.playerHealthManager(), deps.combatUpgradeManager(), configManager.get("timewarp")));
        register(AbilitySlot.SUPPORT, "absorptionshield",
                deps -> new AbsorptionShield(deps.cooldownManager(), deps.orbitShieldManager(), deps.combatUpgradeManager(), configManager.get("absorptionshield")));
        register(AbilitySlot.SUPPORT, "sadism",
                deps -> new Sadism(deps.cooldownManager(), deps.playerHealthManager(), deps.combatUpgradeManager(), configManager.get("sadism")));
        register(AbilitySlot.SUPPORT, "caffeineshot",
                deps -> new CaffeineShot(deps.cooldownManager(), deps.combatUpgradeManager(), deps.teamManager(),
                        deps.playerHealthManager(), deps.debuffManager(), deps.speedBuffManager(), configManager.get("caffeineshot")));
        register(AbilitySlot.SUPPORT, "soulboundhealing",
                deps -> new SoulboundHealing(plugin, deps.cooldownManager(), deps.playerHealthManager(),
                        deps.combatUpgradeManager(), configManager.get("soulboundhealing")));
        register(AbilitySlot.SUPPORT, "blessing",
                deps -> new Blessing(plugin, deps.cooldownManager(), deps.playerHealthManager(),
                        deps.combatUpgradeManager(), configManager.get("blessing")));
        register(AbilitySlot.SUPPORT, "tide",
                deps -> new Tide(plugin, deps.cooldownManager(), deps.teamManager(), deps.playerHealthManager(),
                        deps.combatUpgradeManager(), configManager.get("tide")));
        register(AbilitySlot.SUPPORT, "caretakershrine",
                deps -> new CaretakerShrine(plugin, deps.cooldownManager(), deps.teamManager(),
                        deps.playerHealthManager(), deps.speedBuffManager(), deps.combatUpgradeManager(),
                        configManager.get("caretakershrine")));
        register(AbilitySlot.SUPPORT, "safeguard",
                deps -> new Safeguard(deps.cooldownManager(), deps.teamManager(),
                        deps.playerHealthManager(), deps.combatUpgradeManager(),
                        configManager.get("safeguard")));
        register(AbilitySlot.SUPPORT, "laststand",
                deps -> new LastStand(plugin, deps.cooldownManager(), deps.teamManager(),
                        deps.playerHealthManager(), deps.shieldManager(), deps.combatUpgradeManager(),
                        configManager.get("laststand")));
        register(AbilitySlot.SUPPORT, "infiniteshield",
                deps -> new InfiniteShield(deps.cooldownManager(), deps.orbitShieldManager(),
                        deps.combatUpgradeManager(), configManager.get("infiniteshield")));
        register(AbilitySlot.SUPPORT, "flowergarden",
                deps -> new FlowerGarden(deps.cooldownManager(), deps.combatUpgradeManager(),
                        deps.structureManager(), deps.teamManager(), deps.playerHealthManager(),
                        configManager.get("flowergarden")));
        register(AbilitySlot.SUPPORT, "wardensoath",
                deps -> new WardensOath(deps.cooldownManager(), deps.orbitShieldManager(),
                        deps.combatUpgradeManager(), configManager.get("wardensoath")));

        // --- ULTIMATE ---
        register(AbilitySlot.ULTIMATE, "shieldwall",
                deps -> new ShieldWall(plugin, deps.cooldownManager(), deps.usageManager(), deps.shieldManager(), configManager.get("shieldwall")));
        register(AbilitySlot.ULTIMATE, "broodmother",
                deps -> new BroodMother(deps.cooldownManager(), deps.usageManager(), deps.broodMotherEntityManager(), deps.teamManager(), configManager.get("broodmother")));
        register(AbilitySlot.ULTIMATE, "absolutezero",
                deps -> new AbsoluteZero(deps.cooldownManager(), deps.usageManager(), deps.teamManager(), deps.combatService(), deps.debuffManager(), configManager.get("absolutezero")));
        register(AbilitySlot.ULTIMATE, "nanoboost",
                deps -> new NanoBoost(plugin, deps.cooldownManager(), deps.usageManager(), deps.teamManager(), deps.shieldManager(), deps.damageBuffManager(), configManager.get("nanoboost"),deps.speedBuffManager()));
        register(AbilitySlot.ULTIMATE, "divinejudgment",
                deps -> new DivineJudgment(deps.cooldownManager(), deps.usageManager(), deps.teamManager(), deps.shieldManager(), deps.combatService(), configManager.get("divinejudgment")));
        register(AbilitySlot.ULTIMATE, "healingwind",
                deps -> new HealingWind(deps.cooldownManager(), deps.usageManager(), deps.teamManager(), deps.playerHealthManager(), configManager.get("healingwind")));
        register(AbilitySlot.ULTIMATE, "thebox",
                deps -> new TheBox(plugin, deps.cooldownManager(), deps.teamManager(), deps.combatService(), deps.debuffManager(), deps.usageManager(), configManager.get("thebox")));
        register(AbilitySlot.ULTIMATE, "rewind",
                deps -> new Rewind(plugin, deps.cooldownManager(), deps.teamManager(), deps.usageManager(), configManager.get("rewind")));
        register(AbilitySlot.ULTIMATE, "staticfield",
                deps -> new StaticField(deps.cooldownManager(), deps.teamManager(), deps.combatService(), deps.debuffManager(), deps.usageManager(), configManager.get("staticfield")));
        register(AbilitySlot.ULTIMATE, "myriadtruths",
                deps -> new MyriadTruths(plugin, deps.cooldownManager(), deps.usageManager(), deps.teamManager(), deps.damageVulnerabilityManager(), configManager.get("myriadtruths")));
        register(AbilitySlot.ULTIMATE, "arenadomain",
                deps -> new ArenaDomain(plugin, deps.cooldownManager(), deps.usageManager(), deps.teamManager(), configManager.get("arenadomain")));
        register(AbilitySlot.ULTIMATE, "ninjadash",
                deps -> new NinjaDash(plugin, deps.cooldownManager(), deps.usageManager(), deps.teamManager(), deps.combatService(), configManager.get("ninjadash")));
        register(AbilitySlot.ULTIMATE, "berserk",
                deps -> new Berserk(plugin, deps.cooldownManager(), deps.usageManager(), deps.speedBuffManager(), configManager.get("berserk")));
        register(AbilitySlot.ULTIMATE, "zombieapocalypse",
                deps -> new ZombieApocalypse(deps.cooldownManager(), deps.usageManager(), deps.zombieEntityManager(), deps.teamManager(), configManager.get("zombieapocalypse")));
        register(AbilitySlot.ULTIMATE, "impregnation",
                deps -> new Impregnation(plugin, deps.cooldownManager(), deps.usageManager(), deps.teamManager(),
                        deps.matchManager(), deps.zombieEntityManager(), configManager.get("impregnation")));
        register(AbilitySlot.ULTIMATE, "bloodmoon",
                deps -> new BloodMoon(deps.cooldownManager(), deps.usageManager(), deps.teamManager(), deps.debuffManager(), configManager.get("bloodmoon")));
        register(AbilitySlot.ULTIMATE, "cataclysm",
                deps -> new Cataclysm(plugin, deps.cooldownManager(), deps.usageManager(), deps.teamManager(), deps.combatService(), deps.demolitionService(), configManager.get("cataclysm")));
        register(AbilitySlot.ULTIMATE, "timestop",
                deps -> new TimeStop(deps.cooldownManager(), deps.usageManager(), deps.teamManager(), deps.debuffManager(), configManager.get("timestop")));
        register(AbilitySlot.ULTIMATE, "warhorn",
                deps -> new WarHorn(deps.cooldownManager(), deps.usageManager(), deps.teamManager(), deps.damageBuffManager(), deps.speedBuffManager(), deps.playerHealthManager(), configManager.get("warhorn")));
        register(AbilitySlot.ULTIMATE, "sanctuary",
                deps -> new Sanctuary(plugin, deps.cooldownManager(), deps.usageManager(), deps.teamManager(), deps.shieldManager(), configManager.get("sanctuary")));
        register(AbilitySlot.ULTIMATE, "intervention",
                deps -> new Intervention(plugin, deps.cooldownManager(), deps.usageManager(), deps.teamManager(), deps.shieldManager(), configManager.get("intervention")));
        register(AbilitySlot.ULTIMATE, "portal",
                deps -> new Portal(plugin, deps.cooldownManager(), deps.usageManager(), deps.teamManager(), deps.structureManager(), configManager.get("portal")));
        register(AbilitySlot.ULTIMATE, "soullink",
                deps -> new SoulLink(deps.cooldownManager(), deps.usageManager(), deps.teamManager(), deps.soulLinkManager(), configManager.get("soullink")));
        register(AbilitySlot.ULTIMATE, "guardiancolossus",
                deps -> new GuardianColossus(deps.cooldownManager(), deps.usageManager(), deps.guardianColossusEntityManager(), configManager.get("guardiancolossus")));
        register(AbilitySlot.ULTIMATE, "reflectdamage",
                deps -> new ReflectDamage(plugin, deps.cooldownManager(), deps.usageManager(), configManager.get("reflectdamage")));
        register(AbilitySlot.ULTIMATE, "thunderarmor",
                deps -> new ThunderArmor(plugin, deps.cooldownManager(), deps.usageManager(), deps.shieldManager(), deps.debuffManager(), configManager.get("thunderarmor")));
        register(AbilitySlot.ULTIMATE, "premonition",
                deps -> new Premonition(plugin, deps.cooldownManager(), deps.usageManager(), deps.playerHealthManager(), configManager.get("premonition")));
        register(AbilitySlot.ULTIMATE, "skillmanipulation",
                deps -> new SkillManipulation(plugin, deps.cooldownManager(), deps.usageManager(), configManager.get("skillmanipulation")));
        register(AbilitySlot.ULTIMATE, "undyingrage",
                deps -> new UndyingRage(plugin, deps.cooldownManager(), deps.usageManager(), deps.energyManager(), configManager.get("undyingrage")));
        register(AbilitySlot.ULTIMATE, "improvement",
                deps -> new Improvement(deps.cooldownManager(), deps.usageManager(), configManager.get("improvement")));
        register(AbilitySlot.ULTIMATE, "bloodpact",
                deps -> new BloodPact(deps.cooldownManager(), deps.usageManager(), deps.teamManager(),
                        deps.playerHealthManager(), deps.damageBuffManager(), configManager.get("bloodpact")));
        register(AbilitySlot.ULTIMATE, "encore",
                deps -> new Encore(plugin, deps.cooldownManager(), deps.usageManager(), deps.teamManager(), configManager.get("encore")));
        register(AbilitySlot.ULTIMATE, "treason",
                deps -> new Treason(plugin, deps.cooldownManager(), deps.usageManager(), deps.teamManager(),
                        deps.debuffManager(), configManager.get("treason")));
        register(AbilitySlot.ULTIMATE, "judgmentlance",
                deps -> new JudgmentLance(plugin, deps.cooldownManager(), deps.usageManager(), deps.teamManager(),
                        deps.combatService(), configManager.get("judgmentlance")));
        register(AbilitySlot.ULTIMATE, "infernalghast",
                deps -> new InfernalGhast(deps.cooldownManager(), deps.usageManager(), deps.teamManager(),
                        deps.infernalGhastEntityManager(), configManager.get("infernalghast")));
        register(AbilitySlot.ULTIMATE, "doomshroom",
                deps -> new DoomShroom(deps.cooldownManager(), deps.usageManager(), deps.structureManager(),
                        deps.teamManager(), deps.combatService(), configManager.get("doomshroom")));
        register(AbilitySlot.ULTIMATE, "tempest",
                deps -> new Tempest(plugin, deps.cooldownManager(), deps.usageManager(), deps.teamManager(),
                        deps.combatService(), configManager.get("tempest")));
        register(AbilitySlot.ULTIMATE, "glacialstorm",
                deps -> new GlacialStorm(plugin, deps.cooldownManager(), deps.usageManager(), deps.teamManager(),
                        deps.combatService(), deps.debuffManager(), configManager.get("glacialstorm")));
        register(AbilitySlot.ULTIMATE, "unstoppableforce",
                deps -> new UnstoppableForce(plugin, deps.cooldownManager(), deps.usageManager(), deps.teamManager(),
                        deps.combatService(), deps.debuffManager(), configManager.get("unstoppableforce")));
        register(AbilitySlot.ULTIMATE, "paranoia",
                deps -> new Paranoia(plugin, deps.cooldownManager(), deps.usageManager(), deps.teamManager(),
                        deps.combatService(), deps.debuffManager(), deps.matchManager(), configManager.get("paranoia")));
        register(AbilitySlot.ULTIMATE, "interdict",
                deps -> new Interdict(plugin, deps.cooldownManager(), deps.usageManager(), deps.teamManager(),
                        configManager.get("interdict")));
        register(AbilitySlot.ULTIMATE, "plaguewind",
                deps -> new PlagueWind(plugin, deps.cooldownManager(), deps.usageManager(), deps.teamManager(),
                        deps.combatService(), deps.debuffManager(), deps.playerHealthManager(),
                        configManager.get("plaguewind")));
        register(AbilitySlot.ULTIMATE, "martyrdom",
                deps -> new Martyrdom(deps.cooldownManager(), deps.usageManager(),
                        deps.playerHealthManager(), deps.damageBuffManager(), deps.shieldManager(),
                        configManager.get("martyrdom")));
        register(AbilitySlot.ULTIMATE, "trialbycombat",
                deps -> new TrialByCombat(plugin, deps.cooldownManager(), deps.usageManager(), deps.teamManager(),
                        deps.playerHealthManager(), configManager.get("trialbycombat")));


        // --- DEFAULTS ---
        defaults.put(AbilitySlot.OFFENSIVE, "fireball");
        defaults.put(AbilitySlot.UTILITY, "shadowstep");
        defaults.put(AbilitySlot.SUPPORT, "holywater");
        defaults.put(AbilitySlot.ULTIMATE, "shieldwall");
    }

    public void register(AbilitySlot slot, String id, AbilityFactory factory) {
        registry.get(slot).put(id, factory);
    }

    public Ability create(AbilitySlot slot, String id, AbilityDependencies deps) {
        AbilityFactory factory = registry.get(slot).get(id);
        if (factory == null) {
            // The id can be stale if an ability was removed while players still
            // have it saved in abilities.yml. Fall back to the slot default so
            // match creation (and previews) never fail on an unknown id.
            factory = registry.get(slot).get(getDefault(slot));
        }
        if (factory == null) {
            throw new IllegalArgumentException("Ability with id '" + id + "' doesn't exist");
        }
        return factory.create(deps);
    }

    public void clearPreviewCache() {
        previewCache.clear();
    }

    public String getDefault(AbilitySlot slot) {
        return defaults.get(slot);
    }

    public Set<String> getAvailableIds(AbilitySlot slot) {
        return registry.get(slot).keySet();
    }

    public void setPreviewDependencies(AbilityDependencies deps) {
        this.previewDependencies = deps;
    }

    /** Builds (or reuses a cached) throwaway instance of an ability purely to read its name/description/stats for menus. */
    public Ability createPreview(AbilitySlot slot, String id) {
        return previewCache.computeIfAbsent(slot.name() + ":" + id, k -> create(slot, id, previewDependencies));
    }

    public Ability get(String chosenId) {
        if (chosenId == null) return null;

        for (AbilitySlot slot : registry.keySet()) {
            Map<String, AbilityFactory> slotAbilities = registry.get(slot);
            if (slotAbilities.containsKey(chosenId)) {
                return createPreview(slot, chosenId);
            }
        }
        return null;
    }
}