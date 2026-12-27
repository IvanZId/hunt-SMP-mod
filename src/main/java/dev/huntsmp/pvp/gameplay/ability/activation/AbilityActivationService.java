package dev.huntsmp.pvp.gameplay.ability.activation;

import dev.huntsmp.pvp.content.weapon.ModItems;
import dev.huntsmp.pvp.gameplay.ability.cooldown.CooldownManager;
import dev.huntsmp.pvp.gameplay.ability.sculk.BlindZoneAbility;
import net.fabricmc.fabric.api.event.player.UseItemCallback;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;

/**
 * Central entry point for weapon right-click abilities.
 *
 * The client may request an activation by using its weapon; every gameplay
 * decision and effect is applied on the logical server. Individual ability
 * implementations remain separate from this input/dispatch layer.
 */
public final class AbilityActivationService {
    private static final CooldownManager COOLDOWNS = new CooldownManager();

    private AbilityActivationService() {
    }

    public static void initialize() {
        UseItemCallback.EVENT.register((player, level, hand) -> {
            if (hand != InteractionHand.MAIN_HAND) {
                return InteractionResult.PASS;
            }

            if (!player.getItemInHand(hand).is(ModItems.SCULK_SWORD)) {
                return InteractionResult.PASS;
            }

            // Shift + right-click is reserved for Sound Resonance and is not
            // intercepted until that ability is implemented.
            if (player.isCrouching()) {
                return InteractionResult.PASS;
            }

            if (player.isSpectator()) {
                return InteractionResult.FAIL;
            }

            // SUCCESS on the client sends the regular item-use request to the
            // server. The server callback below performs the actual ability.
            if (level.isClientSide()) {
                return InteractionResult.SUCCESS;
            }

            if (!(player instanceof ServerPlayer serverPlayer)) {
                return InteractionResult.FAIL;
            }

            AbilityExecutionResult result = BlindZoneAbility.execute(serverPlayer, COOLDOWNS);
            sendFeedback(serverPlayer, result);

            // Consume this right-click so vanilla item use cannot trigger a
            // second action for the same custom weapon.
            return InteractionResult.SUCCESS;
        });
    }

    private static void sendFeedback(ServerPlayer player, AbilityExecutionResult result) {
        switch (result) {
            case SUCCESS -> player.displayClientMessage(
                    Component.translatable("message.hunt_smp_pvp.ability.blind_zone.success"),
                    true
            );
            case ON_COOLDOWN -> {
                long remaining = COOLDOWNS.remainingMillis(
                        player.getUUID(),
                        dev.huntsmp.pvp.gameplay.ability.AbilityId.SCULK_BLIND_ZONE,
                        System.currentTimeMillis()
                );
                long seconds = Math.max(1L, (remaining + 999L) / 1000L);
                player.displayClientMessage(
                        Component.translatable("message.hunt_smp_pvp.ability.cooldown", seconds),
                        true
                );
            }
            case NO_VALID_TARGETS -> player.displayClientMessage(
                    Component.translatable("message.hunt_smp_pvp.ability.blind_zone.no_targets"),
                    true
            );
            case INVALID_STATE -> player.displayClientMessage(
                    Component.translatable("message.hunt_smp_pvp.ability.invalid_state"),
                    true
            );
        }
    }
}
