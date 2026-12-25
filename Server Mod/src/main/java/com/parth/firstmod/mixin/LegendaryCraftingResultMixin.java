
package com.parth.firstmod.mixin;

import com.parth.firstmod.LegendaryRegistry;

import net.minecraft.ChatFormatting;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;

import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(net.minecraft.world.inventory.ResultSlot.class)
public class LegendaryCraftingResultMixin {

    @Shadow
    @Final
    private Player player;

    @Inject(
            method = "onTake",
            at = @At("HEAD")
    )
    private void claimLegendaryItem(
            Player player,
            ItemStack carried,
            CallbackInfo ci
    )
    {
        if (player instanceof ServerPlayer serverPlayer) {
            firstmod$claimLegendary(serverPlayer, carried, true);
        }
    }

    @Inject(
            method = "onQuickCraft(Lnet/minecraft/world/item/ItemStack;I)V",
            at = @At("HEAD")
    )
    private void claimLegendaryItemOnQuickCraft(
            ItemStack stack,
            int count,
            CallbackInfo ci
    ) {
        if (this.player instanceof ServerPlayer serverPlayer) {
            firstmod$claimLegendary(serverPlayer, stack, false);
        }
    }

    @Unique
    private static void firstmod$claimLegendary(
            ServerPlayer serverPlayer,
            ItemStack stack,
            boolean setOwnerOnStack
    ) {
        String legendaryId = LegendaryRegistry.getLegendaryId(stack);

        if (legendaryId.isEmpty()) {
            return;
        }

        LegendaryRegistry registry =
                LegendaryRegistry.get(serverPlayer.level().getServer());

        if (registry.claim(legendaryId, serverPlayer.getUUID())) {
            if (setOwnerOnStack) {
                CustomData.update(
                        DataComponents.CUSTOM_DATA,
                        stack,
                        tag -> tag.putString(
                                "firstmod_owner",
                                serverPlayer.getUUID().toString()
                        )
                );
            }

            Component announcement = Component.empty()
                    .append(Component.literal(serverPlayer.getName().getString()).withStyle(ChatFormatting.GOLD))
                    .append(Component.literal(" has crafted the ").withStyle(ChatFormatting.YELLOW))
                    .append(stack.getHoverName().copy())
                    .append(Component.literal("!").withStyle(ChatFormatting.YELLOW));

            serverPlayer.level()
                    .getServer()
                    .getPlayerList()
                    .broadcastSystemMessage(announcement, false);
        }
    }
}
