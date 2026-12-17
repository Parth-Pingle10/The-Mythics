
package com.parth.firstmod.mixin;

import com.parth.firstmod.LegendaryRegistry;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(net.minecraft.world.inventory.ResultSlot.class)
public class LegendaryCraftingResultMixin {

    @Inject(
            method = "onTake",
            at = @At("HEAD")
    )
    private void claimLegendaryItem(
            Player player,
            ItemStack carried,
            CallbackInfo ci
    ) {
        if (!(player instanceof ServerPlayer serverPlayer)) {
            return;
        }

        String legendaryId =
                LegendaryRegistry.getLegendaryId(carried);

        if (legendaryId.isEmpty()) {
            return;
        }

        LegendaryRegistry registry =
                LegendaryRegistry.get(serverPlayer.level().getServer());

        if (registry.claim(legendaryId)) {
            String itemName = legendaryId
                    .replace("legendary_", "")
                    .replace('_', ' ');

            serverPlayer.sendSystemMessage(
                    Component.literal(
                            "You have forged the Legendary " +
                                    itemName + "!"
                    ).withStyle(ChatFormatting.GREEN)
            );
        }
    }
}
