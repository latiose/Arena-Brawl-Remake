package org.latios.arenaBrawl.abilities;

import org.latios.arenaBrawl.general.MessageUtils;

import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.player.PlayerInteractEvent;
import org.latios.arenaBrawl.debuffs.DebuffManager;
import org.latios.arenaBrawl.debuffs.DebuffType;
import org.latios.arenaBrawl.game.MatchManager;
import org.latios.arenaBrawl.general.HoldToActivateTask;

public class AbilityTriggerListener implements Listener {
    private final AbilityManager abilityManager;
    private final MatchManager matchManager;
    private final DebuffManager debuffManager;

    private final HoldToActivateTask holdTask;

    public AbilityTriggerListener(AbilityManager abilityManager, DebuffManager debuffManager,
                                  MatchManager matchManager, HoldToActivateTask holdTask) {
        this.abilityManager = abilityManager;
        this.debuffManager = debuffManager;
        this.matchManager = matchManager;
        this.holdTask = holdTask;
    }

    @EventHandler
    public void onInteract(PlayerInteractEvent event) {
        if (event.getAction() != Action.RIGHT_CLICK_AIR
                && event.getAction() != Action.RIGHT_CLICK_BLOCK) {
            return;
        }

        Player player = event.getPlayer();

        if (!matchManager.isInMatch(player)) {
            return;
        }

        if (event.getAction() == Action.RIGHT_CLICK_BLOCK
                && event.getClickedBlock() != null
                && event.getClickedBlock().getType().isInteractable()) {
            return;
        }

        int heldSlot = player.getInventory().getHeldItemSlot();

        AbilitySlot abilitySlot = switch (heldSlot) {
            case 0 -> AbilitySlot.OFFENSIVE;
            case 1 -> AbilitySlot.UTILITY;
            case 2 -> AbilitySlot.SUPPORT;
            case 3 -> AbilitySlot.ULTIMATE;
            default -> null;
        };

        if (abilitySlot == null) {
            return;
        }

        Ability currentAbility = abilityManager.getAbility(player, abilitySlot);

        String disabledReason = null;
        if (debuffManager.hasDebuff(player, DebuffType.POLYMORPH)) {
            disabledReason = "MORPHED";
        } else if (debuffManager.hasDebuff(player, DebuffType.STUN)) {
            disabledReason = "STUNNED";
        } else if (debuffManager.hasDebuff(player, DebuffType.SLEEP)) {
            disabledReason = "ASLEEP";
        } else if (debuffManager.hasDebuff(player, DebuffType.SILENCE)) {
            disabledReason = "SILENCED";
        }

        if (disabledReason != null && !(currentAbility instanceof UsableWhileDisabled)) {
            player.sendMessage(MessageUtils.arenaPrefix() + "§cYou can't use abilities while " + disabledReason + "!");
            return;
        }

        if (abilitySlot == AbilitySlot.OFFENSIVE) {
            holdTask.onRightClick(player);
            return;
        }

        event.setCancelled(true);
        abilityManager.tryActivate(player, abilitySlot);
    }
}