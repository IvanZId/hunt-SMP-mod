package dev.huntsmp.pvp;

import net.fabricmc.api.ModInitializer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class HuntSmpPvpMod implements ModInitializer {
    public static final String MOD_ID = "hunt_smp_pvp";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    @Override
    public void onInitialize() {
        ModConfig.load();
        LOGGER.info("Hunt SMP PvP Mod initialized for Minecraft 1.21.11");
    }
}
