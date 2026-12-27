package dev.huntsmp.pvp.network;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.resources.Identifier;

/** Client reports whether the player is holding Shift with the Sculk Sword. */
public record EchoLocationChargePayload(boolean charging) implements CustomPacketPayload {
    public static final Type<EchoLocationChargePayload> TYPE =
            new Type<>(Identifier.fromNamespaceAndPath("hunt_smp_pvp", "echo_location_charge"));

    public static final StreamCodec<RegistryFriendlyByteBuf, EchoLocationChargePayload> STREAM_CODEC =
            StreamCodec.composite(
                    ByteBufCodecs.BOOL, EchoLocationChargePayload::charging,
                    EchoLocationChargePayload::new
            );

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
