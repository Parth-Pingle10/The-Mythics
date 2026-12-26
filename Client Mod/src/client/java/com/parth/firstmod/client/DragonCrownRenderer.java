
package com.parth.firstmod.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;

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
import net.minecraft.client.renderer.entity.state.HumanoidRenderState;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.texture.OverlayTexture;

import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;

import org.joml.Vector3f;

public class DragonCrownRenderer implements ArmorRenderer {

    private static final Identifier TEXTURE =
            Identifier.fromNamespaceAndPath(
                    "firstmod",
                    "textures/entity/equipment/humanoid/technoblade_style_crown_armor.png"
            );

    private static final float TEX_WIDTH = 64.0F;
    private static final float TEX_HEIGHT = 32.0F;
    private static final float PIXEL_TO_WORLD = 1.0F / 16.0F;

    public static final ModelLayerLocation MODEL_LAYER =
            new ModelLayerLocation(
                    Identifier.fromNamespaceAndPath("firstmod", "dragon_crown"),
                    "main"
            );

    // UV regions on technoblade_style_crown_armor.png (64x32), all opaque
    private static final UvRect UV_FRONT_BAND = new UvRect(8, 10, 16, 15);
    private static final UvRect UV_BACK_BAND = new UvRect(24, 10, 32, 15);
    private static final UvRect UV_RIGHT_BAND = new UvRect(0, 10, 8, 15);
    private static final UvRect UV_LEFT_BAND = new UvRect(16, 10, 24, 15);
    private static final UvRect UV_BLUE_GEM = new UvRect(13, 12, 14, 14);
    private static final UvRect UV_RED_GEM = new UvRect(19, 12, 21, 14);
    private static final UvRect UV_GOLD_FACE = new UvRect(9, 1, 15, 7);
    private static final UvRect UV_DARK_GOLD = new UvRect(24, 14, 32, 16);
    private static final UvRect UV_TOP_GOLD = new UvRect(10, 2, 14, 6);

    private record UvRect(float u0, float v0, float u1, float v1) {
        UvRect {
            u0 /= TEX_WIDTH;
            v0 /= TEX_HEIGHT;
            u1 /= TEX_WIDTH;
            v1 /= TEX_HEIGHT;
        }
    }

    public DragonCrownRenderer(ModelPart crown) {
    }

    public static LayerDefinition createLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        root.addOrReplaceChild(
                "crown_band",
                CubeListBuilder.create()
                        .texOffs(0, 0)
                        .addBox(-4.65F, -10.10F, -4.65F, 9.3F, 2.2F, 9.3F),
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
        contextModel.head.translateAndRotate(poseStack);

        collector.submitCustomGeometry(
                poseStack,
                RenderTypes.entityCutout(TEXTURE, false),
                (pose, buffer) -> renderCrownGeometry(pose, buffer, light)
        );

        poseStack.popPose();
    }

    private static void renderCrownGeometry(PoseStack.Pose pose, VertexConsumer buffer, int light) {
        // Seated directly on top of the player's head (+/-4.0, top -8.0)
        float outer = 4.35F;
        float inner = 3.75F;
        float yBottom = -7.85F;
        float yTrimTop = -8.30F;
        float yBandTop = -9.65F;

        // Seated lower gold trim ring
        addTexturedBox(pose, buffer, light, -4.45F, yTrimTop, -4.45F, 4.45F, yBottom, -inner,
                UV_DARK_GOLD, UV_DARK_GOLD, UV_DARK_GOLD, UV_DARK_GOLD, UV_TOP_GOLD, UV_DARK_GOLD);
        addTexturedBox(pose, buffer, light, -4.45F, yTrimTop, inner, 4.45F, yBottom, 4.45F,
                UV_DARK_GOLD, UV_DARK_GOLD, UV_DARK_GOLD, UV_DARK_GOLD, UV_TOP_GOLD, UV_DARK_GOLD);
        addTexturedBox(pose, buffer, light, -4.45F, yTrimTop, -inner, -inner, yBottom, inner,
                UV_DARK_GOLD, UV_DARK_GOLD, UV_DARK_GOLD, UV_DARK_GOLD, UV_TOP_GOLD, UV_DARK_GOLD);
        addTexturedBox(pose, buffer, light, inner, yTrimTop, -inner, 4.45F, yBottom, inner,
                UV_DARK_GOLD, UV_DARK_GOLD, UV_DARK_GOLD, UV_DARK_GOLD, UV_TOP_GOLD, UV_DARK_GOLD);

        // Hollow 4-wall crown band
        addTexturedBox(pose, buffer, light, -outer, yBandTop, -outer, outer, yTrimTop, -inner,
                UV_FRONT_BAND, UV_GOLD_FACE, UV_GOLD_FACE, UV_GOLD_FACE, UV_TOP_GOLD, UV_GOLD_FACE);
        addTexturedBox(pose, buffer, light, -outer, yBandTop, inner, outer, yTrimTop, outer,
                UV_GOLD_FACE, UV_BACK_BAND, UV_GOLD_FACE, UV_GOLD_FACE, UV_TOP_GOLD, UV_GOLD_FACE);
        addTexturedBox(pose, buffer, light, -outer, yBandTop, -inner, -inner, yTrimTop, inner,
                UV_GOLD_FACE, UV_GOLD_FACE, UV_RIGHT_BAND, UV_GOLD_FACE, UV_TOP_GOLD, UV_GOLD_FACE);
        addTexturedBox(pose, buffer, light, inner, yBandTop, -inner, outer, yTrimTop, inner,
                UV_GOLD_FACE, UV_GOLD_FACE, UV_GOLD_FACE, UV_LEFT_BAND, UV_TOP_GOLD, UV_GOLD_FACE);

        // Raised front gold bezel and prominent blue gem
        addUniformBox(pose, buffer, light, -1.25F, -9.95F, -4.58F, 1.25F, -8.05F, -outer, UV_DARK_GOLD, UV_TOP_GOLD);
        addUniformBox(pose, buffer, light, -0.90F, -9.60F, -4.82F, 0.90F, -8.35F, -4.56F, UV_BLUE_GEM, UV_BLUE_GEM);

        // Side and back decorative gems
        addUniformBox(pose, buffer, light, -4.56F, -9.45F, -0.65F, -outer, -8.50F, 0.65F, UV_RED_GEM, UV_RED_GEM);
        addUniformBox(pose, buffer, light, outer, -9.45F, -0.65F, 4.56F, -8.50F, 0.65F, UV_RED_GEM, UV_RED_GEM);
        addUniformBox(pose, buffer, light, -0.65F, -9.45F, outer, 0.65F, -8.50F, 4.56F, UV_RED_GEM, UV_RED_GEM);

        // 4 tall cardinal royal peaks (front, back, right, left)
        addCardinalPeak(pose, buffer, light, -outer, -inner, yBandTop, true);
        addCardinalPeak(pose, buffer, light, inner, outer, yBandTop, true);
        addCardinalPeak(pose, buffer, light, -outer, -inner, yBandTop, false);
        addCardinalPeak(pose, buffer, light, inner, outer, yBandTop, false);

        // 4 medium corner royal peaks (creates 8-peak crown silhouette with valleys)
        addCornerPeak(pose, buffer, light, -outer, -2.75F, -outer, -2.75F, yBandTop, -1.0F, -1.0F);
        addCornerPeak(pose, buffer, light, 2.75F, outer, -outer, -2.75F, yBandTop, 1.0F, -1.0F);
        addCornerPeak(pose, buffer, light, -outer, -2.75F, 2.75F, outer, yBandTop, -1.0F, 1.0F);
        addCornerPeak(pose, buffer, light, 2.75F, outer, 2.75F, outer, yBandTop, 1.0F, 1.0F);
    }

    private static void addCardinalPeak(
            PoseStack.Pose pose,
            VertexConsumer buffer,
            int light,
            float wallMin,
            float wallMax,
            float yBase,
            boolean alongZ
    ) {
        float yTier1 = yBase - 1.50F;
        float yTier2 = yTier1 - 1.40F;
        float yTier3 = yTier2 - 1.10F;
        float yFinial = yTier3 - 0.35F;
        float wallCenter = (wallMin + wallMax) * 0.5F;

        if (alongZ) {
            addUniformBox(pose, buffer, light, -1.40F, yTier1, wallMin, 1.40F, yBase, wallMax, UV_GOLD_FACE, UV_TOP_GOLD);
            addUniformBox(pose, buffer, light, -0.90F, yTier2, wallMin, 0.90F, yTier1, wallMax, UV_GOLD_FACE, UV_TOP_GOLD);
            addUniformBox(pose, buffer, light, -0.45F, yTier3, wallMin, 0.45F, yTier2, wallMax, UV_GOLD_FACE, UV_TOP_GOLD);
            addUniformBox(pose, buffer, light, -0.58F, yFinial, wallCenter - 0.40F, 0.58F, yTier3, wallCenter + 0.40F, UV_DARK_GOLD, UV_TOP_GOLD);
        } else {
            addUniformBox(pose, buffer, light, wallMin, yTier1, -1.40F, wallMax, yBase, 1.40F, UV_GOLD_FACE, UV_TOP_GOLD);
            addUniformBox(pose, buffer, light, wallMin, yTier2, -0.90F, wallMax, yTier1, 0.90F, UV_GOLD_FACE, UV_TOP_GOLD);
            addUniformBox(pose, buffer, light, wallMin, yTier3, -0.45F, wallMax, yTier2, 0.45F, UV_GOLD_FACE, UV_TOP_GOLD);
            addUniformBox(pose, buffer, light, wallCenter - 0.40F, yFinial, -0.58F, wallCenter + 0.40F, yTier3, 0.58F, UV_DARK_GOLD, UV_TOP_GOLD);
        }
    }

    private static void addCornerPeak(
            PoseStack.Pose pose,
            VertexConsumer buffer,
            int light,
            float x0,
            float x1,
            float z0,
            float z1,
            float yBase,
            float signX,
            float signZ
    ) {
        float yMid = yBase - 1.70F;
        float yTop = yMid - 1.20F;
        float yFinial = yTop - 0.30F;
        addUniformBox(pose, buffer, light, x0, yMid, z0, x1, yBase, z1, UV_GOLD_FACE, UV_TOP_GOLD);

        float tx0 = signX < 0 ? x0 : x1 - 0.95F;
        float tx1 = signX < 0 ? x0 + 0.95F : x1;
        float tz0 = signZ < 0 ? z0 : z1 - 0.95F;
        float tz1 = signZ < 0 ? z0 + 0.95F : z1;
        addUniformBox(pose, buffer, light, tx0, yTop, tz0, tx1, yMid, tz1, UV_GOLD_FACE, UV_TOP_GOLD);

        float fx0 = signX < 0 ? x0 - 0.08F : x1 - 1.03F;
        float fx1 = signX < 0 ? x0 + 1.03F : x1 + 0.08F;
        float fz0 = signZ < 0 ? z0 - 0.08F : z1 - 1.03F;
        float fz1 = signZ < 0 ? z0 + 1.03F : z1 + 0.08F;
        addUniformBox(pose, buffer, light, fx0, yFinial, fz0, fx1, yTop, fz1, UV_DARK_GOLD, UV_TOP_GOLD);
    }

    private static void addUniformBox(
            PoseStack.Pose pose,
            VertexConsumer buffer,
            int light,
            float x0,
            float y0,
            float z0,
            float x1,
            float y1,
            float z1,
            UvRect sideUv,
            UvRect capUv
    ) {
        addTexturedBox(pose, buffer, light, x0, y0, z0, x1, y1, z1, sideUv, sideUv, sideUv, sideUv, capUv, capUv);
    }

    private static void addTexturedBox(
            PoseStack.Pose pose,
            VertexConsumer buffer,
            int light,
            float x0,
            float y0,
            float z0,
            float x1,
            float y1,
            float z1,
            UvRect north,
            UvRect south,
            UvRect west,
            UvRect east,
            UvRect up,
            UvRect down
    ) {
        float wx0 = x0 * PIXEL_TO_WORLD;
        float wy0 = y0 * PIXEL_TO_WORLD;
        float wz0 = z0 * PIXEL_TO_WORLD;
        float wx1 = x1 * PIXEL_TO_WORLD;
        float wy1 = y1 * PIXEL_TO_WORLD;
        float wz1 = z1 * PIXEL_TO_WORLD;

        Vector3f pos = new Vector3f();
        Vector3f norm = new Vector3f();

        // -Z (North / Front)
        emitQuad(pose, buffer, light, pos, norm,
                wx0, wy0, wz0, wx0, wy1, wz0, wx1, wy1, wz0, wx1, wy0, wz0,
                north, 0.0F, 0.0F, -1.0F);
        // +Z (South / Back)
        emitQuad(pose, buffer, light, pos, norm,
                wx1, wy0, wz1, wx1, wy1, wz1, wx0, wy1, wz1, wx0, wy0, wz1,
                south, 0.0F, 0.0F, 1.0F);
        // -X (West / Right)
        emitQuad(pose, buffer, light, pos, norm,
                wx0, wy0, wz1, wx0, wy1, wz1, wx0, wy1, wz0, wx0, wy0, wz0,
                west, -1.0F, 0.0F, 0.0F);
        // +X (East / Left)
        emitQuad(pose, buffer, light, pos, norm,
                wx1, wy0, wz0, wx1, wy1, wz0, wx1, wy1, wz1, wx1, wy0, wz1,
                east, 1.0F, 0.0F, 0.0F);
        // -Y (Up / Top)
        emitQuad(pose, buffer, light, pos, norm,
                wx0, wy0, wz1, wx0, wy0, wz0, wx1, wy0, wz0, wx1, wy0, wz1,
                up, 0.0F, -1.0F, 0.0F);
        // +Y (Down / Bottom)
        emitQuad(pose, buffer, light, pos, norm,
                wx0, wy1, wz0, wx0, wy1, wz1, wx1, wy1, wz1, wx1, wy1, wz0,
                down, 0.0F, 1.0F, 0.0F);
    }

    private static void emitQuad(
            PoseStack.Pose pose,
            VertexConsumer buffer,
            int light,
            Vector3f pos,
            Vector3f norm,
            float x0, float y0, float z0,
            float x1, float y1, float z1,
            float x2, float y2, float z2,
            float x3, float y3, float z3,
            UvRect uv,
            float nx, float ny, float nz
    ) {
        pose.transformNormal(nx, ny, nz, norm);
        emitVertex(pose, buffer, light, pos, x0, y0, z0, uv.u0, uv.v0, norm);
        emitVertex(pose, buffer, light, pos, x1, y1, z1, uv.u0, uv.v1, norm);
        emitVertex(pose, buffer, light, pos, x2, y2, z2, uv.u1, uv.v1, norm);
        emitVertex(pose, buffer, light, pos, x3, y3, z3, uv.u1, uv.v0, norm);
    }

    private static void emitVertex(
            PoseStack.Pose pose,
            VertexConsumer buffer,
            int light,
            Vector3f pos,
            float x, float y, float z,
            float u, float v,
            Vector3f norm
    ) {
        pose.pose().transformPosition(x, y, z, pos);
        buffer.addVertex(pos.x, pos.y, pos.z, -1, u, v, OverlayTexture.NO_OVERLAY, light, norm.x, norm.y, norm.z);
    }
}

