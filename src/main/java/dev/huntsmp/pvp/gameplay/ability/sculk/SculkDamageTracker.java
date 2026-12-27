package dev.huntsmp.pvp.gameplay.ability.sculk;

import dev.huntsmp.pvp.config.ConfigManager;
import dev.huntsmp.pvp.content.weapon.ModItems;
import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.item.ItemStack;

import java.util.Locale;
import java.util.Map;
import java.util.UUID;
import java.util.WeakHashMap;

/**
 * Tracks the health value immediately before and after a player-versus-player
 * hit. Fabric's AFTER_DAMAGE amount is still pre-armor, so the real health
 * difference is measured directly from the victim before and after the hit.
 *
 * Charge is awarded to the damaged player, provided they carry the Sculk Sword
 * in their main inventory or offhand.
 */
public final class SculkDamageTracker {
    private record PendingHit(float healthBefore, UUID attackerId) {
    }

    private static final Map<ServerPlayer, PendingHit> PENDING_HITS = new WeakHashMap<>();

    private SculkDamageTracker() {
    }

    public static void initialize() {
        ServerLivingEntityEvents.ALLOW_DAMAGE.register(SculkDamageTracker::beforeDamage);
        ServerLivingEntityEvents.AFTER_DAMAGE.register(SculkDamageTracker::afterDamage);

        ServerLivingEntityEvents.AFTER_DEATH.register((entity, source) -> {
            if (entity instanceof ServerPlayer player) {
                PENDING_HITS.remove(player);
                ResonanceEnergyManager.clear(player.getUUID());
            }
        });

        ServerLifecycleEvents.SERVER_STOPPED.register(server -> {
            PENDING_HITS.clear();
            ResonanceEnergyManager.clearAll();
        });
    }

    private static boolean beforeDamage(
            net.minecraft.world.entity.LivingEntity entity,
            DamageSource source,
            float amount
    ) {
        if (!(entity instanceof ServerPlayer victim)) {
            return true;
        }

        // Every new hit replaces any stale snapshot, including non-PvP damage.
        PENDING_HITS.remove(victim);

        if (!(source.getEntity() instanceof ServerPlayer attacker)
                || attacker == victim
                || !hasSculkSword(victim)) {
            return true;
        }

        PENDING_HITS.put(victim, new PendingHit(victim.getHealth(), attacker.getUUID()));
        return true;
    }

    private static void afterDamage(
            net.minecraft.world.entity.LivingEntity entity,
            DamageSource source,
            float baseDamageTaken,
            float damageTaken,
            boolean blocked
    ) {
        if (!(entity instanceof ServerPlayer victim)) {
            return;
        }

        PendingHit pending = PENDING_HITS.remove(victim);
        if (pending == null || blocked) {
            return;
        }

        if (!(source.getEntity() instanceof ServerPlayer attacker)
                || !pending.attackerId().equals(attacker.getUUID())) {
            return;
        }

        // Compare actual health. Armor, shields and absorption therefore do not
        // award energy when they prevent a decrease to the health bar.
        double actualHealthLost = Math.max(0.0, pending.healthBefore() - victim.getHealth());
        if (actualHealthLost <= 0.0) {
            return;
        }

        var config = ConfigManager.get();
        double energyGained = actualHealthLost * config.sculkResonanceEnergyPerHealthPoint;
        double currentEnergy = ResonanceEnergyManager.add(
                victim.getUUID(),
                energyGained,
                config.sculkResonanceMaxEnergy
        );

        String displayedEnergy = String.format(Locale.ROOT, "%.0f", currentEnergy);
        victim.displayClientMessage(
                Component.translatable(
                        "message.hunt_smp_pvp.ability.sound_resonance.energy",
                        displayedEnergy,
                        config.sculkResonanceMaxEnergy
                ),
                true
        );
    }

    private static boolean hasSculkSword(ServerPlayer player) {
        for (ItemStack stack : player.getInventory().getNonEquipmentItems()) {
            if (stack.is(ModItems.SCULK_SWORD)) {
                return true;
            }
        }

        return player.getOffhandItem().is(ModItems.SCULK_SWORD);
    }
}
