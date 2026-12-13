package org.latios.arenaBrawl.ranks;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.Bukkit;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Admin command to hand out the ranks registered in {@link RankRegistry}.
 */
public final class RankCommand implements CommandExecutor, TabCompleter {

    private static final String PERMISSION = "arenabrawl.admin.rank";

    private final RankManager rankManager;

    public RankCommand(RankManager rankManager) {
        this.rankManager = rankManager;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!sender.hasPermission(PERMISSION)) {
            sender.sendMessage(Component.text("You do not have permission to manage ranks.", NamedTextColor.RED));
            return true;
        }

        if (args.length == 0) {
            sendUsage(sender, label);
            return true;
        }

        String action = args[0].toLowerCase(Locale.ROOT);
        switch (action) {
            case "list" -> listRanks(sender);
            case "info" -> {
                Player target = resolveTarget(sender, args.length >= 2 ? args[1] : null);
                if (target == null) return true;
                sendInfo(sender, target);
            }
            case "set", "give" -> {
                if (args.length < 3) {
                    sendUsage(sender, label);
                    return true;
                }
                setRank(sender, args[1], args[2]);
            }
            case "remove", "clear", "take" -> {
                if (args.length < 2) {
                    sendUsage(sender, label);
                    return true;
                }
                removeRank(sender, args[1]);
            }
            default -> {
                // Shorthand: /rank <player> <rank>
                if (args.length >= 2) {
                    setRank(sender, args[0], args[1]);
                } else {
                    sendUsage(sender, label);
                }
            }
        }
        return true;
    }

    private Player resolveTarget(CommandSender sender, String name) {
        if (name == null) {
            if (sender instanceof Player player) {
                return player;
            }
            sender.sendMessage(Component.text("Console must specify a player.", NamedTextColor.RED));
            return null;
        }

        Player target = Bukkit.getPlayerExact(name);
        if (target == null) {
            sender.sendMessage(Component.text("Player not found or not online: " + name, NamedTextColor.RED));
        }
        return target;
    }

    private void setRank(CommandSender sender, String playerName, String rankId) {
        Player target = resolveTarget(sender, playerName);
        if (target == null) return;

        if (rankId.equalsIgnoreCase("none") || rankId.equalsIgnoreCase("remove")) {
            removeRank(sender, playerName);
            return;
        }

        Rank rank = RankRegistry.get(rankId);
        if (rank == null) {
            sender.sendMessage(Component.text("Unknown rank '" + rankId + "'. Use /rank list.", NamedTextColor.RED));
            return;
        }

        rankManager.setRank(target, rank);
        sender.sendMessage(Component.text("Gave ", NamedTextColor.GREEN)
                .append(rank.formatName(target.getName()))
                .append(Component.text(" the rank ", NamedTextColor.GREEN))
                .append(Component.text(rank.id(), NamedTextColor.WHITE))
                .append(Component.text(".", NamedTextColor.GREEN)));

        if (target.isOp()) {
            sender.sendMessage(Component.text(target.getName()
                    + " is OP, so they will keep displaying the automatic OP rank.",
                    NamedTextColor.YELLOW));
        }
    }

    private void removeRank(CommandSender sender, String playerName) {
        Player target = resolveTarget(sender, playerName);
        if (target == null) return;

        rankManager.clearRank(target);
        sender.sendMessage(Component.text("Removed the assigned rank from " + target.getName() + ".",
                NamedTextColor.GREEN));

        if (target.isOp()) {
            sender.sendMessage(Component.text(target.getName()
                    + " is OP, so they still display the automatic OP rank.", NamedTextColor.YELLOW));
        }
    }

    private void sendInfo(CommandSender sender, Player target) {
        Rank assigned = rankManager.getAssignedRank(target);
        Rank effective = rankManager.getRank(target);

        sender.sendMessage(Component.text("Rank info for " + target.getName() + ":", NamedTextColor.YELLOW));
        sender.sendMessage(Component.text("Assigned: ", NamedTextColor.GRAY)
                .append(assigned == null
                        ? Component.text("none", NamedTextColor.GRAY)
                        : assigned.formatName(target.getName())));
        sender.sendMessage(Component.text("Effective: ", NamedTextColor.GRAY)
                .append(effective == null
                        ? Component.text("none", NamedTextColor.GRAY)
                        : effective.formatName(target.getName())));

        if (effective != null && !effective.permissions().isEmpty()) {
            sender.sendMessage(Component.text("Permissions: ", NamedTextColor.GRAY)
                    .append(Component.text(String.join(", ", effective.permissions()), NamedTextColor.WHITE)));
        }
    }

    private void listRanks(CommandSender sender) {
        sender.sendMessage(Component.text("Registered ranks:", NamedTextColor.YELLOW));

        for (Rank rank : RankRegistry.all()) {
            sender.sendMessage(Component.text(" - ", NamedTextColor.DARK_GRAY)
                    .append(rank.prefixComponent())
                    .append(Component.text(" " + rank.id(), NamedTextColor.GRAY))
                    .append(Component.text(" (color " + rank.color().asHexString()
                            + ", weight " + rank.weight()
                            + (rank.defaultForOps() ? ", op default" : "")
                            + (rank.showInTab() ? "" : ", hidden in tab")
                            + ")", NamedTextColor.DARK_GRAY)));

            if (!rank.permissions().isEmpty()) {
                sender.sendMessage(Component.text("   permissions: " + String.join(", ", rank.permissions()),
                        NamedTextColor.DARK_GRAY));
            }
        }
    }

    private void sendUsage(CommandSender sender, String label) {
        sender.sendMessage(Component.text("Usage:", NamedTextColor.YELLOW));
        sender.sendMessage(Component.text("/" + label + " list", NamedTextColor.GRAY));
        sender.sendMessage(Component.text("/" + label + " info [player]", NamedTextColor.GRAY));
        sender.sendMessage(Component.text("/" + label + " set <player> <rank>", NamedTextColor.GRAY));
        sender.sendMessage(Component.text("/" + label + " remove <player>", NamedTextColor.GRAY));
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String alias, String[] args) {
        if (args.length == 0) {
            return List.of();
        }

        List<String> completions = new ArrayList<>();

        if (args.length == 1) {
            completions.addAll(List.of("list", "info", "set", "remove"));
            completions.addAll(onlinePlayerNames());
        } else if (args.length == 2) {
            String action = args[0].toLowerCase(Locale.ROOT);
            if (action.equals("set") || action.equals("give") || action.equals("remove")
                    || action.equals("clear") || action.equals("take") || action.equals("info")) {
                completions.addAll(onlinePlayerNames());
            } else {
                completions.addAll(rankIds());
                completions.add("none");
            }
        } else if (args.length == 3) {
            completions.addAll(rankIds());
            completions.add("none");
        }

        String last = args[args.length - 1].toLowerCase(Locale.ROOT);
        return completions.stream()
                .filter(completion -> completion.toLowerCase(Locale.ROOT).startsWith(last))
                .distinct()
                .sorted(String.CASE_INSENSITIVE_ORDER)
                .toList();
    }

    private List<String> onlinePlayerNames() {
        return Bukkit.getOnlinePlayers().stream()
                .map(Player::getName)
                .toList();
    }

    private List<String> rankIds() {
        return RankRegistry.all().stream()
                .map(Rank::id)
                .toList();
    }
}
