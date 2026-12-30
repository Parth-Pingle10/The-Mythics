package com.parth.firstmod.mixin;

import com.parth.firstmod.ModItems;

import net.minecraft.network.chat.Component;
import net.minecraft.world.item.DiscFragmentItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.function.Consumer;

@Mixin(DiscFragmentItem.class)
public abstract class DiscFragmentTooltipMixin {

    @Inject(method = "appendHoverText", at = @At("HEAD"), cancellable = true)
    private void firstmod$hideWardenHeartDiscSubtitle(
            ItemStack stack,
            Item.TooltipContext context,
            TooltipDisplay tooltipDisplay,
            Consumer<Component> tooltipAdder,
            TooltipFlag flag,
            CallbackInfo ci
    ) {
        if (ModItems.isWardenHeart(stack)) {
            ci.cancel();
        }
    }
}
