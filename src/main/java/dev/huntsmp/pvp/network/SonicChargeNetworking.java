package dev.huntsmp.pvp.network;

import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.server.level.ServerPlayer;

/**
 * Common networking registration and server-to-client charge state updates.
 */
public final class SonicChargeNetworking {
    private SonicChargeNetworking() {
    }

    public static void initialize() {
        PayloadTypeRegistry.playS2C().register(
                SonicChargeStatePayload.TYPE,
                SonicChargeStatePayload.STREAM_CODEC
        );
    }

    public static void sendCharging(ServerPlayer player, int durationTicks, float zoomFactor) {
        ServerPlayNetworking.send(
                player,
                new SonicChargeStatePayload(true, durationTicks, zoomFactor)
        );
    }

    public static void sendStopped(ServerPlayer player) {
        ServerPlayNetworking.send(
                player,
                new SonicChargeStatePayload(false, 0, 1.0F)
        );
    }
}
