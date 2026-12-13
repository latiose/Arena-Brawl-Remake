package org.latios.arenaBrawl.ranks;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextColor;
import net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer;

import java.util.Collection;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.Locale;
import java.util.Objects;
import java.util.Set;

/**
 * An immutable rank definition.
 *
 * <p>Ranks are defined in the {@code ranks} section of {@code config.yml}, loaded by
 * {@link RankManager} and registered in {@link RankRegistry}. They can be assigned to
 * players with the {@code /rank} command. A rank controls the chat/tab prefix, the name
 * color and the permissions granted while the player has it.</p>
 */
public final class Rank {

    private final String id;
    private final String prefix;
    private final TextColor color;
    private final int weight;
    private final boolean defaultForOps;
    private final boolean showInTab;
    private final Set<String> permissions;

    private Rank(Builder builder) {
        this.id = builder.id;
        this.prefix = builder.prefix;
        this.color = builder.color;
        this.weight = builder.weight;
        this.defaultForOps = builder.defaultForOps;
        this.showInTab = builder.showInTab;
        this.permissions = Collections.unmodifiableSet(new LinkedHashSet<>(builder.permissions));
    }

    public static Builder builder(String id) {
        return new Builder(id);
    }

    /** Stable id used by the command and the ranks.yml file. */
    public String id() {
        return id;
    }

    /** Raw prefix, for example {@code [ADMIN]}. Supports legacy {@code &} color codes. */
    public String prefix() {
        return prefix;
    }

    public TextColor color() {
        return color;
    }

    public int weight() {
        return weight;
    }

    /** Whether players that are OP but have no assigned rank get this rank automatically. */
    public boolean defaultForOps() {
        return defaultForOps;
    }

    /** Whether the prefix is shown in the tab list while the player is not in a match. */
    public boolean showInTab() {
        return showInTab;
    }

    public Set<String> permissions() {
        return permissions;
    }

    /** Prefix as a component, colored with the rank color if the prefix has no explicit color. */
    public Component prefixComponent() {
        return LegacyComponentSerializer.legacySection()
                .deserialize(prefix.replace('&', '§'))
                .colorIfAbsent(color);
    }

    /** {@code [PREFIX] PlayerName}, ready to use in chat or the tab list. */
    public Component formatName(String playerName) {
        Component name = Component.text(playerName, color);
        if (prefix.isBlank()) {
            return name;
        }
        return prefixComponent()
                .append(Component.text(" "))
                .append(name);
    }

    @Override
    public String toString() {
        return "Rank{" + id + "}";
    }

    public static final class Builder {

        private final String id;
        private String prefix = "";
        private TextColor color = NamedTextColor.WHITE;
        private int weight;
        private boolean defaultForOps;
        private boolean showInTab = true;
        private final Set<String> permissions = new LinkedHashSet<>();

        private Builder(String id) {
            this.id = Objects.requireNonNull(id, "id").trim().toLowerCase(Locale.ROOT);
            if (this.id.isEmpty()) {
                throw new IllegalArgumentException("Rank id cannot be empty");
            }
        }

        /** Prefix shown before the player name, e.g. {@code [ADMIN]}. Supports {@code &} codes. */
        public Builder prefix(String prefix) {
            this.prefix = prefix == null ? "" : prefix;
            return this;
        }

        public Builder color(TextColor color) {
            this.color = Objects.requireNonNull(color, "color");
            return this;
        }

        /** Higher weights are listed first and win when several ranks default for OPs. */
        public Builder weight(int weight) {
            this.weight = weight;
            return this;
        }

        public Builder defaultForOps(boolean defaultForOps) {
            this.defaultForOps = defaultForOps;
            return this;
        }

        public Builder showInTab(boolean showInTab) {
            this.showInTab = showInTab;
            return this;
        }

        public Builder permission(String permission) {
            if (permission != null && !permission.isBlank()) {
                this.permissions.add(permission.trim());
            }
            return this;
        }

        public Builder permissions(Collection<String> permissions) {
            if (permissions != null) {
                permissions.forEach(this::permission);
            }
            return this;
        }

        public Rank build() {
            return new Rank(this);
        }
    }
}
