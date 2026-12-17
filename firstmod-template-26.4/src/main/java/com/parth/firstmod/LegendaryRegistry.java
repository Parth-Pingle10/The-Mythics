
package com.parth.firstmod;

import com.mojang.serialization.Codec;

import net.minecraft.core.component.DataComponents;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.level.saveddata.SavedDataType;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class LegendaryRegistry extends SavedData {

    // Converts the registry into data that Minecraft can save.
    private static final Codec<LegendaryRegistry> CODEC =
            Codec.STRING.listOf().xmap(
                    LegendaryRegistry::fromList,
                    registry -> List.copyOf(registry.claimedIds)
            );

    // Persistent world data identifier.
    private static final SavedDataType<LegendaryRegistry> TYPE =
            new SavedDataType<>(
                    FirstMod.id("legendary_registry"),
                    LegendaryRegistry::new,
                    CODEC,
                    null
            );

    // Stores all legendary IDs that have already been claimed.
    private final Set<String> claimedIds = new HashSet<>();

    public LegendaryRegistry() {
    }

    // Reconstructs the registry when Minecraft loads saved data.
    private static LegendaryRegistry fromList(List<String> ids) {
        LegendaryRegistry registry = new LegendaryRegistry();
        registry.claimedIds.addAll(ids);
        return registry;
    }

    // Gets the persistent registry from the Overworld.
    public static LegendaryRegistry get(MinecraftServer server) {
        return server.overworld()
                .getDataStorage()
                .computeIfAbsent(TYPE);
    }

    // Checks whether a legendary item has already been claimed.
    public boolean isClaimed(String legendaryId) {
        return claimedIds.contains(legendaryId);
    }

    // Permanently claims a legendary item.
    public boolean claim(String legendaryId) {

        if (claimedIds.contains(legendaryId)) {
            return false;
        }

        claimedIds.add(legendaryId);
        setDirty();

        return true;
    }

    // Reads the legendary ID from an item's custom data.
    public static String getLegendaryId(ItemStack stack) {

        CustomData customData = stack.get(DataComponents.CUSTOM_DATA);

        if (customData == null) {
            return "";
        }

        return customData.copyTag()
                .getStringOr("firstmod_legendary_id", "");
    }
}
