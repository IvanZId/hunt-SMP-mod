package dev.huntsmp.pvp.content.weapon;

/**
 * Stable identities for custom weapon types.
 *
 * Count weapon types, not duplicate item stacks, when calculating the
 * passive maximum-health bonus.
 */
public enum WeaponType {
    SCULK_SWORD("sculk_sword"),
    AMETHYST_DAGGER("amethyst_dagger");

    private final String id;

    WeaponType(String id) {
        this.id = id;
    }

    public String id() {
        return id;
    }
}
