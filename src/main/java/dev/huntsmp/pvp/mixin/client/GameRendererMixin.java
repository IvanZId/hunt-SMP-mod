package dev.huntsmp.pvp.mixin.client;

import dev.huntsmp.pvp.client.zoom.SonicChargeClient;
import net.minecraft.client.Camera;
import net.minecraft.client.renderer.GameRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Applies the client-only charge zoom to the normal world camera FOV.
 */
@Mixin(GameRenderer.class)
public abstract class GameRendererMixin {
    @Inject(method = "getFov", at = @At("RETURN"), cancellable = true)
    private void huntSmpPvp$applySonicChargeZoom(
            Camera camera,
            float tickProgress,
            boolean changingFov,
            CallbackInfoReturnable<Float> cir
    ) {
        if (changingFov) {
            cir.setReturnValue(cir.getReturnValue() * SonicChargeClient.getZoomMultiplier());
        }
    }
}
