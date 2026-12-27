package dev.huntsmp.pvp;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;

public final class ModConfig {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("hunt-smp-pvp.json");

    public int healthBonusOneWeapon = 4;
    public int healthBonusTwoWeapons = 8;
    public int healthBonusThreeWeapons = 10;

    public int sculkBlindZoneCooldownSeconds = 50;
    public int sculkBlindZoneRadius = 20;
    public int sculkBlindZoneDurationSeconds = 10;
    public int sculkResonanceCooldownSeconds = 10;
    public int sculkResonanceMaxEnergy = 150;
    public int sculkCallCooldownSeconds = 45;
    public int sculkCallMaxRange = 16;

    public int amethystCorrosionCooldownSeconds = 120;
    public int amethystCorrosionDurationSeconds = 6;
    public double amethystCorrosionArmorReductionPercent = 15.0;
    public int amethystHailCooldownSeconds = 80;
    public int amethystHailShardCount = 10;
    public double amethystHailShardDamage = 0.3;
    public int amethystRiftCooldownSeconds = 90;
    public int amethystBleedDurationSeconds = 5;
    public double amethystBleedDamagePerSecond = 0.5;

    public int maxStackedTntMinecarts = 3;
    public boolean arrowTriggeredTntMinecartExplosionBreaksBlocks = false;

    private static ModConfig INSTANCE = new ModConfig();
    private ModConfig() {}
    public static ModConfig get() { return INSTANCE; }

    public static void load() {
        try {
            Files.createDirectories(FILE.getParent());
            if (Files.notExists(FILE)) {
                save();
                return;
            }
            try (Reader reader = Files.newBufferedReader(FILE)) {
                ModConfig loaded = GSON.fromJson(reader, ModConfig.class);
                if (loaded != null) INSTANCE = loaded;
            }
        } catch (Exception exception) {
            HuntSmpPvpMod.LOGGER.error("Could not load config; defaults will be used.", exception);
            INSTANCE = new ModConfig();
        }
    }

    public static void save() {
        try {
            Files.createDirectories(FILE.getParent());
            try (Writer writer = Files.newBufferedWriter(FILE)) {
                GSON.toJson(INSTANCE, writer);
            }
        } catch (IOException exception) {
            HuntSmpPvpMod.LOGGER.error("Could not save config.", exception);
        }
    }
}
