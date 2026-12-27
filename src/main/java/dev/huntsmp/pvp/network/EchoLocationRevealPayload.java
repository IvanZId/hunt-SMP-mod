package dev.huntsmp.pvp.network;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;

/** Tells only the activating client to outline one discovered player. */
public record EchoLocationRevealPayload(int entityId, int durationTicks) implements CustomPacketPayload {
    public static final Type<EchoLocationRevealPayload> TYPE =
            new Type<>(Identifier.fromNamespaceAndPath("hunt_smp_pvp", "echo_location_reveal"));

    public static final StreamCodec<RegistryFriendlyByteBuf, EchoLocationRevealPayload> STREAM_CODEC =
            StreamCodec.composite(
                    ByteBufCodecs.VAR_INT, EchoLocationRevealPayload::entityId,
                    ByteBufCodecs.VAR_INT, EchoLocationRevealPayload::durationTicks,
                    EchoLocationRevealPayload::new
            );

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
