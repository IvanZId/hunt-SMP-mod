package dev.huntsmp.pvp.gameplay.ability.sculk;

import dev.huntsmp.pvp.config.ConfigManager;
import dev.huntsmp.pvp.gameplay.ability.AbilityId;
import dev.huntsmp.pvp.gameplay.ability.activation.AbilityExecutionResult;
import dev.huntsmp.pvp.gameplay.ability.cooldown.CooldownManager;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;

import java.util.ArrayList;
import java.util.List;

/**
 * Sculk Sword — Blind Zone.
 *
 * Applies Glowing and Darkness to other eligible players within the configured
 * radius. The caster is excluded so the ability does not blind its owner.
 * The effect is executed only by the logical server.
 */
public final class BlindZoneAbility {
    private BlindZoneAbility() {
    }

    public static AbilityExecutionResult execute(ServerPlayer caster, CooldownManager cooldowns) {
        if (caster == null || !caster.isAlive() || caster.isSpectator()) {
            return AbilityExecutionResult.INVALID_STATE;
        }

        var config = ConfigManager.get();
        int radius = config.sculkBlindZoneRadius;
        double radiusSquared = (double) radius * radius;

        List<Player> targets = new ArrayList<>();
        for (Player candidate : caster.serverLevel().players()) {
            if (candidate == caster || !candidate.isAlive() || candidate.isSpectator()) {
                continue;
            }

            if (caster.distanceToSqr(candidate) <= radiusSquared) {
                targets.add(candidate);
            }
        }

        // Do not waste the cooldown when there is nobody to affect.
        if (targets.isEmpty()) {
            return AbilityExecutionResult.NO_VALID_TARGETS;
        }

        long now = System.currentTimeMillis();
        long cooldownMillis = Math.max(0L, config.sculkBlindZoneCooldownSeconds) * 1000L;

        if (!cooldowns.tryStart(caster.getUUID(), AbilityId.SCULK_BLIND_ZONE, now, cooldownMillis)) {
            return AbilityExecutionResult.ON_COOLDOWN;
        }

        int durationTicks = Math.max(1, config.sculkBlindZoneDurationSeconds) * 20;
        for (Player target : targets) {
            target.addEffect(new MobEffectInstance(
                    MobEffects.GLOWING,
                    durationTicks,
                    0,
                    false,
                    true,
                    true
            ));
            target.addEffect(new MobEffectInstance(
                    MobEffects.DARKNESS,
                    durationTicks,
                    0,
                    false,
                    true,
                    true
            ));
        }

        return AbilityExecutionResult.SUCCESS;
    }
}
