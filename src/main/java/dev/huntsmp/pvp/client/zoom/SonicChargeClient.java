package dev.huntsmp.pvp.client.zoom;

import dev.huntsmp.pvp.network.SonicChargeStatePayload;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.Minecraft;
import net.minecraft.sounds.SoundEvents;

/**
 * Client presentation only. The client cannot decide when a shot is fired.
 */
@Environment(EnvType.CLIENT)
public final class SonicChargeClient {
    private static volatile float zoomMultiplier = 1.0F;
    private static float targetZoomMultiplier = 1.0F;
    private static boolean charging;

    private SonicChargeClient() {
    }

    public static void initialize() {
        ClientPlayNetworking.registerGlobalReceiver(
                SonicChargeStatePayload.TYPE,
                (payload, context) -> {
                    Minecraft client = context.client();

                    if (payload.charging()) {
                        charging = true;
                        targetZoomMultiplier = clampZoom(payload.zoomFactor());

                        if (client.player != null) {
                            client.player.playSound(SoundEvents.WARDEN_SONIC_CHARGE, 1.0F, 0.9F);
                        }
                    } else {
                        charging = false;
                        targetZoomMultiplier = 1.0F;
                    }
                }
        );

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            // Smooth both the zoom-in and zoom-out. The authoritative charge
            // end signal always comes from the server.
            zoomMultiplier += (targetZoomMultiplier - zoomMultiplier) * 0.22F;

            if (Math.abs(zoomMultiplier - targetZoomMultiplier) < 0.001F) {
                zoomMultiplier = targetZoomMultiplier;
            }

            if (client.player == null || client.level == null) {
                charging = false;
                targetZoomMultiplier = 1.0F;
            }
        });
    }

    public static float getZoomMultiplier() {
        return zoomMultiplier;
    }

    private static float clampZoom(float value) {
        if (!Float.isFinite(value)) {
            return 0.6F;
        }
        return Math.max(0.35F, Math.min(1.0F, value));
    }
}
