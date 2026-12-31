package com.parth.firstmod.mixin;

import com.parth.firstmod.LegendaryRegistry;
import com.parth.firstmod.ModItems;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.Container;
import net.minecraft.world.inventory.ResultContainer;
import net.minecraft.world.inventory.SmithingMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;

import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(SmithingMenu.class)
public abstract class SmithingUpgradeMixin {

    @Shadow
    @Final
    private Level level;

    @Inject(
            method = "createResult",
            at = @At("HEAD"),
            cancellable = true
    )
    private void firstmod$guardSmithingUpgrades(CallbackInfo ci) {
        SmithingMenu self = (SmithingMenu) (Object) this;
        Container input = ((ItemCombinerMenuAccessor) self).firstmod$getInputSlots();
        ResultContainer result = ((ItemCombinerMenuAccessor) self).firstmod$getResultSlots();

        ItemStack template = input.getItem(SmithingMenu.TEMPLATE_SLOT);
        ItemStack base = input.getItem(SmithingMenu.BASE_SLOT);
        ItemStack addition = input.getItem(SmithingMenu.ADDITIONAL_SLOT);

        if (ModItems.isSpecialItem(template)
                || ModItems.isSpecialItem(base)
                || ModItems.isSpecialItem(addition)) {
            result.setItem(0, ItemStack.EMPTY);
            ci.cancel();
            return;
        }

        if (this.level instanceof ServerLevel serverLevel
                && !LegendaryRegistry.get(serverLevel.getServer()).isVanillaUpgradeEnabled()
                && template.is(Items.NETHERITE_UPGRADE_SMITHING_TEMPLATE)) {
            result.setItem(0, ItemStack.EMPTY);
            ci.cancel();
        }
    }
}
