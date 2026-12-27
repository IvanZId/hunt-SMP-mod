package dev.huntsmp.pvp.gameplay.ability.sculk;

import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;

/**
 * Stores Sound Resonance charge by player UUID.
 *
 * All writes are server-authoritative. The value is kept while a player
 * reconnects to the same running server and is cleared on death or server stop.
 */
public final class ResonanceEnergyManager {
    private static final ConcurrentMap<UUID, Double> ENERGY = new ConcurrentHashMap<>();

    private ResonanceEnergyManager() {
    }

    public static double get(UUID playerId) {
        return ENERGY.getOrDefault(playerId, 0.0);
    }

    public static double add(UUID playerId, double amount, double maximum) {
        if (playerId == null) {
            return 0.0;
        }
        if (!Double.isFinite(amount) || amount <= 0.0) {
            return get(playerId);
        }

        double cap = Math.max(0.0, maximum);
        return ENERGY.compute(playerId, (ignored, current) -> {
            double updated = (current == null ? 0.0 : current) + amount;
            return Math.min(cap, updated);
        });
    }

    /**
     * Removes and returns all currently stored energy.
     */
    public static double consume(UUID playerId) {
        if (playerId == null) {
            return 0.0;
        }

        Double current = ENERGY.remove(playerId);
        return current == null ? 0.0 : current;
    }

    public static void clear(UUID playerId) {
        if (playerId != null) {
            ENERGY.remove(playerId);
        }
    }

    public static void clearAll() {
        ENERGY.clear();
    }
}
