
package com.parth.firstmod.mixin;

import com.parth.firstmod.FirstMod;
import com.parth.firstmod.LegendaryRecoveryManager;
import com.parth.firstmod.LegendaryRegistry;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ItemEntity.class)
public abstract class LegendaryItemEntityMixin {

    @Shadow
    public abstract ItemStack getItem();

    @Unique
    private boolean firstmod$recovering;

    @Inject(method = "tick", at = @At("HEAD"))
    private void recoverDespawningLegendaryItem(CallbackInfo ci) {
        ItemEntity entity = (ItemEntity) (Object) this;

        if (entity.level().isClientSide() || firstmod$recovering) return;
        if (!(entity.level() instanceof ServerLevel level)) return;
        if (entity.getAge() < 5998) return;

        ItemStack stack = getItem();
        String legendaryId = LegendaryRegistry.getLegendaryId(stack);

        if (legendaryId.isEmpty()) return;

        FirstMod.LOGGER.info(
                "Legendary despawn check: age={}, id={}",
                entity.getAge(),
                legendaryId
        );

        firstmod$recovering = true;

        boolean recovered = LegendaryRecoveryManager.recover(
                level.getServer(),
                stack
        );

        FirstMod.LOGGER.info(
                "Legendary recovery result: {}",
                recovered
        );

        if (recovered) {
            entity.setItem(ItemStack.EMPTY);
            entity.discard();
        } else {
            firstmod$recovering = false;
        }
    }
}
