package dev.huntsmp.pvp.gameplay.ability.sculk;

import dev.huntsmp.pvp.config.ConfigManager;
import dev.huntsmp.pvp.gameplay.ability.AbilityId;
import dev.huntsmp.pvp.gameplay.ability.activation.AbilityExecutionResult;
import dev.huntsmp.pvp.gameplay.ability.cooldown.CooldownManager;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.player.Player;

import java.util.ArrayList;
import java.util.List;

/**
 * Sculk Sword — Sound Resonance.
 *
 * Consumes all stored charge and emits a short-range radial sonic shockwave.
 * The damage formula is configurable and defaults to:
 *
 *     damage = 2 + energy / 25
 *
 * Damage is applied by the server and respects the server's normal player
 * damage rules, including PvP/team restrictions and target armor.
 */
public final class SoundResonanceAbility {
    private SoundResonanceAbility() {
    }

    public static AbilityExecutionResult execute(ServerPlayer caster, CooldownManager cooldowns) {
        if (caster == null || !caster.isAlive() || caster.isSpectator()) {
            return AbilityExecutionResult.INVALID_STATE;
        }

        var config = ConfigManager.get();
        long now = System.currentTimeMillis();
        if (cooldowns.remainingMillis(caster.getUUID(), AbilityId.SCULK_RESONANCE, now) > 0L) {
            return AbilityExecutionResult.ON_COOLDOWN;
        }

        double storedEnergy = ResonanceEnergyManager.get(caster.getUUID());
        if (storedEnergy <= 0.0) {
            return AbilityExecutionResult.NO_ENERGY;
        }

        int radius = Math.max(1, config.sculkResonanceRadius);
        double radiusSquared = (double) radius * radius;
        List<ServerPlayer> targets = new ArrayList<>();

        for (Player candidate : caster.level().players()) {
            if (!(candidate instanceof ServerPlayer target)
                    || target == caster
                    || !target.isAlive()
                    || target.isSpectator()
                    || target.isCreative()
                    || !caster.canHarmPlayer(target)) {
                continue;
            }

            if (caster.distanceToSqr(target) <= radiusSquared && caster.hasLineOfSight(target)) {
                targets.add(target);
            }
        }

        if (targets.isEmpty()) {
            return AbilityExecutionResult.NO_VALID_TARGETS;
        }

        long cooldownMillis = Math.max(0L, config.sculkResonanceCooldownSeconds) * 1000L;
        if (!cooldowns.tryStart(caster.getUUID(), AbilityId.SCULK_RESONANCE, now, cooldownMillis)) {
            return AbilityExecutionResult.ON_COOLDOWN;
        }

        // Consume charge only after the cooldown and target checks have passed.
        double energy = ResonanceEnergyManager.consume(caster.getUUID());
        if (energy <= 0.0) {
            return AbilityExecutionResult.NO_ENERGY;
        }

        double damage = config.sculkResonanceBaseDamage
                + energy * config.sculkResonanceDamagePerEnergy;
        damage = Math.max(0.0, Math.min(20.0, damage));

        ServerLevel world = (ServerLevel) caster.level();
        var damageSource = caster.damageSources().playerAttack(caster);

        world.playSound(
                null,
                caster.blockPosition(),
                SoundEvents.WARDEN_SONIC_BOOM,
                SoundSource.PLAYERS,
                1.0F,
                0.85F
        );

        for (ServerPlayer target : targets) {
            target.hurtServer(world, damageSource, (float) damage);
            world.sendParticles(
                    ParticleTypes.SONIC_BOOM,
                    target.getX(),
                    target.getY() + target.getBbHeight() * 0.5,
                    target.getZ(),
                    1,
                    0.0,
                    0.0,
                    0.0,
                    0.0
            );
        }

        return AbilityExecutionResult.SUCCESS;
    }
}
