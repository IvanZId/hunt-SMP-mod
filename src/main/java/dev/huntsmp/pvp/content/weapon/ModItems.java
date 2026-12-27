package dev.huntsmp.pvp.content.weapon;

import dev.huntsmp.pvp.HuntSmpPvpMod;
import net.fabricmc.fabric.api.itemgroup.v1.ItemGroupEvents;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.ToolMaterial;

import java.util.function.Function;

/**
 * Owns item identity and registration only.
 * Ability behavior is implemented in gameplay packages.
 */
public final class ModItems {
    public static final Item SCULK_SWORD = register(
            "sculk_sword",
            Item::new,
            new Item.Properties()
                    .sword(ToolMaterial.NETHERITE, 3.0F, -2.4F)
                    .stacksTo(1)
                    .rarity(Rarity.EPIC)
                    .modelId(Identifier.fromNamespaceAndPath(HuntSmpPvpMod.MOD_ID, "sculk_sword"))
    );

    public static final Item AMETHYST_DAGGER = register(
            "amethyst_dagger",
            Item::new,
            new Item.Properties()
                    .stacksTo(1)
                    .rarity(Rarity.EPIC)
                    .modelId(Identifier.fromNamespaceAndPath(HuntSmpPvpMod.MOD_ID, "amethyst_dagger"))
    );

    private ModItems() {
    }

    private static <T extends Item> T register(
            String path,
            Function<Item.Properties, T> factory,
            Item.Properties properties
    ) {
        Identifier id = Identifier.fromNamespaceAndPath(HuntSmpPvpMod.MOD_ID, path);
        ResourceKey<Item> itemKey = ResourceKey.create(Registries.ITEM, id);
        T item = factory.apply(properties.setId(itemKey));
        return Registry.register(BuiltInRegistries.ITEM, itemKey, item);
    }

    public static void initialize() {
        ItemGroupEvents.modifyEntriesEvent(CreativeModeTabs.COMBAT).register(entries -> {
            entries.accept(SCULK_SWORD);
            entries.accept(AMETHYST_DAGGER);
        });

        HuntSmpPvpMod.LOGGER.info("Registered custom PvP weapons with explicit item model IDs");
    }
}
