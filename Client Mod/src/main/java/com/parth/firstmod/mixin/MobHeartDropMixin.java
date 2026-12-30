package com.parth.firstmod.mixin;

import com.parth.firstmod.ModItems;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.monster.Ravager;
import net.minecraft.world.entity.monster.breeze.Breeze;
import net.minecraft.world.item.ItemStack;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(LivingEntity.class)
public abstract class MobHeartDropMixin {

    @Unique
    private boolean firstmod$mobHeartDropped;

    @Inject(method = "die", at = @At("HEAD"))
    private void firstmod$dropMobHeart(DamageSource source, CallbackInfo ci) {
        if (firstmod$mobHeartDropped) {
            return;
        }

        LivingEntity self = (LivingEntity) (Object) this;
        boolean isRavager = self instanceof Ravager;
        boolean isBreeze = self instanceof Breeze;

        if (!isRavager && !isBreeze) {
            return;
        }

        firstmod$mobHeartDropped = true;

        if (!(self.level() instanceof ServerLevel serverLevel)) {
            return;
        }

        // Only drop when killed by a player (prevents environmental/mob-farm drops without player credit)
        if (!(self.getKillCredit() instanceof ServerPlayer)) {
            return;
        }

        float chance = isRavager ? 0.15F : 0.20F;
        if (serverLevel.getRandom().nextFloat() < chance) {
            ItemStack heart = isRavager
                    ? ModItems.createRavagerHeart()
                    : ModItems.createGaleHeart();
            ItemEntity drop = new ItemEntity(
                    serverLevel,
                    self.getX(),
                    self.getY(),
                    self.getZ(),
                    heart
            );
            drop.setDefaultPickUpDelay();
            serverLevel.addFreshEntity(drop);
        }
    }
}
