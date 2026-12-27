package dev.huntsmp.pvp.client.tooltip;

import dev.huntsmp.pvp.client.zoom.SonicChargeClient;
import dev.huntsmp.pvp.client.echo.EchoLocationClient;
import dev.huntsmp.pvp.content.weapon.ModItems;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.item.v1.ItemTooltipCallback;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;

/**
 * Client-only tooltip and presentation initialization.
 */
public final class WeaponTooltipClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        SonicChargeClient.initialize();
        EchoLocationClient.initialize();

        ItemTooltipCallback.EVENT.register((stack, tooltipContext, tooltipType, lines) -> {
            if (stack.getItem() == ModItems.SCULK_SWORD) {
                lines.add(Component.translatable("tooltip.hunt_smp_pvp.weapon.sculk_sword")
                        .withStyle(ChatFormatting.GRAY));
                lines.add(Component.translatable("tooltip.hunt_smp_pvp.ability.blind_zone")
                        .withStyle(ChatFormatting.AQUA));
                lines.add(Component.translatable("tooltip.hunt_smp_pvp.ability.sound_resonance")
                        .withStyle(ChatFormatting.AQUA));
                lines.add(Component.translatable("tooltip.hunt_smp_pvp.ability.call_of_abyss")
                        .withStyle(ChatFormatting.AQUA));
                lines.add(Component.translatable("tooltip.hunt_smp_pvp.ability.echo_location")
                        .withStyle(ChatFormatting.RED));
            } else if (stack.getItem() == ModItems.AMETHYST_DAGGER) {
                lines.add(Component.translatable("tooltip.hunt_smp_pvp.weapon.amethyst_dagger")
                        .withStyle(ChatFormatting.GRAY));
                lines.add(Component.translatable("tooltip.hunt_smp_pvp.ability.corrosion")
                        .withStyle(ChatFormatting.LIGHT_PURPLE));
                lines.add(Component.translatable("tooltip.hunt_smp_pvp.ability.amethyst_hail")
                        .withStyle(ChatFormatting.LIGHT_PURPLE));
                lines.add(Component.translatable("tooltip.hunt_smp_pvp.ability.crystal_rift")
                        .withStyle(ChatFormatting.LIGHT_PURPLE));
            }
        });
    }
}
