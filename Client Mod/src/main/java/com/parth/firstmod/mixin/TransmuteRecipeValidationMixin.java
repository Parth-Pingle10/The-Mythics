package com.parth.firstmod.mixin;

import com.parth.firstmod.ModItems;

import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.TransmuteRecipe;
import net.minecraft.world.level.Level;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(TransmuteRecipe.class)
public abstract class TransmuteRecipeValidationMixin {

    @Inject(
            method = "matches(Lnet/minecraft/world/item/crafting/CraftingInput;Lnet/minecraft/world/level/Level;)Z",
            at = @At("RETURN"),
            cancellable = true
    )
    private void firstmod$blockSpecialItemsInTransmute(
            CraftingInput input,
            Level level,
            CallbackInfoReturnable<Boolean> cir
    ) {
        if (!cir.getReturnValue()) {
            return;
        }

        for (ItemStack stack : input.items()) {
            if (ModItems.isSpecialItem(stack)) {
                cir.setReturnValue(false);
                return;
            }
        }
    }
}
