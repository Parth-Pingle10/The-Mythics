package com.parth.firstmod.mixin;

import com.parth.firstmod.ModItems;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Item.class)
public abstract class CustomHeartNameMixin {

    @Inject(method = "getName", at = @At("HEAD"), cancellable = true)
    private void firstmod$overrideCustomHeartNames(
            ItemStack stack,
            CallbackInfoReturnable<Component> cir
    ) {
        if (ModItems.isWardenHeart(stack)) {
            cir.setReturnValue(
                    Component.literal("Warden's Heart")
                            .withStyle(style -> style.withColor(ChatFormatting.DARK_PURPLE).withItalic(false))
            );
        } else if (ModItems.isRavagerHeart(stack)) {
            cir.setReturnValue(
                    Component.literal("Ravager's Heart")
                            .withStyle(style -> style.withColor(ChatFormatting.DARK_RED).withItalic(false))
            );
        } else if (ModItems.isGaleHeart(stack)) {
            cir.setReturnValue(
                    Component.literal("Gale's Heart")
                            .withStyle(style -> style.withColor(ChatFormatting.AQUA).withItalic(false))
            );
        } else if (ModItems.isPlayerTracker(stack)) {
            cir.setReturnValue(
                    Component.literal("Player Tracker")
                            .withStyle(style -> style.withColor(ChatFormatting.GOLD).withItalic(false))
            );
        } else if (ModItems.isGoldenHead(stack)) {
            cir.setReturnValue(
                    Component.literal("Golden Head")
                            .withStyle(style -> style.withColor(ChatFormatting.GOLD).withItalic(false))
            );
        } else if (ModItems.isWeaponCore(stack)) {
            cir.setReturnValue(
                    Component.literal("Weapon Core")
                            .withStyle(style -> style.withColor(ChatFormatting.RED).withItalic(false))
            );
        } else if (ModItems.isArmorCore(stack)) {
            cir.setReturnValue(
                    Component.literal("Armor Core")
                            .withStyle(style -> style.withColor(ChatFormatting.AQUA).withItalic(false))
            );
        } else if (ModItems.isDensityCore(stack)) {
            cir.setReturnValue(
                    Component.literal("Density Core")
                            .withStyle(style -> style.withColor(ChatFormatting.LIGHT_PURPLE).withItalic(false))
            );
        } else if (ModItems.isBreachCore(stack)) {
            cir.setReturnValue(
                    Component.literal("Breach Core")
                            .withStyle(style -> style.withColor(ChatFormatting.DARK_AQUA).withItalic(false))
            );
        } else if (ModItems.isGodCore(stack)) {
            cir.setReturnValue(
                    Component.literal("God Core")
                            .withStyle(style -> style.withColor(ChatFormatting.GOLD).withItalic(false))
            );
        } else if (ModItems.isLegendaryCore(stack)) {
            cir.setReturnValue(
                    Component.literal("Legendary Core")
                            .withStyle(style -> style.withColor(ChatFormatting.GOLD).withItalic(false))
            );
        } else if (ModItems.isBreezeCore(stack)) {
            cir.setReturnValue(
                    Component.literal("Breeze Core")
                            .withStyle(style -> style.withColor(ChatFormatting.AQUA).withItalic(false))
            );
        }
    }
}
