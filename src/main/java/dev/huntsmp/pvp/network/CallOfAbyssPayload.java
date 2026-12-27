package dev.huntsmp.pvp.network;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;

/** Client request to activate Call of the Abyss; the server validates everything. */
public record CallOfAbyssPayload() implements CustomPacketPayload {
    public static final Type<CallOfAbyssPayload> TYPE =
            new Type<>(Identifier.fromNamespaceAndPath("hunt_smp_pvp", "call_of_abyss"));

    public static final StreamCodec<RegistryFriendlyByteBuf, CallOfAbyssPayload> STREAM_CODEC =
            StreamCodec.unit(new CallOfAbyssPayload());

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
