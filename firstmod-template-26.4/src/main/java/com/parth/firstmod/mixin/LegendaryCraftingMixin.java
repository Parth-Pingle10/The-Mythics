
package com.parth.firstmod.mixin;

import com.parth.firstmod.LegendaryRegistry;

import net.minecraft.ChatFormatting;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ResultSlot;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Slot.class)
public abstract class LegendaryCraftingMixin {

    @Shadow
    public abstract ItemStack getItem();

    @Inject(
            method = "mayPickup",
            at = @At("HEAD"),
            cancellable = true
    )
    private void preventDuplicateCrafting(
            Player player,
            CallbackInfoReturnable<Boolean> cir
    ) {
        if (!((Object) this instanceof ResultSlot)) {
            return;
        }

        if (!(player instanceof ServerPlayer serverPlayer)) {
            return;
        }

        ItemStack stack = getItem();

        String legendaryId =
                LegendaryRegistry.getLegendaryId(stack);

        if (legendaryId.isEmpty()) {
            return;
        }

        LegendaryRegistry registry =
                LegendaryRegistry.get(serverPlayer.level().getServer());

        if (registry.isClaimed(legendaryId)) {

            String itemName = legendaryId
                    .replace("legendary_", "")
                    .replace('_', ' ');

            serverPlayer.sendSystemMessage(
                    net.minecraft.network.chat.Component.literal(
                            "The Legendary " + itemName +
                                    " has already been claimed!"
                    ).withStyle(ChatFormatting.RED)
            );

            cir.setReturnValue(false);
        }
    }
}
