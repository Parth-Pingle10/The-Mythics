package com.parth.firstmod.mixin;

import com.parth.firstmod.LegendaryRegistry;

import net.minecraft.core.component.DataComponents;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.CraftingMenu;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin({CraftingMenu.class, InventoryMenu.class})
public abstract class LegendaryQuickMoveMixin {

    @Inject(
            method = "quickMoveStack",
            at = @At("HEAD"),
            cancellable = true
    )
    private void handleLegendaryQuickMove(
            Player player,
            int slotIndex,
            CallbackInfoReturnable<ItemStack> cir
    ) {
        if (slotIndex != 0 || !(player instanceof ServerPlayer serverPlayer)) {
            return;
        }

        AbstractContainerMenu menu = (AbstractContainerMenu) (Object) this;
        Slot slot = menu.slots.get(0);

        if (slot == null || !slot.hasItem()) {
            return;
        }

        ItemStack stack = slot.getItem();
        String legendaryId = LegendaryRegistry.getLegendaryId(stack);

        if (legendaryId.isEmpty()) {
            return;
        }

        LegendaryRegistry registry =
                LegendaryRegistry.get(serverPlayer.level().getServer());

        if (registry.isClaimed(legendaryId)) {
            cir.setReturnValue(ItemStack.EMPTY);
            return;
        }

        CustomData.update(
                DataComponents.CUSTOM_DATA,
                stack,
                tag -> tag.putString(
                        "firstmod_owner",
                        serverPlayer.getUUID().toString()
                )
        );
    }
}
