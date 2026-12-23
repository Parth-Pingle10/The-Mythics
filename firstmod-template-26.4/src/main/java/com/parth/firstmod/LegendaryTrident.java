package com.parth.firstmod;

import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.CustomData;

public final class LegendaryTrident {

    private LegendaryTrident() {}

    public static boolean isLegendary(ItemStack stack) {
        if (!stack.is(Items.TRIDENT)) {
            return false;
        }

        CustomData data = stack.get(DataComponents.CUSTOM_DATA);

        if (data == null) {
            return false;
        }

        return data.copyTag()
                .getInt("firstmod_legendary_trident")
                .orElse(0) == 1;
    }
}