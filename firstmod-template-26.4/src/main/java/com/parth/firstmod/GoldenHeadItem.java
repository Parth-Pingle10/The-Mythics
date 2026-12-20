package com.parth.firstmod;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

public class GoldenHeadItem extends Item {

    public GoldenHeadItem(Properties properties) {
        super(properties);
    }

    @Override
    public ItemStack finishUsingItem(ItemStack stack, Level level, LivingEntity entity) {
        ItemStack result = super.finishUsingItem(stack, level, entity);

        if (!level.isClientSide()) {
            // Regeneration II for 10 seconds
            entity.addEffect(new MobEffectInstance(
                    MobEffects.REGENERATION, 200, 1
            ));

            // Absorption I for 2 minutes
            entity.addEffect(new MobEffectInstance(
                    MobEffects.ABSORPTION, 2400, 1
            ));

            // Speed III for 5 seconds
            entity.addEffect(new MobEffectInstance(
                    MobEffects.SPEED, 100, 1
            ));
        }

        return result;
    }
}