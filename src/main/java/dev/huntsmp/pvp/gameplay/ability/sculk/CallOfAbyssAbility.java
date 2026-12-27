package dev.huntsmp.pvp.gameplay.ability.sculk;

import dev.huntsmp.pvp.content.weapon.ModItems;
import dev.huntsmp.pvp.gameplay.ability.AbilityId;
import dev.huntsmp.pvp.gameplay.ability.activation.AbilityExecutionResult;
import dev.huntsmp.pvp.gameplay.ability.cooldown.CooldownManager;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.UUID;

/** Server-authoritative Sculk Sword — Call of the Abyss. */
public final class CallOfAbyssAbility {
    private static final double RANGE = 24.0;
    private static final double PROJECTILE_SPEED = 1.65;
    private static final double PULL_STRENGTH = 2.65;
    private static final long COOLDOWN_MILLIS = 45_000L;
    private static final List<AbyssProjectile> PROJECTILES = new ArrayList<>();
    private static boolean initialized;

    private CallOfAbyssAbility() {
    }

    public static void initialize() {
        if (initialized) {
            return;
        }
        initialized = true;
        ServerTickEvents.END_SERVER_TICK.register(CallOfAbyssAbility::tick);
    }

    public static AbilityExecutionResult execute(ServerPlayer caster, CooldownManager cooldowns) {
        if (caster == null || !caster.isAlive() || caster.isSpectator()
                || !caster.getMainHandItem().is(ModItems.SCULK_SWORD)) {
            return AbilityExecutionResult.INVALID_STATE;
        }

        long now = System.currentTimeMillis();
        if (cooldowns.remainingMillis(caster.getUUID(), AbilityId.SCULK_CALL_OF_THE_ABYSS, now) > 0L) {
            return AbilityExecutionResult.ON_COOLDOWN;
        }
        if (!cooldowns.tryStart(caster.getUUID(), AbilityId.SCULK_CALL_OF_THE_ABYSS,
                now, COOLDOWN_MILLIS)) {
            return AbilityExecutionResult.ON_COOLDOWN;
        }

        Vec3 direction = caster.getLookAngle().normalize();
        Vec3 origin = caster.getEyePosition().add(direction.scale(0.65));
        PROJECTILES.add(new AbyssProjectile(
                caster.getUUID(),
                (ServerLevel) caster.level(),
                origin,
                direction
        ));

        caster.level().playSound(
                null,
                caster.blockPosition(),
                net.minecraft.sounds.SoundEvents.WARDEN_SONIC_CHARGE,
                net.minecraft.sounds.SoundSource.PLAYERS,
                0.8F,
                0.75F
        );
        return AbilityExecutionResult.SUCCESS;
    }

    private static void tick(MinecraftServer server) {
        Iterator<AbyssProjectile> iterator = PROJECTILES.iterator();
        while (iterator.hasNext()) {
            AbyssProjectile projectile = iterator.next();
            ServerPlayer caster = server.getPlayerList().getPlayer(projectile.ownerId);
            if (caster == null || !caster.isAlive() || caster.level() != projectile.level
                    || projectile.travelled >= RANGE) {
                iterator.remove();
                continue;
            }

            Vec3 next = projectile.position.add(projectile.direction.scale(PROJECTILE_SPEED));
            projectile.level.sendParticles(
                    ParticleTypes.SCULK_SOUL,
                    projectile.position.x, projectile.position.y, projectile.position.z,
                    3, 0.035, 0.035, 0.035, 0.005
            );

            var blockHit = projectile.level.clip(new ClipContext(
                    projectile.position,
                    next,
                    ClipContext.Block.COLLIDER,
                    ClipContext.Fluid.NONE,
                    caster
            ));
            Vec3 segmentEnd = blockHit.getType() == HitResult.Type.MISS
                    ? next : blockHit.getLocation();

            Player hitPlayer = null;
            double nearest = Double.MAX_VALUE;
            for (Player candidate : projectile.level.players()) {
                if (candidate == caster || !candidate.isAlive() || candidate.isSpectator()) {
                    continue;
                }
                var intersection = candidate.getBoundingBox().inflate(0.2)
                        .clip(projectile.position, segmentEnd);
                if (intersection.isEmpty()) {
                    continue;
                }
                double distance = projectile.position.distanceToSqr(intersection.get());
                if (distance < nearest) {
                    nearest = distance;
                    hitPlayer = candidate;
                }
            }

            if (hitPlayer != null) {
                pullToCaster(caster, hitPlayer);
                burst(projectile.level, segmentEnd);
                iterator.remove();
                continue;
            }

            projectile.travelled += projectile.position.distanceTo(segmentEnd);
            projectile.position = segmentEnd;
            if (blockHit.getType() != HitResult.Type.MISS || projectile.travelled >= RANGE) {
                burst(projectile.level, projectile.position);
                iterator.remove();
            }
        }
    }

    private static void pullToCaster(ServerPlayer caster, Player target) {
        Vec3 towardOwner = caster.position().subtract(target.position());
        if (towardOwner.lengthSqr() < 1.0E-6) {
            towardOwner = new Vec3(0.0, 0.0, 1.0);
        }
        Vec3 impulse = towardOwner.normalize().scale(PULL_STRENGTH).add(0.0, 0.45, 0.0);
        target.setDeltaMovement(target.getDeltaMovement().scale(0.15).add(impulse));
        target.hurtMarked = true;
    }

    private static void burst(ServerLevel level, Vec3 position) {
        level.sendParticles(
                ParticleTypes.SONIC_BOOM,
                position.x, position.y, position.z,
                1, 0.0, 0.0, 0.0, 0.0
        );
        level.sendParticles(
                ParticleTypes.SCULK_SOUL,
                position.x, position.y, position.z,
                12, 0.18, 0.18, 0.18, 0.025
        );
    }

    private static final class AbyssProjectile {
        private final UUID ownerId;
        private final ServerLevel level;
        private final Vec3 direction;
        private Vec3 position;
        private double travelled;

        private AbyssProjectile(UUID ownerId, ServerLevel level, Vec3 position, Vec3 direction) {
            this.ownerId = ownerId;
            this.level = level;
            this.position = position;
            this.direction = direction;
        }
    }
}
