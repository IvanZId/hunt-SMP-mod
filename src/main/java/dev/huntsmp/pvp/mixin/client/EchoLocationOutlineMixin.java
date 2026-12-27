package dev.huntsmp.pvp.mixin.client;

import dev.huntsmp.pvp.client.echo.EchoLocationClient;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Forces a client-only red outline for entities revealed by Echo Location. */
@Mixin(Entity.class)
public abstract class EchoLocationOutlineMixin {
    @Inject(method = "isCurrentlyGlowing", at = @At("HEAD"), cancellable = true)
    private void huntSmpPvp$echoLocationGlow(CallbackInfoReturnable<Boolean> cir) {
        Entity entity = (Entity) (Object) this;
        if (EchoLocationClient.isRevealed(entity.getId())) {
            cir.setReturnValue(true);
        }
    }

    @Inject(method = "getTeamColor", at = @At("HEAD"), cancellable = true)
    private void huntSmpPvp$echoLocationRed(CallbackInfoReturnable<Integer> cir) {
        Entity entity = (Entity) (Object) this;
        if (EchoLocationClient.isRevealed(entity.getId())) {
            cir.setReturnValue(0xFF3030);
        }
    }
}
