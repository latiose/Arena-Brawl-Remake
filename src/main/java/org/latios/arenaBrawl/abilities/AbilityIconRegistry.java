package org.latios.arenaBrawl.abilities;

import org.bukkit.Material;

import java.util.HashMap;
import java.util.Map;

public class AbilityIconRegistry {

    private final Map<String, Material> icons = new HashMap<>();
    private final Map<AbilitySlot, Material> fallbackBySlot = new java.util.EnumMap<>(AbilitySlot.class);

    public AbilityIconRegistry() {
        fallbackBySlot.put(AbilitySlot.OFFENSIVE, Material.IRON_SWORD);
        fallbackBySlot.put(AbilitySlot.UTILITY, Material.FEATHER);
        fallbackBySlot.put(AbilitySlot.SUPPORT, Material.GOLDEN_APPLE);
        fallbackBySlot.put(AbilitySlot.ULTIMATE, Material.NETHER_STAR);

        registerDefaults();
    }

    private void registerDefaults() {
        // --- OFFENSIVE ---
        icons.put("fireball", Material.FIRE_CHARGE);
        icons.put("snowball", Material.SNOWBALL);
        icons.put("melonlauncher", Material.MELON_SLICE);
        icons.put("pumpkinlauncher", Material.CARVED_PUMPKIN);
        icons.put("mushroomlauncher", Material.RED_MUSHROOM_BLOCK);
        icons.put("groundslam", Material.ANVIL);
        icons.put("freezingbreath", Material.BLUE_ICE);
        icons.put("evilbreath", Material.WITHER_ROSE);
        icons.put("feralscream", Material.SCULK_CATALYST);
        icons.put("smokebreath", Material.CAMPFIRE);
        icons.put("heavensbreath", Material.GLOWSTONE_DUST);
        icons.put("dragonsbreath", Material.DRAGON_BREATH);
        icons.put("ancientbreath", Material.NETHERITE_SCRAP);
        icons.put("flamebreath", Material.BLAZE_POWDER);
        icons.put("flowerbreath", Material.POPPY);
        icons.put("lightningstrike", Material.TRIDENT);
        icons.put("consume", Material.ROTTEN_FLESH);
        icons.put("dash", Material.FEATHER);
        icons.put("rocketchicken", Material.CHICKEN_SPAWN_EGG);
        icons.put("mysticshot", Material.ARROW);
        icons.put("laywaste", Material.TNT);
        icons.put("particlebeam", Material.END_ROD);
        icons.put("arcchain", Material.LIGHTNING_ROD);
        icons.put("burstfire", Material.CROSSBOW);
        icons.put("cookieshotgun", Material.COOKIE);
        icons.put("spikegrenade", Material.POINTED_DRIPSTONE);
        icons.put("void", Material.ENDER_EYE);
        icons.put("cowthrow", Material.LEATHER);
        icons.put("necromancy", Material.WITHER_SKELETON_SKULL);
        icons.put("seismicwave", Material.STONE_STAIRS);
        icons.put("venombloom", Material.POISONOUS_POTATO);
        icons.put("icespear", Material.ICE);
        icons.put("soulcannon", Material.SOUL_SAND);
        icons.put("flamesword", Material.NETHERITE_SWORD);
        icons.put("boomerangaxe", Material.IRON_AXE);
        icons.put("seekerbolt", Material.SPECTRAL_ARROW);
        icons.put("shockmine", Material.HEAVY_WEIGHTED_PRESSURE_PLATE);
        icons.put("backstabber", Material.DIAMOND_SWORD);
        icons.put("ashenfield", Material.CAMPFIRE);
        icons.put("hemorrhage", Material.REDSTONE);
        icons.put("contagionbomb", Material.SLIME_BALL);
        icons.put("skyfall", Material.END_CRYSTAL);
        icons.put("mortar", Material.FIREWORK_ROCKET);
        icons.put("plunge", Material.NETHERITE_BOOTS);
        icons.put("ricochet", Material.AMETHYST_SHARD);
        icons.put("whirlwind", Material.NETHERITE_SWORD);
        icons.put("boombastic", Material.TNT);
        icons.put("cull", Material.NETHERITE_HOE);
        icons.put("sentry", Material.TARGET);
        icons.put("guidedpig2000", Material.PORKCHOP);
        icons.put("enderbreath", Material.ENDERMITE_SPAWN_EGG);
        icons.put("teleport", Material.CHORUS_FRUIT);
        icons.put("anvilfall", Material.ANVIL);
        icons.put("arcanesiphon", Material.LAPIS_LAZULI);
        icons.put("disruptor", Material.SCULK_SENSOR);
        icons.put("shackle", Material.IRON_CHAIN);
        icons.put("cosmicbinding", Material.SPYGLASS);
        icons.put("phasedive", Material.COMPASS);
        icons.put("rampage", Material.SADDLE);
        icons.put("seismicshard", Material.STONE);
        icons.put("duskbringer", Material.SOUL_SAND);
        // --- UTILITY ---
        icons.put("shadowstep", Material.ENDER_PEARL);
        icons.put("salmonform", Material.SALMON);
        icons.put("sparkbolt", Material.GLOW_INK_SAC);
        icons.put("sugarrush", Material.SUGAR);
        icons.put("sleepdart", Material.TIPPED_ARROW);
        icons.put("swap", Material.ENDER_EYE);
        icons.put("violentleap", Material.RABBIT_FOOT);
        icons.put("wallofvines", Material.VINE);
        icons.put("polymorph", Material.WHITE_WOOL);
        icons.put("barricade", Material.COBBLESTONE_WALL);
        icons.put("phasewall", Material.GLASS_PANE);
        icons.put("aegisscreen", Material.AMETHYST_CLUSTER);
        icons.put("cobwebfield", Material.COBWEB);
        icons.put("golemfall", Material.IRON_BLOCK);
        icons.put("bullcharge", Material.LEATHER_HORSE_ARMOR);
        icons.put("corruption", Material.CRYING_OBSIDIAN);
        icons.put("magneticImpulse", Material.LODESTONE);
        icons.put("rocketgrab", Material.FISHING_ROD);
        icons.put("primalroar", Material.WOLF_ARMOR);
        icons.put("darkpassage", Material.OBSIDIAN);
        icons.put("dodgeroll", Material.LEATHER_BOOTS);
        icons.put("scavenger", Material.HOPPER);
        icons.put("grit", Material.BOW);
        icons.put("blink", Material.CHORUS_FRUIT);
        icons.put("gust", Material.WIND_CHARGE);
        icons.put("echodecoy", Material.ARMOR_STAND);
        icons.put("counter", Material.SHIELD);
        icons.put("taunt", Material.TURTLE_HELMET);
        icons.put("tether", Material.IRON_CHAIN);
        icons.put("shadowcloak", Material.BLACK_DYE);
        icons.put("updraft", Material.BREEZE_ROD);
        icons.put("cyclone", Material.LIGHT_BLUE_DYE);
        icons.put("gravitywell", Material.END_PORTAL_FRAME);
        icons.put("portal", Material.ENDER_PEARL);
        icons.put("tauntingglare", Material.OBSERVER);
        icons.put("blackout", Material.SPIDER_EYE);
        icons.put("frenzy", Material.POTION);
        icons.put("metallicshove", Material.IRON_BLOCK);
        icons.put("phantomundertow", Material.SOUL_TORCH);
        icons.put("lightningrush", Material.FIREWORK_STAR);
        icons.put("purify", Material.MILK_BUCKET);
        icons.put("glacialpath", Material.POWDER_SNOW_BUCKET);
        icons.put("luckystrikes", Material.RABBIT_FOOT);
        icons.put("flashback", Material.CLOCK);

        // --- SUPPORT ---
        icons.put("holywater", Material.POTION);
        icons.put("boneshield", Material.BONE);
        icons.put("cactusshield", Material.CACTUS);
        icons.put("starshield", Material.NETHER_STAR);
        icons.put("spongeshield", Material.SPONGE);
        icons.put("lifebond", Material.LEAD);
        icons.put("healingtotem", Material.BREWING_STAND);
        icons.put("treeoflife", Material.OAK_SAPLING);
        icons.put("doomshroom", Material.RED_MUSHROOM_BLOCK);
        icons.put("tempest", Material.LIGHTNING_ROD);
        icons.put("songofpower", Material.NOTE_BLOCK);
        icons.put("lifeleech", Material.REDSTONE);
        icons.put("etheralbody", Material.PHANTOM_MEMBRANE);
        icons.put("healingrain", Material.WATER_BUCKET);
        icons.put("suzu", Material.BELL);
        icons.put("blackshield", Material.BLACK_STAINED_GLASS);
        icons.put("bloodoffering", Material.CRIMSON_FUNGUS);
        icons.put("discordorb", Material.SHULKER_SHELL);
        icons.put("healingbeam", Material.BEACON);
        icons.put("berserkerrage", Material.REDSTONE_BLOCK);
        icons.put("magictable", Material.ENCHANTING_TABLE);
        icons.put("skittles", Material.RABBIT_STEW);
        icons.put("gamblersheal",Material.GOLDEN_APPLE);
        icons.put("meditation",Material.RED_BED);
        icons.put("bloodthirst",Material.SKELETON_SKULL);
        icons.put("rallybanner", Material.WHITE_BANNER);
        icons.put("gamblersshield", Material.CLOCK);
        icons.put("secondwind", Material.GLISTERING_MELON_SLICE);
        icons.put("overcharge", Material.EXPERIENCE_BOTTLE);
        icons.put("bloodprojectile", Material.NETHER_WART);
        icons.put("momentum", Material.RABBIT_FOOT);
        icons.put("lonewolf", Material.BONE);
        icons.put("thornheart", Material.SWEET_BERRIES);
        icons.put("vitalsiphon", Material.FERMENTED_SPIDER_EYE);
        icons.put("adrenalinesurge", Material.RED_DYE);
        icons.put("woundrot", Material.ROTTEN_FLESH);
        icons.put("timewarp", Material.WHITE_WOOL);
        icons.put("absorptionshield", Material.SHIELD);
        icons.put("sadism", Material.GHAST_TEAR);
        icons.put("soulboundhealing", Material.HEART_OF_THE_SEA);
        icons.put("blessing", Material.SUNFLOWER);
        icons.put("tide", Material.PRISMARINE_CRYSTALS);
        icons.put("caretakershrine", Material.GLOW_BERRIES);
        icons.put("safeguard", Material.FEATHER);
        icons.put("laststand", Material.NETHERITE_CHESTPLATE);
        icons.put("infiniteshield", Material.END_CRYSTAL);
        icons.put("flowergarden", Material.POPPY);

        // --- ULTIMATE ---
        icons.put("shieldwall", Material.SHIELD);
        icons.put("broodmother", Material.SPIDER_EYE);
        icons.put("absolutezero", Material.PACKED_ICE);
        icons.put("nanoboost", Material.GLOWSTONE);
        icons.put("divinejudgment", Material.TOTEM_OF_UNDYING);
        icons.put("healingwind", Material.ELYTRA);
        icons.put("thebox", Material.CHEST);
        icons.put("rewind", Material.CLOCK);
        icons.put("staticfield", Material.LIGHTNING_ROD);
        icons.put("myriadtruths", Material.ENCHANTED_BOOK);
        icons.put("arenadomain", Material.BEDROCK);
        icons.put("ninjadash", Material.STICK);
        icons.put("berserk", Material.BLAZE_ROD);
        icons.put("zombieapocalypse", Material.ZOMBIE_HEAD);
        icons.put("impregnation", Material.ZOMBIE_SPAWN_EGG);
        icons.put("bloodmoon", Material.REDSTONE);
        icons.put("cataclysm", Material.MAGMA_BLOCK);
        icons.put("timestop", Material.MAP);
        icons.put("warhorn", Material.GOAT_HORN);
        icons.put("sanctuary", Material.BEACON);
        icons.put("intervention", Material.ENCHANTED_GOLDEN_APPLE);
        icons.put("soullink", Material.SOUL_LANTERN);
        icons.put("guardiancolossus", Material.IRON_GOLEM_SPAWN_EGG);
        icons.put("reflectdamage", Material.IRON_CHESTPLATE);
        icons.put("thunderarmor", Material.GOLDEN_CHESTPLATE);
        icons.put("premonition", Material.RECOVERY_COMPASS);
        icons.put("skillmanipulation", Material.ECHO_SHARD);
        icons.put("kingsguard", Material.GOLDEN_HELMET);
        icons.put("undyingrage", Material.NETHERITE_SWORD);
        icons.put("improvement", Material.AMETHYST_SHARD);
        icons.put("bloodpact", Material.REDSTONE);
        icons.put("encore", Material.JUKEBOX);
        icons.put("treason", Material.RED_BANNER);
        icons.put("judgmentlance", Material.PRISMARINE_SHARD);
        icons.put("glacialstorm", Material.BLUE_ICE);
        icons.put("unstoppableforce", Material.DRIPSTONE_BLOCK);
        icons.put("paranoia", Material.SCULK_SHRIEKER);
        icons.put("infernalghast", Material.GHAST_SPAWN_EGG);
        icons.put("caffeineshot", Material.SUGAR);

        // --- NEW ABILITIES ---
        icons.put("gravemark", Material.WITHER_SKELETON_SKULL);
        icons.put("lifeline", Material.LEAD);
        icons.put("wardensoath", Material.SHIELD);
        icons.put("interdict", Material.SCULK_SENSOR);
        icons.put("plaguewind", Material.FERMENTED_SPIDER_EYE);
        icons.put("martyrdom", Material.TOTEM_OF_UNDYING);
        icons.put("trialbycombat", Material.CROSSBOW);
    }

    public Material getIcon(AbilitySlot slot, String id) {
        return icons.getOrDefault(id, fallbackBySlot.get(slot));
    }
}