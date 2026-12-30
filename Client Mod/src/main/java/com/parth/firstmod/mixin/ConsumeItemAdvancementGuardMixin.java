package com.parth.firstmod.mixin;

import com.parth.firstmod.ModItems;

import net.minecraft.advancements.triggers.ConsumeItemTrigger;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ConsumeItemTrigger.class)
public abstract class ConsumeItemAdvancementGuardMixin {

    @Inject(method = "trigger", at = @At("HEAD"), cancellable = true)
    private void firstmod$ignoreSpecialItemsInConsumeTrigger(
            ServerPlayer player,
            ItemStack stack,
            CallbackInfo ci
    ) {
        if (ModItems.isSpecialItem(stack)) {
            ci.cancel();
        }
    }
}
