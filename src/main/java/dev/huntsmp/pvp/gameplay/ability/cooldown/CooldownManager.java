package dev.huntsmp.pvp.gameplay.ability.cooldown;

import dev.huntsmp.pvp.gameplay.ability.AbilityId;

import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;

/**
 * Server-side cooldown state, separated by player and ability.
 *
 * Keys use player UUIDs so reconnecting does not reset cooldowns while the
 * server process remains alive. Do not clear entries on player disconnect.
 * World-persistent storage can be added behind this service in a later step
 * if cooldowns must also survive a complete server restart.
 */
public final class CooldownManager {
    private final ConcurrentMap<CooldownKey, Long> expiresAtMillis = new ConcurrentHashMap<>();

    /**
     * Starts a cooldown only if the ability is currently ready.
     *
     * @return true when the cooldown was started; false when it was active
     */
    public boolean tryStart(UUID playerId, AbilityId abilityId, long nowMillis, long durationMillis) {
        if (playerId == null || abilityId == null) {
            throw new IllegalArgumentException("Player UUID and ability ID are required");
        }

        long safeDuration = Math.max(0L, durationMillis);
        long expiry = safeAdd(nowMillis, safeDuration);
        CooldownKey key = new CooldownKey(playerId, abilityId);
        boolean[] started = {false};

        expiresAtMillis.compute(key, (ignored, currentExpiry) -> {
            if (currentExpiry != null && currentExpiry > nowMillis) {
                return currentExpiry;
            }
            started[0] = true;
            return expiry;
        });

        return started[0];
    }

    public long remainingMillis(UUID playerId, AbilityId abilityId, long nowMillis) {
        if (playerId == null || abilityId == null) {
            return 0L;
        }

        Long expiry = expiresAtMillis.get(new CooldownKey(playerId, abilityId));
        if (expiry == null) {
            return 0L;
        }

        return Math.max(0L, expiry - nowMillis);
    }

    public boolean isOnCooldown(UUID playerId, AbilityId abilityId, long nowMillis) {
        return remainingMillis(playerId, abilityId, nowMillis) > 0L;
    }

    /** Remove expired entries occasionally to keep the map small. */
    public void pruneExpired(long nowMillis) {
        expiresAtMillis.entrySet().removeIf(entry -> entry.getValue() <= nowMillis);
    }

    private static long safeAdd(long left, long right) {
        if (right > 0 && left > Long.MAX_VALUE - right) {
            return Long.MAX_VALUE;
        }
        return left + right;
    }

    private record CooldownKey(UUID playerId, AbilityId abilityId) {
    }
}
