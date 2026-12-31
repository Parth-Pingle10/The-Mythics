package com.parth.firstmod.mixin;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LightningBolt;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Entity.class)
public abstract class TridentLightningProtectMixin {

    @Inject(method = "thunderHit", at = @At("HEAD"), cancellable = true)
    private void firstmod$protectTridentOwnerFromOwnLightning(
            ServerLevel level,
            LightningBolt lightning,
            CallbackInfo ci
    ) {
        if (lightning != null
                && lightning.entityTags().contains("firstmod_trident_lightning")
                && lightning.getCause() == (Object) this) {
            ci.cancel();
        }
    }
}
