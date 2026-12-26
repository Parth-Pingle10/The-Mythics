package com.parth.firstmod.client.mixin;

import com.mojang.blaze3d.platform.NativeImage;

import net.minecraft.client.renderer.texture.SpriteContents;
import net.minecraft.resources.Identifier;
import net.minecraft.util.ARGB;

import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(SpriteContents.class)
public abstract class ItemSpriteCutoutMixin {

    @Shadow
    @Final
    private Identifier name;

    @Shadow
    @Final
    private NativeImage originalImage;

    @Inject(method = "isTransparent", at = @At("RETURN"), cancellable = true)
    private void firstmod$matchCutoutThresholdForItemEdges(int frame, int x, int y, CallbackInfoReturnable<Boolean> cir) {
        if (cir.getReturnValueZ()) {
            return;
        }
        if (!"firstmod".equals(this.name.getNamespace()) || !this.name.getPath().startsWith("item/")) {
            return;
        }
        if (x < 0 || y < 0 || x >= this.originalImage.getWidth() || y >= this.originalImage.getHeight()) {
            return;
        }
        // Cutout item rendering discards pixels with alpha < 128; treating them as transparent
        // prevents ItemModelGenerator from extruding invisible side faces that leave edge gaps.
        if (ARGB.alpha(this.originalImage.getPixel(x, y)) < 128) {
            cir.setReturnValue(true);
        }
    }
}
