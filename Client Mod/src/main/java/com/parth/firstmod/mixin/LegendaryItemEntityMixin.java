
package com.parth.firstmod.mixin;

import com.parth.firstmod.FirstMod;
import com.parth.firstmod.LegendaryRecoveryManager;
import com.parth.firstmod.LegendaryRegistry;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ItemEntity.class)
public abstract class LegendaryItemEntityMixin {

    @Shadow
    public abstract ItemStack getItem();

    @Shadow
    protected int health;

    @Unique
    private boolean firstmod$recovering;

    // Existing normal despawn recovery
    @Inject(method = "tick", at = @At("HEAD"))
    private void recoverDespawningLegendaryItem(CallbackInfo ci) {
        ItemEntity entity = (ItemEntity) (Object) this;

        if (entity.level().isClientSide() || firstmod$recovering) return;
        if (!(entity.level() instanceof ServerLevel level)) return;
        if (entity.getAge() < 5998) return;

        ItemStack stack = getItem();

        String legendaryId =
                LegendaryRegistry.getLegendaryId(stack);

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

    // Recover legendary items before lethal damage destroys them
    @Inject(
            method = "hurtServer",
            at = @At("HEAD"),
            cancellable = true,
            require = 1
    )
    private void firstmod$recoverDestroyedLegendary(
            ServerLevel level,
            DamageSource source,
            float damage,
            CallbackInfoReturnable<Boolean> cir
    ) {
        ItemEntity entity = (ItemEntity) (Object) this;

        if (entity.level().isClientSide() || firstmod$recovering) {
            return;
        }

        ItemStack stack = getItem();

        String legendaryId =
                LegendaryRegistry.getLegendaryId(stack);

        if (legendaryId.isEmpty()) {
            return;
        }

        if (!stack.canBeHurtBy(source)) {
            return;
        }

        if (damage < health) {
            return;
        }

        FirstMod.LOGGER.info(
                "Lethal damage detected for legendary: {}",
                legendaryId
        );

        firstmod$recovering = true;

        boolean recovered = LegendaryRecoveryManager.recover(
                level.getServer(),
                stack.copy()
        );

        if (recovered) {
            entity.setItem(ItemStack.EMPTY);
            entity.discard();
            cir.setReturnValue(true);

            FirstMod.LOGGER.info(
                    "Successfully recovered: {}",
                    legendaryId
            );
        } else {
            firstmod$recovering = false;

            FirstMod.LOGGER.error(
                    "Failed to recover: {}",
                    legendaryId
            );
        }
    }
}
