package dev.huntsmp.pvp.mixin.client;

import dev.huntsmp.pvp.content.weapon.ModItems;
import dev.huntsmp.pvp.network.CallOfAbyssPayload;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.Minecraft;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Uses the vanilla drop-item key as the Sculk Sword's third ability key.
 * Inventory-screen dropping is untouched; only the in-world key press is consumed.
 */
@Environment(EnvType.CLIENT)
@Mixin(Minecraft.class)
public abstract class DropKeyAbilityMixin {
    @Inject(method = "handleKeybinds", at = @At("HEAD"))
    private void huntSmpPvp$activateCallOfAbyss(CallbackInfo ci) {
        Minecraft client = (Minecraft) (Object) this;
        if (client.player != null
                && client.screen == null
                && client.player.getMainHandItem().is(ModItems.SCULK_SWORD)
                && client.options.keyDrop.consumeClick()) {
            ClientPlayNetworking.send(new CallOfAbyssPayload());
        }
    }
}
