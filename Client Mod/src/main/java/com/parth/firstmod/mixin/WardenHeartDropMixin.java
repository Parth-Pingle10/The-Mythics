package com.parth.firstmod.mixin;

import com.parth.firstmod.ModItems;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.monster.warden.Warden;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(LivingEntity.class)
public abstract class WardenHeartDropMixin {

    @Unique
    private boolean firstmod$wardenHeartDropped;

    @Inject(method = "die", at = @At("HEAD"))
    private void firstmod$dropWardenHeart(DamageSource source, CallbackInfo ci) {
        if (!((Object) this instanceof Warden warden)) {
            return;
        }

        if (firstmod$wardenHeartDropped) {
            return;
        }
        firstmod$wardenHeartDropped = true;

        if (!(warden.level() instanceof ServerLevel serverLevel)) {
            return;
        }

        if (!(warden.getKillCredit() instanceof ServerPlayer)) {
            return;
        }

        if (serverLevel.getRandom().nextFloat() < 0.75F) {
            ItemEntity drop = new ItemEntity(
                    serverLevel,
                    warden.getX(),
                    warden.getY(),
                    warden.getZ(),
                    ModItems.createWardenHeart()
            );
            drop.setDefaultPickUpDelay();
            serverLevel.addFreshEntity(drop);
        }
    }
}
