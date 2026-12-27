package dev.huntsmp.pvp.network;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;

/**
 * Server-to-client state for the local player's Sonic Resonance charge-up.
 * The server remains authoritative; this packet only drives camera and sound.
 */
public record SonicChargeStatePayload(
        boolean charging,
        int durationTicks,
        float zoomFactor
) implements CustomPacketPayload {
    public static final Type<SonicChargeStatePayload> TYPE =
            new Type<>(Identifier.fromNamespaceAndPath("hunt_smp_pvp", "sonic_charge_state"));

    public static final StreamCodec<RegistryFriendlyByteBuf, SonicChargeStatePayload> STREAM_CODEC =
            StreamCodec.composite(
                    ByteBufCodecs.BOOL, SonicChargeStatePayload::charging,
                    ByteBufCodecs.VAR_INT, SonicChargeStatePayload::durationTicks,
                    ByteBufCodecs.FLOAT, SonicChargeStatePayload::zoomFactor,
                    SonicChargeStatePayload::new
            );

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
