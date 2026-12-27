package dev.huntsmp.pvp.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import dev.huntsmp.pvp.HuntSmpPvpMod;
import net.fabricmc.loader.api.FabricLoader;

import java.io.Reader;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * Owns configuration I/O. Gameplay code should read {@link #get()} and
 * should never read or write the JSON file directly.
 */
public final class ConfigManager {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Path FILE = FabricLoader.getInstance()
            .getConfigDir()
            .resolve("hunt-smp-pvp.json");

    private static ModConfig config = new ModConfig();

    private ConfigManager() {
    }

    public static synchronized ModConfig get() {
        return config;
    }

    public static synchronized void load() {
        try {
            Files.createDirectories(FILE.getParent());

            if (Files.notExists(FILE)) {
                config = new ModConfig();
                save();
                HuntSmpPvpMod.LOGGER.info("Created default config at {}", FILE);
                return;
            }

            try (Reader reader = Files.newBufferedReader(FILE)) {
                ModConfig loaded = GSON.fromJson(reader, ModConfig.class);
                config = loaded == null ? new ModConfig() : loaded;
            }

            config.normalize();
            HuntSmpPvpMod.LOGGER.info("Loaded config from {}", FILE);
        } catch (Exception exception) {
            config = new ModConfig();
            config.normalize();
            HuntSmpPvpMod.LOGGER.error(
                    "Failed to load config. Defaults will be used; file: {}", FILE, exception
            );
        }
    }

    public static synchronized void reload() {
        load();
    }

    public static synchronized void save() {
        try {
            Files.createDirectories(FILE.getParent());
            config.normalize();

            try (Writer writer = Files.newBufferedWriter(FILE)) {
                GSON.toJson(config, writer);
            }
        } catch (Exception exception) {
            HuntSmpPvpMod.LOGGER.error("Failed to save config to {}", FILE, exception);
        }
    }
}
