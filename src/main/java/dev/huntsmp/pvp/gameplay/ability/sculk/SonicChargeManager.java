package dev.huntsmp.pvp.gameplay.ability.sculk;

import dev.huntsmp.pvp.config.ConfigManager;
import dev.huntsmp.pvp.content.weapon.ModItems;
import dev.huntsmp.pvp.gameplay.ability.AbilityId;
import dev.huntsmp.pvp.gameplay.ability.activation.AbilityExecutionResult;
import dev.huntsmp.pvp.gameplay.ability.cooldown.CooldownManager;
import dev.huntsmp.pvp.network.SonicChargeNetworking;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;

import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.UUID;

/**
 * Server-authoritative charge timer. The client only receives visual state;
 * the actual firing time and direction are decided by the server.
 */
public final class SonicChargeManager {
    private static final Map<UUID, ChargingState> CHARGING_PLAYERS = new HashMap<>();
    private static CooldownManager cooldowns;

    private SonicChargeManager() {
    }

    public static void initialize(CooldownManager cooldownManager) {
        cooldowns = cooldownManager;
        ServerTickEvents.END_SERVER_TICK.register(SonicChargeManager::tick);

        ServerLifecycleEvents.SERVER_STOPPED.register(server -> {
            for (ChargingState state : CHARGING_PLAYERS.values()) {
                sendStoppedIfConnected(state.player);
            }
            CHARGING_PLAYERS.clear();
        });
    }

    public static AbilityExecutionResult begin(ServerPlayer player) {
        if (player == null || !player.isAlive() || player.isSpectator()
                || !player.getMainHandItem().is(ModItems.SCULK_SWORD)) {
            return AbilityExecutionResult.INVALID_STATE;
        }

        UUID playerId = player.getUUID();
        if (CHARGING_PLAYERS.containsKey(playerId)) {
            return AbilityExecutionResult.CHARGING;
        }

        long now = System.currentTimeMillis();
        if (cooldowns.remainingMillis(playerId, AbilityId.SCULK_RESONANCE, now) > 0L) {
            return AbilityExecutionResult.ON_COOLDOWN;
        }

        if (ResonanceEnergyManager.get(playerId) <= 0.0) {
            return AbilityExecutionResult.NO_ENERGY;
        }

        var config = ConfigManager.get();
        int durationTicks = Math.max(1, config.sculkResonanceChargeDurationTicks);

        CHARGING_PLAYERS.put(playerId, new ChargingState(player, durationTicks));
        SonicChargeNetworking.sendCharging(
                player,
                durationTicks,
                (float) config.sculkResonanceZoomFactor
        );

        return AbilityExecutionResult.CHARGING;
    }

    private static void tick(MinecraftServer server) {
        Iterator<Map.Entry<UUID, ChargingState>> iterator = CHARGING_PLAYERS.entrySet().iterator();

        while (iterator.hasNext()) {
            Map.Entry<UUID, ChargingState> entry = iterator.next();
            UUID playerId = entry.getKey();
            ChargingState state = entry.getValue();
            ServerPlayer player = state.player;

            if (server.getPlayerList().getPlayer(playerId) != player
                    || !player.isAlive()
                    || player.isRemoved()
                    || !player.getMainHandItem().is(ModItems.SCULK_SWORD)) {
                iterator.remove();
                sendStoppedIfConnected(player);
                continue;
            }

            state.remainingTicks--;
            if (state.remainingTicks > 0) {
                continue;
            }

            iterator.remove();
            SonicChargeNetworking.sendStopped(player);

            boolean hit = SoundResonanceAbility.fire(player, cooldowns);
            player.displayClientMessage(
                    Component.translatable(
                            hit
                                    ? "message.hunt_smp_pvp.ability.sound_resonance.hit"
                                    : "message.hunt_smp_pvp.ability.sound_resonance.missed"
                    ),
                    true
            );
        }
    }

    private static void sendStoppedIfConnected(ServerPlayer player) {
        if (player.connection != null && !player.isRemoved()) {
            SonicChargeNetworking.sendStopped(player);
        }
    }

    private static final class ChargingState {
        private final ServerPlayer player;
        private int remainingTicks;

        private ChargingState(ServerPlayer player, int remainingTicks) {
            this.player = player;
            this.remainingTicks = remainingTicks;
        }
    }
}
