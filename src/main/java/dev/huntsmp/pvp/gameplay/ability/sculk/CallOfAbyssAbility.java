package dev.huntsmp.pvp.gameplay.ability.sculk;

import dev.huntsmp.pvp.content.weapon.ModItems;
import dev.huntsmp.pvp.gameplay.ability.AbilityId;
import dev.huntsmp.pvp.gameplay.ability.activation.AbilityExecutionResult;
import dev.huntsmp.pvp.gameplay.ability.cooldown.CooldownManager;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import java.util.List;

/** Server-authoritative Sculk Sword — Call of the Abyss. */
public final class CallOfAbyssAbility {
    private static final double RANGE = 16.0;
    private static final long COOLDOWN_MILLIS = 45_000L;

    private CallOfAbyssAbility() {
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

        Vec3 eye = caster.getEyePosition();
        Vec3 look = caster.getLookAngle().normalize();
        AABB searchBox = caster.getBoundingBox().expandTowards(look.scale(RANGE)).inflate(1.0);

        List<Player> candidates = caster.level().getEntitiesOfClass(
                Player.class,
                searchBox,
                target -> target != caster && target.isAlive() && !target.isSpectator()
        );

        Player selected = null;
        double bestOffset = Double.MAX_VALUE;
        for (Player candidate : candidates) {
            Vec3 toTarget = candidate.getEyePosition().subtract(eye);
            double alongRay = toTarget.dot(look);
            if (alongRay < 0.0 || alongRay > RANGE || !caster.hasLineOfSight(candidate)) {
                continue;
            }

            double perpendicularSquared = toTarget.subtract(look.scale(alongRay)).lengthSqr();
            double hitRadius = Math.max(0.65, candidate.getBbWidth() * 0.5 + 0.35);
            if (perpendicularSquared <= hitRadius * hitRadius && perpendicularSquared < bestOffset) {
                bestOffset = perpendicularSquared;
                selected = candidate;
            }
        }

        if (selected == null) {
            return AbilityExecutionResult.NO_VALID_TARGETS;
        }

        if (!cooldowns.tryStart(caster.getUUID(), AbilityId.SCULK_CALL_OF_THE_ABYSS,
                now, COOLDOWN_MILLIS)) {
            return AbilityExecutionResult.ON_COOLDOWN;
        }

        Vec3 pull = caster.position().subtract(selected.position()).normalize();
        selected.setDeltaMovement(pull.scale(1.15).add(0.0, 0.18, 0.0));
        selected.hurtMarked = true;
        return AbilityExecutionResult.SUCCESS;
    }
}
