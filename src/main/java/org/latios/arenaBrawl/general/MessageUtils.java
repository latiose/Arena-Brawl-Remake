
package org.latios.arenaBrawl.general;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;

public class MessageUtils {

    private static final String ARROW = "⇛";

    /** Chat prefix shown before arena messages: gray brackets/colon, red "Arena". */
    public static String arenaPrefix() {
        return "§7[§cArena§7]: ";
    }

    /** Adventure version of {@link #arenaPrefix()} for component-based messages. */
    public static Component arenaPrefixComponent() {
        return Component.text("[", NamedTextColor.GRAY)
                .append(Component.text("Arena", NamedTextColor.RED))
                .append(Component.text("]: ", NamedTextColor.GRAY));
    }

    public static String positive() {
        return "§a" + ARROW + " §f";
    }

    public static String negative() {
        return "§c" + ARROW + " §f";
    }

    public static String noValidPlayer() {
        return "§eThere is no valid player within range!";
    }

    public static String noValidBlock() {
        return "§eSelect a valid block!";
    }
}