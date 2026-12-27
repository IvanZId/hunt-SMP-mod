package dev.huntsmp.pvp.network;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;

/** Client request to activate Blind Zone; the server validates the held weapon. */
public record BlindZonePayload() implements CustomPacketPayload {
    public static final Type<BlindZonePayload> TYPE =
            new Type<>(Identifier.fromNamespaceAndPath("hunt_smp_pvp", "blind_zone"));

    public static final StreamCodec<RegistryFriendlyByteBuf, BlindZonePayload> STREAM_CODEC =
            StreamCodec.unit(new BlindZonePayload());

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
