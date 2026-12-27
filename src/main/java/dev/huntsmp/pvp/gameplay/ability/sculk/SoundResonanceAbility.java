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
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

import java.util.Optional;

/**
 * Sculk Sword — Sound Resonance.
 *
 * Fires a charged sonic beam in the direction the player is looking when the
 * charge finishes. The beam stops at the first solid block or eligible player.
 *
 *     damage = baseDamage + energy * damagePerEnergy
 *
 * Defaults remain equivalent to 2 + energy / 25 health points.
 */
public final class SoundResonanceAbility {
    private SoundResonanceAbility() {
    }

    /**
     * Fires from the player's current eye position and current view direction.
     *
     * @return true if an eligible player was hit
     */
    public static boolean fire(ServerPlayer caster, CooldownManager cooldowns) {
        if (caster == null || !caster.isAlive() || caster.isSpectator()) {
            return false;
        }

        var config = ConfigManager.get();
        long now = System.currentTimeMillis();

        if (cooldowns.remainingMillis(caster.getUUID(), AbilityId.SCULK_RESONANCE, now) > 0L) {
            return false;
        }

        double storedEnergy = ResonanceEnergyManager.get(caster.getUUID());
        if (storedEnergy <= 0.0) {
            return false;
        }

        long cooldownMillis = Math.max(0L, config.sculkResonanceCooldownSeconds) * 1000L;
        if (!cooldowns.tryStart(caster.getUUID(), AbilityId.SCULK_RESONANCE, now, cooldownMillis)) {
            return false;
        }

        // Charge is spent when the shot actually leaves the player, even if it misses.
        double energy = ResonanceEnergyManager.consume(caster.getUUID());
        if (energy <= 0.0) {
            return false;
        }

        double damage = config.sculkResonanceBaseDamage
                + energy * config.sculkResonanceDamagePerEnergy;
        damage = Math.max(0.0, Math.min(20.0, damage));

        ServerLevel world = (ServerLevel) caster.level();
        Vec3 start = caster.getEyePosition();
        Vec3 direction = caster.getLookAngle().normalize();
        Vec3 maximumEnd = start.add(direction.scale(config.sculkResonanceRange));

        // A solid block truncates the beam; the shot cannot travel through walls.
        BlockHitResult blockHit = world.clip(new ClipContext(
                start,
                maximumEnd,
                ClipContext.Block.COLLIDER,
                ClipContext.Fluid.NONE,
                caster
        ));
        Vec3 traceEnd = blockHit.getType() == HitResult.Type.MISS
                ? maximumEnd
                : blockHit.getLocation();

        ServerPlayer firstTarget = null;
        Vec3 impactPosition = traceEnd;
        double nearestDistanceSquared = Double.MAX_VALUE;

        // Find the first player whose hitbox intersects the narrow beam.
        for (Player candidate : caster.level().players()) {
            if (!(candidate instanceof ServerPlayer target)
                    || target == caster
                    || !target.isAlive()
                    || target.isSpectator()
                    || target.isCreative()
                    || !caster.canHarmPlayer(target)) {
                continue;
            }

            Optional<Vec3> intersection = target.getBoundingBox()
                    .inflate(0.35)
                    .clip(start, traceEnd);

            if (intersection.isEmpty()) {
                continue;
            }

            Vec3 hitPosition = intersection.get();
            double distanceSquared = start.distanceToSqr(hitPosition);
            if (distanceSquared < nearestDistanceSquared) {
                nearestDistanceSquared = distanceSquared;
                firstTarget = target;
                impactPosition = hitPosition;
            }
        }

        world.playSound(
                null,
                caster.blockPosition(),
                SoundEvents.WARDEN_SONIC_BOOM,
                SoundSource.PLAYERS,
                1.0F,
                0.9F
        );

        // A thin sculk-colored trail makes the direction of the shot readable.
        double shotLength = start.distanceTo(impactPosition);
        int particleSteps = Math.max(1, (int) (shotLength / 1.25));
        for (int step = 1; step <= particleSteps; step++) {
            double progress = (double) step / particleSteps;
            Vec3 position = start.lerp(impactPosition, progress);
            world.sendParticles(
                    ParticleTypes.SCULK_SOUL,
                    position.x,
                    position.y,
                    position.z,
                    1,
                    0.0,
                    0.0,
                    0.0,
                    0.0
            );
        }

        world.sendParticles(
                ParticleTypes.SONIC_BOOM,
                impactPosition.x,
                impactPosition.y,
                impactPosition.z,
                1,
                0.0,
                0.0,
                0.0,
                0.0
        );

        if (firstTarget == null) {
            return false;
        }

        var damageSource = caster.damageSources().playerAttack(caster);
        return firstTarget.hurtServer(world, damageSource, (float) damage);
    }
}
