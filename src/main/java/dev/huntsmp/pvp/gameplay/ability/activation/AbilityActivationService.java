package dev.huntsmp.pvp.gameplay.ability.activation;

import dev.huntsmp.pvp.content.weapon.ModItems;
import dev.huntsmp.pvp.gameplay.ability.AbilityId;
import dev.huntsmp.pvp.gameplay.ability.cooldown.CooldownManager;
import dev.huntsmp.pvp.gameplay.ability.sculk.BlindZoneAbility;
import dev.huntsmp.pvp.gameplay.ability.sculk.CallOfAbyssAbility;
import dev.huntsmp.pvp.gameplay.ability.sculk.EchoLocationAbility;
import dev.huntsmp.pvp.gameplay.ability.sculk.SonicChargeManager;
import dev.huntsmp.pvp.network.SonicChargeNetworking;
import net.fabricmc.fabric.api.event.player.UseItemCallback;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;

/** Central entry point for weapon right-click abilities. */
public final class AbilityActivationService {
    private static final CooldownManager COOLDOWNS = new CooldownManager();

    private AbilityActivationService() {
    }

    public static void initialize() {
        SonicChargeNetworking.initialize(COOLDOWNS);
        CallOfAbyssAbility.initialize();
        EchoLocationAbility.initialize();
        SonicChargeManager.initialize(COOLDOWNS);

        UseItemCallback.EVENT.register((player, level, hand) -> {
            if (hand != InteractionHand.MAIN_HAND) {
                return InteractionResult.PASS;
            }
            if (!player.getItemInHand(hand).is(ModItems.SCULK_SWORD)) {
                return InteractionResult.PASS;
            }
            if (player.isSpectator()) {
                return InteractionResult.FAIL;
            }
            if (level.isClientSide()) {
                return InteractionResult.SUCCESS;
            }
            if (!(player instanceof ServerPlayer serverPlayer)) {
                return InteractionResult.FAIL;
            }

            if (player.isCrouching()) {
                AbilityExecutionResult result = SonicChargeManager.begin(serverPlayer);
                sendSoundResonanceFeedback(serverPlayer, result);
                return InteractionResult.SUCCESS;
            }

            AbilityExecutionResult result = CallOfAbyssAbility.execute(serverPlayer, COOLDOWNS);
            sendCallOfAbyssFeedback(serverPlayer, result);
            return InteractionResult.SUCCESS;
        });
    }

    private static void sendCallOfAbyssFeedback(ServerPlayer player, AbilityExecutionResult result) {
        switch (result) {
            case SUCCESS -> player.displayClientMessage(
                    Component.translatable("message.hunt_smp_pvp.ability.call_of_abyss.success"),
                    true
            );
            case ON_COOLDOWN -> sendCooldown(player, AbilityId.SCULK_CALL_OF_THE_ABYSS);
            case NO_VALID_TARGETS -> { }
            case NO_ENERGY, CHARGING, INVALID_STATE -> sendInvalidState(player);
        }
    }

    private static void sendBlindZoneFeedback(ServerPlayer player, AbilityExecutionResult result) {
        switch (result) {
            case SUCCESS -> {
                player.level().playSound(
                        null,
                        player.blockPosition(),
                        SoundEvents.WARDEN_SONIC_BOOM,
                        SoundSource.PLAYERS,
                        0.9F,
                        0.8F
                );
                player.displayClientMessage(
                        Component.translatable("message.hunt_smp_pvp.ability.blind_zone.success"),
                        true
                );
            }
            case ON_COOLDOWN -> sendCooldown(player, AbilityId.SCULK_BLIND_ZONE);
            case NO_VALID_TARGETS -> player.displayClientMessage(
                    Component.translatable("message.hunt_smp_pvp.ability.blind_zone.no_targets"),
                    true
            );
            case NO_ENERGY, CHARGING, INVALID_STATE -> sendInvalidState(player);
        }
    }

    private static void sendSoundResonanceFeedback(
            ServerPlayer player,
            AbilityExecutionResult result
    ) {
        switch (result) {
            case CHARGING -> player.displayClientMessage(
                    Component.translatable("message.hunt_smp_pvp.ability.sound_resonance.charging"),
                    true
            );
            case SUCCESS -> player.displayClientMessage(
                    Component.translatable("message.hunt_smp_pvp.ability.sound_resonance.success"),
                    true
            );
            case ON_COOLDOWN -> sendCooldown(player, AbilityId.SCULK_RESONANCE);
            case NO_VALID_TARGETS -> player.displayClientMessage(
                    Component.translatable("message.hunt_smp_pvp.ability.sound_resonance.no_targets"),
                    true
            );
            case NO_ENERGY -> player.displayClientMessage(
                    Component.translatable("message.hunt_smp_pvp.ability.sound_resonance.no_energy"),
                    true
            );
            case INVALID_STATE -> sendInvalidState(player);
        }
    }

    private static void sendCooldown(ServerPlayer player, AbilityId abilityId) {
        long remaining = COOLDOWNS.remainingMillis(
                player.getUUID(),
                abilityId,
                System.currentTimeMillis()
        );
        long seconds = Math.max(1L, (remaining + 999L) / 1000L);
        player.displayClientMessage(
                Component.translatable("message.hunt_smp_pvp.ability.cooldown", seconds),
                true
        );
    }

    private static void sendInvalidState(ServerPlayer player) {
        player.displayClientMessage(
                Component.translatable("message.hunt_smp_pvp.ability.invalid_state"),
                true
        );
    }
}
