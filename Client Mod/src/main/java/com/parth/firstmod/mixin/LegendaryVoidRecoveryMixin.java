
package com.parth.firstmod.mixin;

import com.parth.firstmod.LegendaryRecoveryManager;
import com.parth.firstmod.LegendaryRegistry;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Entity.class)
public abstract class LegendaryVoidRecoveryMixin {

    @Unique
    private boolean firstmod$voidRecovering;

    @Inject(method = "onBelowWorld", at = @At("HEAD"), cancellable = true)
    private void firstmod$recoverLegendaryFromVoid(CallbackInfo ci) {

        Entity entity = (Entity) (Object) this;

        // Only handle dropped item entities.
        if (!(entity instanceof ItemEntity itemEntity) || firstmod$voidRecovering || itemEntity.isRemoved()) {
            return;
        }

        // Server side only.
        if (!(entity.level() instanceof ServerLevel level)) {
            return;
        }

        ItemStack stack = itemEntity.getItem();

        String legendaryId =
                LegendaryRegistry.getLegendaryId(stack);

        // Ignore normal items.
        if (legendaryId.isEmpty()) {
            return;
        }

        firstmod$voidRecovering = true;

        boolean recovered = LegendaryRecoveryManager.recover(
                level.getServer(),
                stack.copy()
        );

        if (recovered) {
            itemEntity.setItem(ItemStack.EMPTY);
            ci.cancel();

            itemEntity.discard();
        } else {
            firstmod$voidRecovering = false;
        }
    }
}
