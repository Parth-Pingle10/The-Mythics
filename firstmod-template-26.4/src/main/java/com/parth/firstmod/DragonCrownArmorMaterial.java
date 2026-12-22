package com.parth.firstmod;

import java.util.Map;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.item.equipment.ArmorMaterial;
import net.minecraft.world.item.equipment.ArmorType;
import net.minecraft.world.item.equipment.EquipmentAsset;
import net.minecraft.world.item.equipment.EquipmentAssets;
import net.minecraft.sounds.SoundEvents;

public class DragonCrownArmorMaterial {

    public static final ResourceKey<EquipmentAsset> ASSET_KEY =
            ResourceKey.create(
                    EquipmentAssets.ROOT_ID,
                    FirstMod.id("dragon_crown")
            );

    public static final ArmorMaterial INSTANCE = new ArmorMaterial(
            37,
            Map.of(
                    ArmorType.HELMET, 3,
                    ArmorType.CHESTPLATE, 8,
                    ArmorType.LEGGINGS, 6,
                    ArmorType.BOOTS, 3
            ),
            15,
            SoundEvents.ARMOR_EQUIP_NETHERITE,
            3.0F,
            0.1F,
            ItemTags.REPAIRS_NETHERITE_ARMOR,
            ASSET_KEY
    );

    private DragonCrownArmorMaterial() {}
}