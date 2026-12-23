
package com.parth.firstmod.mixin;

import com.parth.firstmod.LegendaryTrident;

import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.TridentItem;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(TridentItem.class)
public abstract class LegendaryTridentMixin {

    @Redirect(
            method = {"use", "releaseUsing"},
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/world/entity/player/Player;isInWaterOrRain()Z"
            ),
            require = 1
    )
    private boolean firstmod$allowRiptideAnywhere(Player player) {

        if (LegendaryTrident.isLegendary(player.getMainHandItem())
                || LegendaryTrident.isLegendary(player.getOffhandItem())) {
            return true;
        }

        return player.isInWaterOrRain();
    }
}
