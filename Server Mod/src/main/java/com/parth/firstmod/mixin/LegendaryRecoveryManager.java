
package com.parth.firstmod;

import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.ChatFormatting;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;

import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;

public final class LegendaryRecoveryManager {

    private LegendaryRecoveryManager() {}

    private static final Map<String, ItemStack> PENDING_SPAWN_RECOVERY = new HashMap<>();
    private static final Map<String, Long> LAST_RECOVERED_TICK = new HashMap<>();
    private static long lastRetryTick = -1L;

    public static void initialize() {
        ServerLifecycleEvents.SERVER_STOPPED.register(server -> {
            PENDING_SPAWN_RECOVERY.clear();
            LAST_RECOVERED_TICK.clear();
            lastRetryTick = -1L;
        });

        ServerTickEvents.END_SERVER_TICK.register(LegendaryRecoveryManager::tick);
    }

    private static void tick(MinecraftServer server) {
        if (PENDING_SPAWN_RECOVERY.isEmpty()) {
            return;
        }
        long now = server.getTickCount();
        if (lastRetryTick >= 0 && now - lastRetryTick < 20L) {
            return;
        }
        lastRetryTick = now;

        LegendaryRegistry registry = LegendaryRegistry.get(server);
        if (!registry.hasRecoverySpawn()) {
            return;
        }

        Iterator<Map.Entry<String, ItemStack>> iter = PENDING_SPAWN_RECOVERY.entrySet().iterator();
        while (iter.hasNext()) {
            Map.Entry<String, ItemStack> entry = iter.next();
            if (trySpawnAtRecovery(server, registry, entry.getKey(), entry.getValue())) {
                iter.remove();
            }
        }
    }

    public static boolean recover(
            MinecraftServer server,
            ItemStack stack
    ) {
        if (server == null || stack == null || stack.isEmpty()) {
            return false;
        }

        String legendaryId = LegendaryRegistry.getLegendaryId(stack);
        if (legendaryId.isEmpty()) {
            return false;
        }

        long now = server.getTickCount();
        Long lastTick = LAST_RECOVERED_TICK.get(legendaryId);
        if (lastTick != null && lastTick == now) {
            return true;
        }
        if (PENDING_SPAWN_RECOVERY.containsKey(legendaryId)) {
            return true;
        }

        LegendaryRegistry registry = LegendaryRegistry.get(server);
        if (!trySpawnAtRecovery(server, registry, legendaryId, stack)) {
            FirstMod.LOGGER.warn(
                    "Queuing {} for spawn recovery because recovery spawn is temporarily unavailable.",
                    legendaryId
            );
            PENDING_SPAWN_RECOVERY.putIfAbsent(legendaryId, stack.copy());
            return true;
        }

        return true;
    }

    private static boolean trySpawnAtRecovery(
            MinecraftServer server,
            LegendaryRegistry registry,
            String legendaryId,
            ItemStack stack
    ) {
        if (!registry.hasRecoverySpawn()) {
            return false;
        }

        Identifier dimension = Identifier.tryParse(registry.getRecoveryDimension());
        if (dimension == null) {
            return false;
        }

        ServerLevel level = server.getLevel(
                ResourceKey.create(Registries.DIMENSION, dimension)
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

        if (!level.addFreshEntity(entity)) {
            return false;
        }

        LAST_RECOVERED_TICK.put(legendaryId, (long) server.getTickCount());
        broadcastDestructionRecovery(server, stack);
        return true;
    }

    private static void broadcastDestructionRecovery(MinecraftServer server, ItemStack stack) {
        Component announcement = Component.empty()
                .append(Component.literal("[The Mythics] ").withStyle(ChatFormatting.GOLD, ChatFormatting.BOLD))
                .append(stack.getHoverName().copy())
                .append(Component.literal(" has been destroyed! It has been sent back to spawn for recovery.")
                        .withStyle(ChatFormatting.YELLOW));
        server.getPlayerList().broadcastSystemMessage(announcement, false);
    }
}
