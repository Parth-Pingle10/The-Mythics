package com.parth.firstmod.mixin;

import com.parth.firstmod.ModItems;

import net.minecraft.advancements.triggers.InventoryChangeTrigger;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(InventoryChangeTrigger.class)
public abstract class VanillaAdvancementGuardMixin {

    @Inject(method = "trigger", at = @At("HEAD"), cancellable = true)
    private void firstmod$ignoreSpecialItemsInInventoryTrigger(
            ServerPlayer player,
            Inventory inventory,
            ItemStack stack,
            CallbackInfo ci
    ) {
        if (ModItems.isSpecialItem(stack)) {
            ci.cancel();
        }
    }
}
