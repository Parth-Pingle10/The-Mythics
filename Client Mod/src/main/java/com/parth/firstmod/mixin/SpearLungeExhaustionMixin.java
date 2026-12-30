package com.parth.firstmod.mixin;

import com.parth.firstmod.LegendaryRegistry;
import com.parth.firstmod.ModItems;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.enchantment.EnchantedItemInUse;
import net.minecraft.world.item.enchantment.effects.ApplyExhaustion;
import net.minecraft.world.phys.Vec3;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(ApplyExhaustion.class)
public abstract class SpearLungeExhaustionMixin {

    @Redirect(
            method = "apply",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/world/entity/player/Player;causeFoodExhaustion(F)V"
            )
    )
    private void firstmod$reduceLegendarySpearLungeExhaustion(
            Player player,
            float exhaustion,
            ServerLevel level,
            int enchantmentLevel,
            EnchantedItemInUse item,
            Entity entity,
            Vec3 origin
    ) {
        if (ModItems.isLegendarySpear(item.itemStack())
                && LegendaryRegistry.get(level.getServer()).areWeaponsEnabled()) {
            player.causeFoodExhaustion(exhaustion * 0.5F);
        } else {
            player.causeFoodExhaustion(exhaustion);
        }
    }
}
