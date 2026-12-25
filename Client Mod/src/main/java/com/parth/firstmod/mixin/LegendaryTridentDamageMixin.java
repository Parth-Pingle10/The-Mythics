
package com.parth.firstmod.mixin;

import com.parth.firstmod.LegendaryTrident;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.damagesource.DamageSource;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

@Mixin(Player.class)
public abstract class LegendaryTridentDamageMixin {

    @ModifyArg(
            method = "attack",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/world/entity/Entity;hurtOrSimulate(Lnet/minecraft/world/damagesource/DamageSource;F)Z"
            ),
            index = 1,
            require = 1
    )
    private float firstmod$addSharpnessDamage(float damage) {

        Player player = (Player) (Object) this;
        ItemStack weapon = player.getWeaponItem();

        if (!LegendaryTrident.isLegendary(weapon)) {
            return damage;
        }

        return damage + 3.0F;
    }
}
