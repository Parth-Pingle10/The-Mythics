package com.parth.firstmod.mixin;

import com.parth.firstmod.ModItems;

import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.context.UseOnContext;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(BlockItem.class)
public abstract class GoldenHeadBlockPlaceMixin {

    @Inject(
            method = "useOn",
            at = @At("HEAD"),
            cancellable = true
    )
    private void firstmod$preventPlacingGoldenHead(
            UseOnContext context,
            CallbackInfoReturnable<InteractionResult> cir
    ) {
        if (ModItems.isGoldenHead(context.getItemInHand())) {
            cir.setReturnValue(InteractionResult.PASS);
        }
    }
}
