
package com.parth.firstmod.mixin;

import com.parth.firstmod.LegendaryTrident;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(Player.class)
public abstract class LegendaryTridentWaterCritMixin {

    @Redirect(
            method = "attack",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/world/entity/player/Player;canCriticalAttack(Lnet/minecraft/world/entity/Entity;)Z"
            ),
            require = 1
    )
    private boolean firstmod$forceCriticalAgainstWetTargets(
            Player player,
            Entity target
    ) {

        ItemStack weapon = player.getWeaponItem();

        if (LegendaryTrident.isLegendary(weapon)
                && target instanceof LivingEntity
                && target.isInWaterOrRain()) {

            return true;
        }

        // Preserve vanilla critical-hit conditions for all other attacks.
        return player.fallDistance > 0.0
                && !player.onGround()
                && !player.onClimbable()
                && !player.isInWater()
                && !player.isMobilityRestricted()
                && !player.isPassenger()
                && target instanceof LivingEntity
                && !player.isSprinting();
    }
}
