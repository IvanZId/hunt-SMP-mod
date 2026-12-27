package dev.huntsmp.pvp.gameplay.minecart;

import dev.huntsmp.pvp.config.ModConfig;

/**
 * Central access point for configurable TNT minecart rules.
 * Actual entity interaction and explosion hooks will be implemented in
 * this package, not in the mod initializer.
 */
public final class TntMinecartRules {
    private TntMinecartRules() {
    }

    public static int maxStackSize(ModConfig config) {
        return Math.max(1, config.maxStackedTntMinecarts);
    }

    public static boolean arrowTriggeredExplosionBreaksBlocks(ModConfig config) {
        return config.arrowTriggeredTntMinecartExplosionBreaksBlocks;
    }
}
