package com.parth.firstmod.client.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import com.parth.firstmod.ModItems;
import com.parth.firstmod.client.DragonCrownRenderer;

import net.minecraft.client.Minecraft;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.HumanoidArmorLayer;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.entity.state.HumanoidRenderState;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(HumanoidArmorLayer.class)
public abstract class DragonCrownArmorLayerMixin<
        S extends HumanoidRenderState,
        M extends HumanoidModel<S>,
        A extends HumanoidModel<S>
> extends RenderLayer<S, M> {

    @Unique
    private DragonCrownRenderer firstmod$crownRenderer;

    protected DragonCrownArmorLayerMixin(RenderLayerParent<S, M> renderer) {
        super(renderer);
    }

    @SuppressWarnings("unchecked")
    @Inject(
            method = "renderArmorPiece",
            at = @At("HEAD"),
            cancellable = true
    )
    private void firstmod$renderDragonCrown(
            PoseStack poseStack,
            SubmitNodeCollector collector,
            ItemStack stack,
            EquipmentSlot slot,
            int light,
            S state,
            CallbackInfo ci
    ) {
        if (slot != EquipmentSlot.HEAD || !ModItems.isDragonCrown(stack)) {
            return;
        }

        if (firstmod$crownRenderer == null) {
            var crownPart = Minecraft.getInstance()
                    .getEntityModels()
                    .bakeLayer(DragonCrownRenderer.MODEL_LAYER);
            firstmod$crownRenderer = new DragonCrownRenderer(crownPart);
        }

        firstmod$crownRenderer.render(
                poseStack,
                collector,
                stack,
                state,
                slot,
                light,
                (HumanoidModel<HumanoidRenderState>) (Object) this.getParentModel()
        );
        ci.cancel();
    }
}
