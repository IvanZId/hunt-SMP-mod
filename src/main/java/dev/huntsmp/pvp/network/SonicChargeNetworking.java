package dev.huntsmp.pvp.network;

import dev.huntsmp.pvp.gameplay.ability.activation.AbilityExecutionResult;
import dev.huntsmp.pvp.gameplay.ability.cooldown.CooldownManager;
import dev.huntsmp.pvp.gameplay.ability.sculk.CallOfAbyssAbility;
import dev.huntsmp.pvp.gameplay.ability.sculk.BlindZoneAbility;
import dev.huntsmp.pvp.gameplay.ability.sculk.EchoLocationAbility;
import dev.huntsmp.pvp.content.weapon.ModItems;
import dev.huntsmp.pvp.gameplay.ability.AbilityId;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;

/** Common networking registration and ability state updates. */
public final class SonicChargeNetworking {
    private SonicChargeNetworking() {
    }

    public static void initialize(CooldownManager cooldowns) {
        PayloadTypeRegistry.playS2C().register(
                SonicChargeStatePayload.TYPE,
                SonicChargeStatePayload.STREAM_CODEC
        );
        PayloadTypeRegistry.playS2C().register(
                EchoLocationRevealPayload.TYPE,
                EchoLocationRevealPayload.STREAM_CODEC
        );
        PayloadTypeRegistry.playC2S().register(
                CallOfAbyssPayload.TYPE,
                CallOfAbyssPayload.STREAM_CODEC
        );
        PayloadTypeRegistry.playC2S().register(
                BlindZonePayload.TYPE,
                BlindZonePayload.STREAM_CODEC
        );
        PayloadTypeRegistry.playC2S().register(
                EchoLocationChargePayload.TYPE,
                EchoLocationChargePayload.STREAM_CODEC
        );

        ServerPlayNetworking.registerGlobalReceiver(
                EchoLocationChargePayload.TYPE,
                (payload, context) -> context.server().execute(() ->
                        EchoLocationAbility.setCharging(context.player(), payload.charging()))
        );

        ServerPlayNetworking.registerGlobalReceiver(
                BlindZonePayload.TYPE,
                (payload, context) -> context.server().execute(() -> {
                    ServerPlayer player = context.player();
                    if (!player.getMainHandItem().is(ModItems.SCULK_SWORD)) {
                        return;
                    }
                    AbilityExecutionResult result = BlindZoneAbility.execute(player, cooldowns);
                    switch (result) {
                        case SUCCESS -> {
                            player.level().playSound(null, player.blockPosition(),
                                    net.minecraft.sounds.SoundEvents.WARDEN_SONIC_BOOM,
                                    net.minecraft.sounds.SoundSource.PLAYERS, 0.9F, 0.8F);
                            player.displayClientMessage(
                                    Component.translatable("message.hunt_smp_pvp.ability.blind_zone.success"), true);
                        }
                        case ON_COOLDOWN -> {
                            long remaining = cooldowns.remainingMillis(
                                    player.getUUID(), AbilityId.SCULK_BLIND_ZONE, System.currentTimeMillis());
                            long seconds = Math.max(1L, (remaining + 999L) / 1000L);
                            player.displayClientMessage(
                                    Component.translatable("message.hunt_smp_pvp.ability.cooldown", seconds), true);
                        }
                        case NO_VALID_TARGETS -> { }
                        case INVALID_STATE, NO_ENERGY, CHARGING ->
                                player.displayClientMessage(
                                        Component.translatable("message.hunt_smp_pvp.ability.invalid_state"), true);
                    }
                })
        );

        ServerPlayNetworking.registerGlobalReceiver(
                CallOfAbyssPayload.TYPE,
                (payload, context) -> context.server().execute(() -> {
                    ServerPlayer player = context.player();
                    AbilityExecutionResult result = CallOfAbyssAbility.execute(player, cooldowns);
                    switch (result) {
                        case ON_COOLDOWN -> {
                            long remaining = cooldowns.remainingMillis(
                                    player.getUUID(),
                                    dev.huntsmp.pvp.gameplay.ability.AbilityId.SCULK_CALL_OF_THE_ABYSS,
                                    System.currentTimeMillis()
                            );
                            long seconds = Math.max(1L, (remaining + 999L) / 1000L);
                            player.displayClientMessage(
                                    Component.translatable("message.hunt_smp_pvp.ability.cooldown", seconds),
                                    true
                            );
                        }
                        case NO_VALID_TARGETS -> player.displayClientMessage(
                                Component.translatable("message.hunt_smp_pvp.ability.call_of_abyss.no_target"),
                                true
                        );
                        case INVALID_STATE, NO_ENERGY, CHARGING -> player.displayClientMessage(
                                Component.translatable("message.hunt_smp_pvp.ability.invalid_state"),
                                true
                        );
                        case SUCCESS -> { }
                    }
                })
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
