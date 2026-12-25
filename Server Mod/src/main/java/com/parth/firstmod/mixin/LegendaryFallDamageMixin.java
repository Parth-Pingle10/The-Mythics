package com.parth.firstmod.mixin;

import com.parth.firstmod.ModItems;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@Mixin(LivingEntity.class)
public abstract class LegendaryFallDamageMixin {

    @ModifyVariable(
            method = "hurtServer",
            at = @At("HEAD"),
            argsOnly = true
    )
    private float firstmod$reduceLegendaryBootsFallDamage(
            float amount,
            ServerLevel level,
            DamageSource source
    ) {
        if (!((Object) this instanceof ServerPlayer player)) {
            return amount;
        }

        if (amount <= 0.0F || !source.is(DamageTypeTags.IS_FALL)) {
            return amount;
        }

        if (!ModItems.isLegendaryBoots(player.getItemBySlot(EquipmentSlot.FEET))) {
            return amount;
        }

        boolean wearingCrown =
                ModItems.isDragonCrown(player.getItemBySlot(EquipmentSlot.HEAD));

        return wearingCrown ? amount * 0.25F : amount * 0.5F;
    }
}
