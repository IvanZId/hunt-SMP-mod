package dev.huntsmp.pvp.gameplay.ability.sculk;

import dev.huntsmp.pvp.content.weapon.ModItems;
import dev.huntsmp.pvp.network.EchoLocationRevealPayload;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;

import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.UUID;

/** Shift-held passive: after four seconds, reveals nearby players to the owner only. */
public final class EchoLocationAbility {
    private static final int CHARGE_TICKS = 80;
    private static final int REVEAL_TICKS = 100;
    private static final double RADIUS = 32.0;
    private static final Map<UUID, Integer> CHARGING = new HashMap<>();
    private static boolean initialized;

    private EchoLocationAbility() {
    }

    public static void initialize() {
        if (initialized) {
            return;
        }
        initialized = true;
        ServerTickEvents.END_SERVER_TICK.register(EchoLocationAbility::tick);
    }

    public static void setCharging(ServerPlayer player, boolean charging) {
        if (!charging) {
            CHARGING.remove(player.getUUID());
            return;
        }
        if (player.isAlive() && !player.isSpectator()
                && player.getMainHandItem().is(ModItems.SCULK_SWORD)) {
            CHARGING.putIfAbsent(player.getUUID(), 0);
        }
    }

    private static void tick(MinecraftServer server) {
        Iterator<Map.Entry<UUID, Integer>> iterator = CHARGING.entrySet().iterator();
        while (iterator.hasNext()) {
            Map.Entry<UUID, Integer> entry = iterator.next();
            ServerPlayer owner = server.getPlayerList().getPlayer(entry.getKey());
            if (owner == null || !owner.isAlive() || owner.isSpectator()
                    || !owner.isCrouching()
                    || !owner.getMainHandItem().is(ModItems.SCULK_SWORD)) {
                iterator.remove();
                continue;
            }

            int elapsed = entry.getValue() + 1;
            if (elapsed < CHARGE_TICKS) {
                entry.setValue(elapsed);
                continue;
            }

            double radiusSqr = RADIUS * RADIUS;
            for (Player target : server.getPlayerList().getPlayers()) {
                if (target == owner || target.level() != owner.level() || !target.isAlive() || target.isSpectator()
                        || target.distanceToSqr(owner) > radiusSqr) {
                    continue;
                }
                ServerPlayNetworking.send(owner,
                        new EchoLocationRevealPayload(target.getId(), REVEAL_TICKS));
            }

            owner.level().playSound(null, owner.blockPosition(),
                    net.minecraft.sounds.SoundEvents.WARDEN_SONIC_BOOM,
                    net.minecraft.sounds.SoundSource.PLAYERS, 0.8F, 1.4F);
            owner.displayClientMessage(
                    net.minecraft.network.chat.Component.translatable(
                            "message.hunt_smp_pvp.ability.echo_location.success"), true);
            iterator.remove();
        }
    }
}
