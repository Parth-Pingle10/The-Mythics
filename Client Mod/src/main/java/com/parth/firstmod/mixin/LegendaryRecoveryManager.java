
package com.parth.firstmod;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;

public final class LegendaryRecoveryManager {

    private LegendaryRecoveryManager() {}

    public static boolean recover(
            MinecraftServer server,
            ItemStack stack
    ) {
        String legendaryId =
                LegendaryRegistry.getLegendaryId(stack);

        if (legendaryId.isEmpty()) {
            return false;
        }

        LegendaryRegistry registry = LegendaryRegistry.get(server);

        if (!registry.hasRecoverySpawn()) {
            FirstMod.LOGGER.error(
                    "Cannot recover {}: no legendary recovery spawn is configured.",
                    legendaryId
            );
            return false;
        }

        Identifier dimension =
                Identifier.tryParse(registry.getRecoveryDimension());

        if (dimension == null) {
            return false;
        }

        ServerLevel level = server.getLevel(
                net.minecraft.resources.ResourceKey.create(
                        net.minecraft.core.registries.Registries.DIMENSION,
                        dimension
                )
        );

        if (level == null) {
            return false;
        }

        ItemEntity entity = new ItemEntity(
                level,
                registry.getRecoveryX(),
                registry.getRecoveryY(),
                registry.getRecoveryZ(),
                stack.copy()
        );

        entity.setDefaultPickUpDelay();

        return level.addFreshEntity(entity);
    }
}
