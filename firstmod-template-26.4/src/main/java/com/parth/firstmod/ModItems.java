
package com.parth.firstmod;

import java.util.function.Function;

import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.equipment.ArmorType;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.food.FoodProperties;

public class ModItems {

    private ModItems() {}

    private static ResourceKey<Item> createKey(String name) {
        return ResourceKey.create(
                Registries.ITEM,
                FirstMod.id(name)
        );
    }

    private static Item register(
            String name,
            Function<Item.Properties, Item> factory,
            Item.Properties properties
    ) {
        ResourceKey<Item> key = createKey(name);

        Item item = factory.apply(properties.setId(key));

        return Registry.register(
                BuiltInRegistries.ITEM,
                key,
                item
        );
    }

    public static final Item LEGENDARY_CORE = register(
            "legendary_core",
            Item::new,
            new Item.Properties()
    );

    public static final Item WEAPON_CORE = register(
            "weapon_core",
            Item::new,
            new Item.Properties()
    );

    public static final Item ARMOR_CORE = register(
            "armor_core",
            Item::new,
            new Item.Properties()
    );

    public static final Item DENSITY_CORE = register(
            "density_core",
            Item::new,
            new Item.Properties()
    );

    public static final Item BREACH_CORE = register(
            "breach_core",
            Item::new,
            new Item.Properties()
    );

    public static final Item GOD_CORE = register(
            "god_core",
            Item::new,
            new Item.Properties()
    );

    public static final Item GOLDEN_HEAD = register(
            "golden_head",
            GoldenHeadItem::new,
            new Item.Properties()
                    .stacksTo(64)
                    .food(new FoodProperties(4, 9.6f, true))
                    .component(
                            DataComponents.PROFILE,
                            GoldenHeadTextures.PROFILE
                    )
    );

    public static final Item DRAGON_CROWN = register(
            "dragon_crown",
            Item::new,
            new Item.Properties()
                    .stacksTo(1)
                    .humanoidArmor(
                            DragonCrownArmorMaterial.INSTANCE,
                            ArmorType.HELMET
                    )
                    .durability(
                            ArmorType.HELMET.getDurability(37)
                    )
    );

    public static final Item LEGENDARY_TRIDENT = register(
            "legendary_trident",
            Item::new,
            new Item.Properties()
                    .stacksTo(1)
    );

    public static void initialize() {
        FirstMod.LOGGER.info("Registering Legendary Equipment items!");
    }
}
