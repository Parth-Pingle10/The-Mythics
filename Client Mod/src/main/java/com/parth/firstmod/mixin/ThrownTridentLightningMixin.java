package com.parth.firstmod.mixin;

import com.parth.firstmod.LegendaryTrident;
import com.parth.firstmod.WeaponAbilitiesManager;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.arrow.ThrownTrident;
import net.minecraft.world.phys.EntityHitResult;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ThrownTrident.class)
public abstract class ThrownTridentLightningMixin {

    @Shadow
    private boolean dealtDamage;

    @Inject(method = "onHitEntity", at = @At("RETURN"))
    private void firstmod$triggerThrownTridentLightning(EntityHitResult result, CallbackInfo ci) {
        if (!this.dealtDamage) {
            return;
        }
        ThrownTrident self = (ThrownTrident) (Object) this;
        if (!(self.level() instanceof ServerLevel serverLevel)) {
            return;
        }
        if (!(self.getOwner() instanceof ServerPlayer owner)) {
            return;
        }
        if (!LegendaryTrident.isLegendary(self.getWeaponItem())) {
            return;
        }
        if (result.getEntity() instanceof LivingEntity target && target != owner && !target.isRemoved()) {
            WeaponAbilitiesManager.onTridentProjectileHit(owner, target, serverLevel);
        }
    }
}
