package org.latios.arenaBrawl.ranks;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextColor;
import org.bukkit.Bukkit;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Player;
import org.bukkit.permissions.PermissionAttachment;
import org.bukkit.plugin.Plugin;
import org.latios.arenaBrawl.game.MatchManager;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.logging.Level;

/**
 * Loads, saves and applies ranks at runtime.
 */
public final class RankManager {

    private final Plugin plugin;
    private MatchManager matchManager;
    private final File file;
    private final YamlConfiguration config;
    private final Map<UUID, String> assignedRanks = new ConcurrentHashMap<>();
    private final Map<UUID, String> appliedRanks = new ConcurrentHashMap<>();
    private final Map<UUID, PermissionAttachment> permissionAttachments = new ConcurrentHashMap<>();

    public RankManager(Plugin plugin) {
        this.plugin = plugin;
        this.file = new File(plugin.getDataFolder(), "ranks.yml");

        plugin.saveDefaultConfig();
        loadRanks();

        if (!file.exists()) {
            plugin.getDataFolder().mkdirs();
            try {
                file.createNewFile();
            } catch (IOException e) {
                plugin.getLogger().log(Level.SEVERE, "Could not create ranks.yml", e);
            }
        }

        this.config = YamlConfiguration.loadConfiguration(file);
        loadAssignments();
    }

    /** Match state is needed only to hide the tab prefix while playing. */
    public void setMatchManager(MatchManager matchManager) {
        this.matchManager = matchManager;
    }

    /** Reads every rank definition from the {@code ranks} section of config.yml. */
    private void loadRanks() {
        RankRegistry.clear();

        FileConfiguration pluginConfig = plugin.getConfig();
        ConfigurationSection ranks = pluginConfig.getConfigurationSection("ranks");
        if (ranks == null) {
            ranks = copyDefaultRanks(pluginConfig);
        }
        if (ranks == null) {
            plugin.getLogger().severe("No 'ranks' section found in config.yml. Ranks are disabled.");
            return;
        }

        int loaded = 0;
        for (String id : ranks.getKeys(false)) {
            ConfigurationSection section = ranks.getConfigurationSection(id);
            if (section == null) {
                plugin.getLogger().warning("Rank '" + id + "' in config.yml is not a section. Skipping.");
                continue;
            }

            Rank rank = Rank.builder(id)
                    .prefix(section.getString("prefix", ""))
                    .color(parseColor(section.getString("color"), NamedTextColor.WHITE, id))
                    .weight(section.getInt("weight", 0))
                    .defaultForOps(section.getBoolean("default-for-ops", false))
                    .showInTab(section.getBoolean("show-in-tab", true))
                    .permissions(section.getStringList("permissions"))
                    .build();

            RankRegistry.register(rank);
            loaded++;
        }

        plugin.getLogger().info("Loaded " + loaded + " rank(s) from config.yml.");
    }

    /**
     * Existing installations may not have the ranks section yet. Copy the packaged
     * defaults into the live config once so ranks keep working after an update.
     */
    private ConfigurationSection copyDefaultRanks(FileConfiguration pluginConfig) {
        try (InputStream input = plugin.getResource("config.yml")) {
            if (input == null) return null;

            YamlConfiguration defaults = YamlConfiguration.loadConfiguration(
                    new InputStreamReader(input, StandardCharsets.UTF_8));
            ConfigurationSection defaultRanks = defaults.getConfigurationSection("ranks");
            if (defaultRanks == null) return null;

            for (Map.Entry<String, Object> entry : defaultRanks.getValues(true).entrySet()) {
                if (entry.getValue() instanceof ConfigurationSection) {
                    continue;
                }
                pluginConfig.set("ranks." + entry.getKey(), entry.getValue());
            }
            plugin.saveConfig();
            return pluginConfig.getConfigurationSection("ranks");
        } catch (IOException e) {
            plugin.getLogger().log(Level.SEVERE, "Could not copy the default ranks section", e);
            return null;
        }
    }

    private TextColor parseColor(String value, TextColor fallback, String rankId) {
        if (value == null || value.isBlank()) {
            return fallback;
        }

        String trimmed = value.trim();
        if (trimmed.startsWith("#")) {
            TextColor hex = TextColor.fromHexString(trimmed);
            if (hex != null) return hex;
        }

        NamedTextColor named = NamedTextColor.NAMES.value(trimmed.toLowerCase(Locale.ROOT));
        if (named != null) return named;

        plugin.getLogger().warning("Unknown color '" + value + "' for rank '" + rankId
                + "'. Using white instead.");
        return fallback;
    }

    private void loadAssignments() {
        ConfigurationSection section = config.getConfigurationSection("players");
        if (section == null) return;

        for (String key : section.getKeys(false)) {
            try {
                UUID uuid = UUID.fromString(key);
                String rankId = section.getString(key);
                if (rankId == null || RankRegistry.get(rankId) == null) {
                    plugin.getLogger().warning("Ignoring unknown rank '" + rankId + "' for " + key);
                    continue;
                }
                assignedRanks.put(uuid, RankRegistry.get(rankId).id());
            } catch (IllegalArgumentException e) {
                plugin.getLogger().warning("Ignoring invalid UUID in ranks.yml: " + key);
            }
        }
    }

    private void save() {
        config.set("players", null);
        for (Map.Entry<UUID, String> entry : assignedRanks.entrySet()) {
            config.set("players." + entry.getKey(), entry.getValue());
        }
        try {
            config.save(file);
        } catch (IOException e) {
            plugin.getLogger().log(Level.SEVERE, "Could not save ranks.yml", e);
        }
    }

    /** Rank explicitly assigned with the command, or {@code null} if none. */
    public Rank getAssignedRank(Player player) {
        return RankRegistry.get(assignedRanks.get(player.getUniqueId()));
    }

    /**
     * Rank used for chat/tab/permissions. OP players always receive the rank marked
     * as the OP default (ADMIN by default); everyone else uses their assigned rank.
     */
    public Rank getRank(Player player) {
        if (player.isOp()) {
            Rank opRank = RankRegistry.defaultForOps();
            if (opRank != null) return opRank;
        }
        return getAssignedRank(player);
    }

    /** Whether the player's effective rank is the one with the given id. */
    public boolean hasRank(Player player, String rankId) {
        Rank rank = getRank(player);
        return rank != null && rank.id().equals(rankId.trim().toLowerCase(Locale.ROOT));
    }

    public void setRank(Player player, Rank rank) {
        if (rank == null) {
            assignedRanks.remove(player.getUniqueId());
        } else {
            assignedRanks.put(player.getUniqueId(), rank.id());
        }
        save();
        applyPermissions(player);
        updateTabName(player);
    }

    public void clearRank(Player player) {
        setRank(player, null);
    }

    /** Replaces the player's rank permissions with the ones from their current rank. */
    public void applyPermissions(Player player) {
        UUID uuid = player.getUniqueId();

        PermissionAttachment previous = permissionAttachments.remove(uuid);
        if (previous != null) {
            try {
                player.removeAttachment(previous);
            } catch (IllegalArgumentException ignored) {
                // The attachment was already removed (for example when the plugin reloaded).
            }
        }

        Rank rank = getRank(player);
        if (rank == null) {
            appliedRanks.remove(uuid);
            return;
        }

        appliedRanks.put(uuid, rank.id());

        if (rank.permissions().isEmpty()) {
            return;
        }

        PermissionAttachment attachment = player.addAttachment(plugin);
        for (String permission : rank.permissions()) {
            attachment.setPermission(permission, true);
        }
        permissionAttachments.put(uuid, attachment);
    }

    /** Re-applies permissions if the player's effective rank changed (for example after /op). */
    private void syncPermissionsIfNeeded(Player player) {
        Rank rank = getRank(player);
        String current = rank == null ? null : rank.id();
        String applied = appliedRanks.get(player.getUniqueId());
        if (!Objects.equals(current, applied)) {
            applyPermissions(player);
        }
    }

    /** Updates the tab list entry for every online player. */
    public void updateAllTabNames() {
        for (Player player : Bukkit.getOnlinePlayers()) {
            syncPermissionsIfNeeded(player);
            updateTabName(player);
        }
    }

    /**
     * Re-applies permissions and tab names for every online player. Used after an
     * {@code /op} or {@code /deop} so OP players get the ADMIN rank immediately.
     */
    public void refreshAll() {
        for (Player player : Bukkit.getOnlinePlayers()) {
            syncPermissionsIfNeeded(player);
            updateTabName(player);
        }
    }

    /** Runs {@link #refreshAll()} on the next tick, once the current command finished. */
    public void scheduleRefresh() {
        Bukkit.getScheduler().runTask(plugin, this::refreshAll);
    }

    /**
     * Shows the rank prefix in the tab list only while the player is not inside a
     * match. During a match the custom list name is cleared so the per-viewer
     * scoreboard teams can add the team colors and the health suffix back.
     */
    public void updateTabName(Player player) {
        Rank rank = getRank(player);
        boolean inMatch = matchManager != null && matchManager.isInMatch(player);
        if (rank == null || !rank.showInTab() || inMatch) {
            player.playerListName(null);
        } else {
            player.playerListName(rank.formatName(player.getName()));
        }
    }

    public void handleJoin(Player player) {
        applyPermissions(player);
        updateTabName(player);
    }

    public void handleQuit(Player player) {
        permissionAttachments.remove(player.getUniqueId());
        appliedRanks.remove(player.getUniqueId());
    }

    public void applyToOnlinePlayers() {
        for (Player player : Bukkit.getOnlinePlayers()) {
            handleJoin(player);
        }
    }

    /** Starts a small task that keeps tab list names in sync with match state. */
    public void startTabUpdater() {
        Bukkit.getScheduler().runTaskTimer(plugin, this::updateAllTabNames, 20L, 20L);
    }
}
