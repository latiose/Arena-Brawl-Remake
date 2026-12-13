package org.latios.arenaBrawl.abilities;

import org.bukkit.FluidCollisionMode;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.block.Block;
import org.bukkit.entity.Player;
import org.bukkit.util.BoundingBox;
import org.bukkit.util.RayTraceResult;
import org.bukkit.util.Vector;

/**
 * Shared destination resolver for teleport-style abilities.
 *
 * <p>Destinations never cross solid terrain: Teleport follows the view ray and
 * stops before the first block it hits, while Blink advances in small steps
 * from the player's feet. This prevents looking down from landing underneath
 * the map. A destination is only accepted when there is solid ground somewhere
 * below it, so teleporting over the void (off the edge of a floating arena) is
 * rejected too.</p>
 */
public final class TeleportSafety {

    private static final double STEP_SIZE = 0.25;
    private static final double GROUND_EPSILON = 0.1;
    private static final double HIT_BACKOFF = 0.05;
    private static final double PLAYER_HALF_WIDTH = 0.3;
    private static final double PLAYER_HEIGHT = 1.8;
    private static final double BOUNDARY_EPSILON = 1.0E-6;

    private TeleportSafety() {
    }

    /**
     * Resolves a destination along the player's view ray. This is what
     * Teleport uses: aiming at the floor lands on the exact block surface the
     * player is looking at, which is the intended way to use the ability.
     *
     * @return a safe location, or {@code null} when no safe position exists
     *         within range.
     */
    public static Location findRayDestination(Player player, double maxDistance) {
        Location eye = player.getEyeLocation();
        World world = eye.getWorld();
        if (world == null) return null;

        Vector direction = eye.getDirection();
        if (direction.lengthSquared() < 1.0E-6) {
            return null;
        }
        direction.normalize();

        double maxTravel = maxDistance;
        RayTraceResult hit = world.rayTraceBlocks(eye, direction, maxDistance,
                FluidCollisionMode.NEVER, true);
        if (hit != null && hit.getHitPosition() != null) {
            // Stop just before the hit block so the player never ends up
            // inside the floor/wall, and never underneath it.
            maxTravel = Math.max(0.0, hit.getHitPosition().distance(eye.toVector()) - HIT_BACKOFF);
        }

        for (double travel = maxTravel; travel > 0.0; travel -= STEP_SIZE) {
            Location candidate = eye.clone().add(direction.clone().multiply(travel));
            if (isSafe(candidate)) {
                return candidate;
            }
        }

        // Looking straight down at your feet: stay where you are (the ability
        // still deals its damage around the arrival point).
        Location origin = player.getLocation();
        return isSafe(origin) ? origin : null;
    }

    /**
     * Resolves a destination by walking forward from the player's feet. This
     * is what Blink uses, preserving its original movement behaviour.
     *
     * @return a safe location, or {@code null} when no safe position exists
     *         within range.
     */
    public static Location findFeetDestination(Player player, double maxDistance,
                                               double minTravelDistance) {
        Location origin = player.getLocation();
        Vector direction = player.getEyeLocation().getDirection();
        if (direction.lengthSquared() < 1.0E-6) {
            return null;
        }
        direction.normalize();

        Location lastSafe = origin.clone();
        double traveled = 0.0;

        while (traveled < maxDistance) {
            double step = Math.min(STEP_SIZE, maxDistance - traveled);
            Location next = lastSafe.clone().add(direction.clone().multiply(step));
            if (!fits(next) || !isInWorld(next)) {
                break;
            }
            lastSafe = next;
            traveled += step;
        }

        double minTravel = Math.min(minTravelDistance, maxDistance);

        // Walk back along the same ray until there is ground under the
        // destination. This prevents ending up over the void when the look
        // direction points off the edge of a floating arena.
        while (traveled >= minTravel) {
            if (hasGroundBelow(lastSafe)) {
                return lastSafe;
            }
            if (traveled <= minTravel) {
                break;
            }
            double step = Math.min(STEP_SIZE, traveled - minTravel);
            lastSafe.subtract(direction.clone().multiply(step));
            traveled -= step;
        }

        return null;
    }

    private static boolean isSafe(Location location) {
        return fits(location) && isInWorld(location) && hasGroundBelow(location);
    }

    private static boolean fits(Location location) {
        World world = location.getWorld();
        if (world == null) return false;

        // Check the whole player hitbox (0.6 x 0.6 x 1.8) against the exact
        // block collision shapes, so the destination cannot clip into walls,
        // floors, slabs or stairs.
        BoundingBox player = new BoundingBox(
                location.getX() - PLAYER_HALF_WIDTH,
                location.getY(),
                location.getZ() - PLAYER_HALF_WIDTH,
                location.getX() + PLAYER_HALF_WIDTH,
                location.getY() + PLAYER_HEIGHT,
                location.getZ() + PLAYER_HALF_WIDTH);

        int minX = (int) Math.floor(player.getMinX());
        int maxX = (int) Math.floor(player.getMaxX() - BOUNDARY_EPSILON);
        int minY = (int) Math.floor(player.getMinY());
        int maxY = (int) Math.floor(player.getMaxY() - BOUNDARY_EPSILON);
        int minZ = (int) Math.floor(player.getMinZ());
        int maxZ = (int) Math.floor(player.getMaxZ() - BOUNDARY_EPSILON);

        for (int bx = minX; bx <= maxX; bx++) {
            for (int by = minY; by <= maxY; by++) {
                for (int bz = minZ; bz <= maxZ; bz++) {
                    Block block = world.getBlockAt(bx, by, bz);
                    if (collides(block, player)) {
                        return false;
                    }
                }
            }
        }
        return true;
    }

    private static boolean collides(Block block, BoundingBox player) {
        for (BoundingBox box : block.getCollisionShape().getBoundingBoxes()) {
            BoundingBox absolute = box.clone().shift(block.getX(), block.getY(), block.getZ());
            if (absolute.overlaps(player)) {
                return true;
            }
        }
        return false;
    }

    private static boolean hasGroundBelow(Location location) {
        World world = location.getWorld();
        if (world == null) return false;

        int x = (int) Math.floor(location.getX());
        int z = (int) Math.floor(location.getZ());
        int startY = (int) Math.floor(location.getY() - GROUND_EPSILON);

        for (int y = startY; y >= world.getMinHeight(); y--) {
            if (!world.getBlockAt(x, y, z).isPassable()) {
                return true;
            }
        }
        return false;
    }

    private static boolean isInWorld(Location location) {
        World world = location.getWorld();
        if (world == null) return false;

        int y = location.getBlockY();
        return y >= world.getMinHeight() && y + 1 < world.getMaxHeight();
    }
}
