package com.parth.firstmod.client;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.rendering.v1.ArmorRenderer;
import net.fabricmc.fabric.api.client.rendering.v1.ModelLayerRegistry;

import net.minecraft.client.Minecraft;

import com.parth.firstmod.ModItems;

public class DragonCrownClient implements ClientModInitializer {

    @Override
    public void onInitializeClient() {

        ModelLayerRegistry.registerModelLayer(
                DragonCrownRenderer.MODEL_LAYER,
                DragonCrownRenderer::createLayer
        );

        var crown = Minecraft.getInstance()
                .getEntityModels()
                .bakeLayer(DragonCrownRenderer.MODEL_LAYER);

        ArmorRenderer.register(
                new DragonCrownRenderer(crown),
                ModItems.DRAGON_CROWN
        );
    }
}