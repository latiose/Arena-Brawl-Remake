package org.latios.arenaBrawl.ranks;

import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * Global registry of the ranks available on the server.
 *
 * <p>Ranks are declared in the {@code ranks} section of {@code config.yml} and loaded
 * into this registry when the plugin starts. The registry can also be used by code
 * that creates ranks dynamically at runtime.</p>
 */
public final class RankRegistry {

    private static final Map<String, Rank> RANKS = new ConcurrentHashMap<>();
    private static final List<Rank> ORDERED = new CopyOnWriteArrayList<>();

    private RankRegistry() {
    }

    public static void register(Rank rank) {
        Objects.requireNonNull(rank, "rank");
        Rank previous = RANKS.put(rank.id(), rank);
        if (previous != null) {
            ORDERED.remove(previous);
        }
        ORDERED.add(rank);
        ORDERED.sort(Comparator
                .comparingInt(Rank::weight).reversed()
                .thenComparing(Rank::id));
    }

    public static Rank get(String id) {
        if (id == null) return null;
        return RANKS.get(id.trim().toLowerCase(Locale.ROOT));
    }

    /** Ranks ordered from highest to lowest weight. */
    public static List<Rank> all() {
        return List.copyOf(ORDERED);
    }

    /**
     * The highest-weight rank marked as the automatic rank for OP players. If no
     * rank is marked with {@code default-for-ops}, the {@code admin} rank is used.
     */
    public static Rank defaultForOps() {
        return ORDERED.stream()
                .filter(Rank::defaultForOps)
                .findFirst()
                .orElseGet(() -> get("admin"));
    }

    public static void clear() {
        RANKS.clear();
        ORDERED.clear();
    }
}
