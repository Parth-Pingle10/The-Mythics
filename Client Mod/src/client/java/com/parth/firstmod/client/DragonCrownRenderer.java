
package com.parth.firstmod.client;

import com.mojang.blaze3d.vertex.PoseStack;

import net.fabricmc.fabric.api.client.rendering.v1.ArmorRenderer;

import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.model.geom.PartPose;

import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.entity.state.HumanoidRenderState;

import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;

public class DragonCrownRenderer implements ArmorRenderer {

    private static final Identifier TEXTURE =
            Identifier.fromNamespaceAndPath(
                    "firstmod",
                    "textures/entity/equipment/humanoid/technoblade_style_crown_armor.png"
            );

    public static final ModelLayerLocation MODEL_LAYER =
            new ModelLayerLocation(
                    Identifier.fromNamespaceAndPath("firstmod", "dragon_crown"),
                    "main"
            );

    private final ModelPart crown;

    public DragonCrownRenderer(ModelPart crown) {
        this.crown = crown;
    }

    public static LayerDefinition createLayer() {

        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();

        // Circular crown band
        root.addOrReplaceChild(
                "crown_band",
                CubeListBuilder.create()
                        .texOffs(0, 0)
                        .addBox(-4.5F, -9.0F, -4.5F, 9.0F, 2.0F, 9.0F),
                PartPose.ZERO
        );

        // Front crown point
        root.addOrReplaceChild(
                "front_point",
                CubeListBuilder.create()
                        .texOffs(0, 12)
                        .addBox(-1.0F, -13.0F, -4.5F, 2.0F, 4.0F, 2.0F),
                PartPose.ZERO
        );

        // Back crown point
        root.addOrReplaceChild(
                "back_point",
                CubeListBuilder.create()
                        .texOffs(8, 12)
                        .addBox(-1.0F, -13.0F, 2.5F, 2.0F, 4.0F, 2.0F),
                PartPose.ZERO
        );

        // Left crown point
        root.addOrReplaceChild(
                "left_point",
                CubeListBuilder.create()
                        .texOffs(16, 12)
                        .addBox(-4.5F, -13.0F, -1.0F, 2.0F, 4.0F, 2.0F),
                PartPose.ZERO
        );

        // Right crown point
        root.addOrReplaceChild(
                "right_point",
                CubeListBuilder.create()
                        .texOffs(24, 12)
                        .addBox(2.5F, -13.0F, -1.0F, 2.0F, 4.0F, 2.0F),
                PartPose.ZERO
        );

        // Front jewel
        root.addOrReplaceChild(
                "front_jewel",
                CubeListBuilder.create()
                        .texOffs(32, 12)
                        .addBox(-1.0F, -10.0F, -5.0F, 2.0F, 2.0F, 1.0F),
                PartPose.ZERO
        );

        return LayerDefinition.create(mesh, 64, 32);
    }

    @Override
    public boolean shouldRenderDefaultHeadItem(
            LivingEntity entity,
            ItemStack stack
    ) {
        return false;
    }

    @Override
    public void render(
            PoseStack poseStack,
            SubmitNodeCollector collector,
            ItemStack stack,
            HumanoidRenderState state,
            EquipmentSlot slot,
            int light,
            HumanoidModel<HumanoidRenderState> contextModel
    ) {

        if (slot != EquipmentSlot.HEAD) {
            return;
        }

        poseStack.pushPose();

        // Position crown relative to player's head
        contextModel.head.translateAndRotate(poseStack);

        // Slightly enlarge the crown
        poseStack.scale(1.0F, 0.75F, 1.0F);

        collector.submitModelPart(
                crown,
                poseStack,
                RenderTypes.entityCutout(TEXTURE, false),
                light,
                0,
                null
        );

        poseStack.popPose();
    }
}

