package dev.huntsmp.pvp.gameplay.health;

import dev.huntsmp.pvp.config.ModConfig;
import dev.huntsmp.pvp.content.weapon.WeaponType;

import java.util.Collection;
import java.util.EnumSet;
import java.util.Set;

/**
 * Pure gameplay rule for the passive maximum-health bonus.
 * Returns health points, not hearts (2 health points = 1 heart).
 */
public final class WeaponHealthBonus {
    private WeaponHealthBonus() {
    }

    public static int calculateHealthPoints(Collection<WeaponType> weaponTypes, ModConfig config) {
        if (weaponTypes == null || weaponTypes.isEmpty()) {
            return 0;
        }

        Set<WeaponType> uniqueTypes = EnumSet.noneOf(WeaponType.class);
        uniqueTypes.addAll(weaponTypes);

        return switch (uniqueTypes.size()) {
            case 0 -> 0;
            case 1 -> Math.max(0, config.healthBonusOneWeapon);
            case 2 -> Math.max(0, config.healthBonusTwoWeapons);
            default -> Math.max(0, config.healthBonusThreeWeapons);
        };
    }
}
