
package com.parth.firstmod.client;

import com.parth.firstmod.ModItems;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.rendering.v1.ArmorRenderer;
import net.fabricmc.fabric.api.client.rendering.v1.ModelLayerRegistry;

import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.resources.Identifier;

public class FirstModClient implements ClientModInitializer {

	public static final ModelLayerLocation CROWN_LAYER =
			new ModelLayerLocation(
					Identifier.fromNamespaceAndPath(
							"firstmod",
							"dragon_crown"
					),
					"main"
			);

	@Override
	public void onInitializeClient() {

		ModelLayerRegistry.registerModelLayer(
				CROWN_LAYER,
				DragonCrownRenderer::createLayer
		);

		ArmorRenderer.register(
				context -> new DragonCrownRenderer(
						context.bakeLayer(CROWN_LAYER)
				),
				ModItems.DRAGON_CROWN
		);
	}
}
