package dev.huntsmp.pvp.config;

/**
 * Data-only configuration model.
 *
 * Keep defaults here. Loading, saving and file-system access belong to
 * {@link ConfigManager}, not in this class.
 */
public final class ModConfig {
    // All health values are Minecraft health points (2 points = 1 heart).
    public int healthBonusOneWeapon = 4;
    public int healthBonusTwoWeapons = 8;
    public int healthBonusThreeWeapons = 10;

    public int sculkBlindZoneCooldownSeconds = 50;
    public int sculkBlindZoneRadius = 20;
    public int sculkBlindZoneDurationSeconds = 10;
    public int sculkResonanceCooldownSeconds = 10;
    public int sculkResonanceMaxEnergy = 150;
    public double sculkResonanceEnergyPerHealthPoint = 5.0;
    public double sculkResonanceBaseDamage = 2.0;
    public double sculkResonanceDamagePerEnergy = 0.04;
    public int sculkResonanceChargeDurationTicks = 30;
    public double sculkResonanceZoomFactor = 0.60;
    public int sculkResonanceRange = 24;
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

    /**
     * Clamp values loaded from disk so invalid or hand-edited JSON cannot
     * introduce unreasonable gameplay values.
     */
    public void normalize() {
        healthBonusOneWeapon = clamp(healthBonusOneWeapon, 0, 40);
        healthBonusTwoWeapons = clamp(healthBonusTwoWeapons, 0, 40);
        healthBonusThreeWeapons = clamp(healthBonusThreeWeapons, 0, 40);

        sculkBlindZoneCooldownSeconds = clamp(sculkBlindZoneCooldownSeconds, 0, 3600);
        sculkBlindZoneRadius = clamp(sculkBlindZoneRadius, 1, 64);
        sculkBlindZoneDurationSeconds = clamp(sculkBlindZoneDurationSeconds, 1, 120);
        sculkResonanceCooldownSeconds = clamp(sculkResonanceCooldownSeconds, 0, 3600);
        sculkResonanceMaxEnergy = clamp(sculkResonanceMaxEnergy, 1, 1000);
        sculkResonanceEnergyPerHealthPoint = clamp(sculkResonanceEnergyPerHealthPoint, 0.0, 50.0);
        sculkResonanceBaseDamage = clamp(sculkResonanceBaseDamage, 0.0, 20.0);
        sculkResonanceDamagePerEnergy = clamp(sculkResonanceDamagePerEnergy, 0.0, 1.0);
        sculkResonanceChargeDurationTicks = clamp(sculkResonanceChargeDurationTicks, 5, 100);
        sculkResonanceZoomFactor = clamp(sculkResonanceZoomFactor, 0.35, 1.0);
        sculkResonanceRange = clamp(sculkResonanceRange, 4, 64);
        sculkCallCooldownSeconds = clamp(sculkCallCooldownSeconds, 0, 3600);
        sculkCallMaxRange = clamp(sculkCallMaxRange, 1, 32);

        amethystCorrosionCooldownSeconds = clamp(amethystCorrosionCooldownSeconds, 0, 3600);
        amethystCorrosionDurationSeconds = clamp(amethystCorrosionDurationSeconds, 1, 120);
        amethystCorrosionArmorReductionPercent =
                clamp(amethystCorrosionArmorReductionPercent, 0.0, 100.0);
        amethystHailCooldownSeconds = clamp(amethystHailCooldownSeconds, 0, 3600);
        amethystHailShardCount = clamp(amethystHailShardCount, 1, 100);
        amethystHailShardDamage = clamp(amethystHailShardDamage, 0.0, 20.0);
        amethystRiftCooldownSeconds = clamp(amethystRiftCooldownSeconds, 0, 3600);
        amethystBleedDurationSeconds = clamp(amethystBleedDurationSeconds, 1, 30);
        amethystBleedDamagePerSecond = clamp(amethystBleedDamagePerSecond, 0.0, 20.0);

        maxStackedTntMinecarts = clamp(maxStackedTntMinecarts, 1, 16);
    }

    private static int clamp(int value, int min, int max) {
        return Math.max(min, Math.min(max, value));
    }

    private static double clamp(double value, double min, double max) {
        if (!Double.isFinite(value)) {
            return min;
        }
        return Math.max(min, Math.min(max, value));
    }
}
