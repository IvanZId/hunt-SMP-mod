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
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.UUID;

/** Server-authoritative Sculk Sword — Call of the Abyss. */
public final class CallOfAbyssAbility {
    private static final double RANGE = 16.0;
    private static final double PROJECTILE_SPEED = 1.65;
    private static final double PULL_SPEED = 0.58;
    private static final long COOLDOWN_MILLIS = 45_000L;
    private static final List<AbyssProjectile> PROJECTILES = new ArrayList<>();
    private static final List<ActivePull> ACTIVE_PULLS = new ArrayList<>();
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
                SoundEvents.WARDEN_SONIC_CHARGE,
                SoundSource.PLAYERS,
                0.8F,
                0.75F
        );
        return AbilityExecutionResult.SUCCESS;
    }

    private static void tick(MinecraftServer server) {
        tickProjectiles(server);
        tickPulls(server);
    }

    private static void tickProjectiles(MinecraftServer server) {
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
                startPull(caster, hitPlayer);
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

    private static void startPull(ServerPlayer caster, Player target) {
        Vec3 line = caster.position().subtract(target.position());
        double distance = line.length();
        if (distance < 1.2) {
            return;
        }

        Vec3 direction = line.scale(1.0 / distance);
        int durationTicks = Math.min(100, (int) Math.ceil(distance / PULL_SPEED) + 8);
        ACTIVE_PULLS.add(new ActivePull(
                caster.getUUID(),
                target,
                (ServerLevel) target.level(),
                direction,
                durationTicks,
                target.isNoGravity()
        ));

        target.setNoGravity(true);
        target.setDeltaMovement(direction.scale(PULL_SPEED));
        target.fallDistance = 0.0F;
        target.hurtMarked = true;
    }

    private static void tickPulls(MinecraftServer server) {
        Iterator<ActivePull> iterator = ACTIVE_PULLS.iterator();
        while (iterator.hasNext()) {
            ActivePull pull = iterator.next();
            ServerPlayer caster = server.getPlayerList().getPlayer(pull.ownerId);
            Player target = pull.target;
            Player currentTarget = pull.level.getPlayerByUUID(pull.targetId);
            if (currentTarget != null) {
                target = currentTarget;
            }

            if (!target.isAlive() || target.isSpectator()
                    || target.level() != pull.level || caster == null || !caster.isAlive()
                    || caster.level() != pull.level || pull.ticksRemaining-- <= 0
                    || target.distanceTo(caster) <= 1.35) {
                restoreTarget(pull, target);
                iterator.remove();
                continue;
            }

            // Move the target directly along the captured line. Do not use the
            // collision flags here: verticalCollision is normally true while standing
            // on the ground and used to cancel the pull immediately.
            target.setNoGravity(true);
            Vec3 step = pull.direction.scale(PULL_SPEED);
            var nextBox = target.getBoundingBox().move(step);
            if (!pull.level.noCollision(target, nextBox)) {
                restoreTarget(pull, target);
                iterator.remove();
                continue;
            }

            Vec3 nextPosition = target.position().add(step);
            target.setPos(nextPosition.x, nextPosition.y, nextPosition.z);
            target.setDeltaMovement(Vec3.ZERO);
            target.fallDistance = 0.0F;
            target.hurtMarked = true;
            pull.level.sendParticles(
                    ParticleTypes.SCULK_SOUL,
                    target.getX(), target.getY() + target.getBbHeight() * 0.5, target.getZ(),
                    1, 0.12, 0.18, 0.12, 0.005
            );
        }
    }

    private static void restoreTarget(ActivePull pull, Player target) {
        // Keep the entity reference so gravity is restored even if the player
        // disconnects or changes dimension before the next server tick.
        target.setNoGravity(pull.wasNoGravity);
        target.setDeltaMovement(target.getDeltaMovement().scale(0.2));
        target.fallDistance = 0.0F;
        target.hurtMarked = true;
    }

    private static void burst(ServerLevel level, Vec3 position) {
        level.sendParticles(ParticleTypes.SONIC_BOOM,
                position.x, position.y, position.z, 1, 0.0, 0.0, 0.0, 0.0);
        level.sendParticles(ParticleTypes.SCULK_SOUL,
                position.x, position.y, position.z, 12, 0.18, 0.18, 0.18, 0.025);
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

    private static final class ActivePull {
        private final UUID ownerId;
        private final UUID targetId;
        private final Player target;
        private final ServerLevel level;
        private final Vec3 direction;
        private final boolean wasNoGravity;
        private int ticksRemaining;

        private ActivePull(UUID ownerId, Player target, ServerLevel level, Vec3 direction,
                           int ticksRemaining, boolean wasNoGravity) {
            this.ownerId = ownerId;
            this.target = target;
            this.targetId = target.getUUID();
            this.level = level;
            this.direction = direction;
            this.ticksRemaining = ticksRemaining;
            this.wasNoGravity = wasNoGravity;
        }
    }
}
