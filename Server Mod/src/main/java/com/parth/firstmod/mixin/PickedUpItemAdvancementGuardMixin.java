package com.parth.firstmod.mixin;

import com.parth.firstmod.ModItems;

import net.minecraft.advancements.triggers.PickedUpItemTrigger;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.ItemStack;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(PickedUpItemTrigger.class)
public abstract class PickedUpItemAdvancementGuardMixin {

    @Inject(method = "trigger", at = @At("HEAD"), cancellable = true)
    private void firstmod$ignoreSpecialItemsInPickupTrigger(
            ServerPlayer player,
            ItemStack stack,
            Entity entity,
            CallbackInfo ci
    ) {
        if (ModItems.isSpecialItem(stack)) {
            ci.cancel();
        }
    }
}
