package org.latios.arenaBrawl.abilities;

import org.bukkit.GameMode;
import org.bukkit.entity.Player;
import org.latios.arenaBrawl.abilities.cost.CooldownCost;
import org.latios.arenaBrawl.abilities.cost.EnergyCost;
import org.latios.arenaBrawl.abilities.cost.UltimateCost;
import org.latios.arenaBrawl.abilities.ultimate.Interdict;
import org.latios.arenaBrawl.general.MessageUtils;

import java.util.EnumMap;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class AbilityManager {

    private static final long FAIL_MESSAGE_COOLDOWN_MS = 500;

    private final Map<UUID, Map<AbilitySlot, Ability>> playerAbilities = new HashMap<>();
    private final Map<UUID, Integer> lastTick = new HashMap<>();
    private final Map<UUID, Long> lastFailMessage = new HashMap<>();

    public void setAbility(Player player, AbilitySlot slot, Ability ability) {
        playerAbilities
                .computeIfAbsent(player.getUniqueId(), k -> new EnumMap<>(AbilitySlot.class))
                .put(slot, ability);
    }

    public void clearAbilities(Player player) {
        playerAbilities.remove(player.getUniqueId());
        lastTick.remove(player.getUniqueId());
        lastFailMessage.remove(player.getUniqueId());
    }

    private void sendFailMessage(Player player, String message) {
        long nowMs = System.currentTimeMillis();
        Long last = lastFailMessage.get(player.getUniqueId());
        if (last != null && nowMs - last < FAIL_MESSAGE_COOLDOWN_MS) return;

        lastFailMessage.put(player.getUniqueId(), nowMs);
        player.sendMessage(MessageUtils.arenaPrefix() + message);
    }

    public boolean tryActivate(Player player, AbilitySlot slot) {
        if (player.getGameMode() == GameMode.SPECTATOR) return false;

        Map<AbilitySlot, Ability> abilities = playerAbilities.get(player.getUniqueId());
        if (abilities == null || !abilities.containsKey(slot)) {
            sendFailMessage(player, "§cYou have no ability assigned to that slot.");
            return false;
        }

        int now = org.bukkit.Bukkit.getCurrentTick();
        Integer last = lastTick.put(player.getUniqueId(), now);
        if (last != null && last == now) return false;

        Ability ability = abilities.get(slot);
        AbilityCost cost = ability.getCost();

        if (slot == AbilitySlot.ULTIMATE && Interdict.blocksUltimate(player)) {
            int remaining = Interdict.getRemainingSeconds(player);
            sendFailMessage(player, "§cYour ultimates are interdicted"
                    + (remaining > 0 ? " for another " + remaining + "s" : "") + "!");
            return false;
        }

        if (!cost.canPay(player, slot)) {
            if (cost instanceof EnergyCost || cost.usesEnergy()) {
                sendFailMessage(player, "§e" + cost.describeRemaining(player));
            } else if (cost instanceof UltimateCost && cost.isPermanentlyUnavailable(player)) {
                sendFailMessage(player, "§e" + cost.describeRemaining(player));
            } else {
                sendFailMessage(player, "§eWait another " + cost.describeRemaining(player));
            }
            return false;
        }

        if (!ability.activate(player)) return false;
        cost.pay(player, slot);
        return true;
    }

    public Ability getAbility(Player player, AbilitySlot slot) {
        Map<AbilitySlot, Ability> abilities = playerAbilities.get(player.getUniqueId());
        return abilities != null ? abilities.get(slot) : null;
    }
}