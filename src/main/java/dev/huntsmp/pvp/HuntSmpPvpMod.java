package dev.huntsmp.pvp;

import dev.huntsmp.pvp.config.ConfigManager;
import dev.huntsmp.pvp.content.weapon.ModItems;
import dev.huntsmp.pvp.gameplay.ability.activation.AbilityActivationService;
import dev.huntsmp.pvp.gameplay.ability.sculk.SculkDamageTracker;
import dev.huntsmp.pvp.gameplay.health.WeaponHealthService;
import net.fabricmc.api.ModInitializer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class HuntSmpPvpMod implements ModInitializer {
    public static final String MOD_ID = "hunt_smp_pvp";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    @Override
    public void onInitialize() {
        ConfigManager.load();
        ModItems.initialize();
        WeaponHealthService.initialize();
        SculkDamageTracker.initialize();
        AbilityActivationService.initialize();

        LOGGER.info("Hunt SMP PvP Mod initialized for Minecraft 1.21.11");
    }
}
