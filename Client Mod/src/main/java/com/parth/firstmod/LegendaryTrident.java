package com.parth.firstmod;

import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.CustomData;

public final class LegendaryTrident {

    private LegendaryTrident() {}

    public static boolean isLegendary(ItemStack stack) {
        if (stack == null || stack.isEmpty() || !stack.is(Items.TRIDENT)) {
            return false;
        }

        CustomData data = stack.get(DataComponents.CUSTOM_DATA);

        if (data == null) {
            return false;
        }

        var tag = data.copyTag();
        return tag.getInt("firstmod_legendary_trident").orElse(0) == 1
                || "legendary_trident".equals(tag.getStringOr(ModItems.LEGENDARY_ID_TAG, ""));
    }
}
