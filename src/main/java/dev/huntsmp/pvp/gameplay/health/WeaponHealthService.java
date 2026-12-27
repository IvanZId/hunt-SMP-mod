package dev.huntsmp.pvp.gameplay.health;

import dev.huntsmp.pvp.config.ConfigManager;
import dev.huntsmp.pvp.content.weapon.ModItems;
import dev.huntsmp.pvp.content.weapon.WeaponType;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.core.Holder;
import net.minecraft.resources.Identifier;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.ItemStack;

import java.util.EnumSet;
import java.util.Set;

/**
 * Server-authoritative adapter that applies exactly one transient MAX_HEALTH
 * modifier. The same modifier ID is updated rather than stacked.
 *
 * The scan runs once per server tick. The small inventory scan is deliberate:
 * it reacts immediately to picking up, moving, dropping or transferring a weapon.
 */
public final class WeaponHealthService {
    private static final Identifier MODIFIER_ID =
            Identifier.fromNamespaceAndPath("hunt_smp_pvp", "passive_weapon_health");

    private WeaponHealthService() {
    }

    public static void initialize() {
        ServerTickEvents.END_SERVER_TICK.register(WeaponHealthService::tick);
    }

    private static void tick(MinecraftServer server) {
        for (ServerPlayer player : server.getPlayerList().getPlayers()) {
            updatePlayer(player);
        }
    }

    private static void updatePlayer(ServerPlayer player) {
        Set<WeaponType> weaponTypes = EnumSet.noneOf(WeaponType.class);

        // Includes the hotbar and the 27 main inventory slots.
        for (ItemStack stack : player.getInventory().getNonEquipmentItems()) {
            collectWeaponType(stack, weaponTypes);
        }

        // Offhand is stored separately from the main inventory in this version.
        collectWeaponType(player.getOffhandItem(), weaponTypes);

        int bonusHealthPoints = WeaponHealthBonus.calculateHealthPoints(
                weaponTypes,
                ConfigManager.get()
        );

        AttributeInstance maxHealth = player.getAttribute(Attributes.MAX_HEALTH);
        if (maxHealth == null) {
            return;
        }

        if (bonusHealthPoints <= 0) {
            if (maxHealth.hasModifier(MODIFIER_ID)) {
                maxHealth.removeModifier(MODIFIER_ID);
            }
        } else {
            AttributeModifier current = maxHealth.getModifier(MODIFIER_ID);
            if (current == null
                    || current.operation() != AttributeModifier.Operation.ADD_VALUE
                    || Double.compare(current.amount(), bonusHealthPoints) != 0) {
                maxHealth.addOrUpdateTransientModifier(new AttributeModifier(
                        MODIFIER_ID,
                        bonusHealthPoints,
                        AttributeModifier.Operation.ADD_VALUE
                ));
            }
        }

        // Removing the bonus must not leave the player's current health above
        // their newly reduced maximum health. Gaining a bonus does not heal them.
        float newMaximum = (float) maxHealth.getValue();
        if (player.getHealth() > newMaximum) {
            player.setHealth(newMaximum);
        }
    }

    private static void collectWeaponType(ItemStack stack, Set<WeaponType> found) {
        if (stack.isEmpty()) {
            return;
        }

        if (stack.is(ModItems.SCULK_SWORD)) {
            found.add(WeaponType.SCULK_SWORD);
        } else if (stack.is(ModItems.AMETHYST_DAGGER)) {
            found.add(WeaponType.AMETHYST_DAGGER);
        }
    }
}
