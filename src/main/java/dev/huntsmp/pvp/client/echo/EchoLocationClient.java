package dev.huntsmp.pvp.client.echo;

import dev.huntsmp.pvp.content.weapon.ModItems;
import dev.huntsmp.pvp.network.EchoLocationChargePayload;
import dev.huntsmp.pvp.network.EchoLocationRevealPayload;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.Minecraft;

import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;

/** Client-only red outlines; no glowing state is sent to other players. */
public final class EchoLocationClient {
    private static final Map<Integer, Integer> REVEALED = new HashMap<>();
    private static boolean wasCharging;

    private EchoLocationClient() {
    }

    public static void initialize() {
        ClientPlayNetworking.registerGlobalReceiver(EchoLocationRevealPayload.TYPE,
                (payload, context) -> context.client().execute(() ->
                        REVEALED.put(payload.entityId(), Math.max(1, payload.durationTicks()))));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            boolean charging = client.player != null
                    && client.screen == null
                    && client.options.keyShift.isDown()
                    && client.player.getMainHandItem().is(ModItems.SCULK_SWORD)
                    && !client.options.keyUse.isDown();

            if (charging != wasCharging) {
                if (client.player != null && client.player.connection != null) {
                    ClientPlayNetworking.send(new EchoLocationChargePayload(charging));
                }
                wasCharging = charging;
            }

            Iterator<Map.Entry<Integer, Integer>> iterator = REVEALED.entrySet().iterator();
            while (iterator.hasNext()) {
                Map.Entry<Integer, Integer> entry = iterator.next();
                var entity = client.level == null ? null : client.level.getEntity(entry.getKey());
                if (entity == null) {
                    iterator.remove();
                    continue;
                }

                entity.setGlowingTag(true);
                int remaining = entry.getValue() - 1;
                if (remaining <= 0) {
                    entity.setGlowingTag(false);
                    iterator.remove();
                } else {
                    entry.setValue(remaining);
                }
            }

            if (client.player == null || client.screen != null
                    || !client.player.getMainHandItem().is(ModItems.SCULK_SWORD)) {
                if (wasCharging) {
                    if (client.player != null && client.player.connection != null) {
                        ClientPlayNetworking.send(new EchoLocationChargePayload(false));
                    }
                    wasCharging = false;
                }
            }
        });
    }

    public static boolean isRevealed(int entityId) {
        return REVEALED.containsKey(entityId);
    }
}
