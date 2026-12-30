package com.parth.firstmod.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.parth.firstmod.LegendaryTrident;

import net.minecraft.network.protocol.game.ClientboundSetEntityMotionPacket;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TridentItem;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.level.Level;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = TridentItem.class, priority = 900)
public abstract class LegendaryTridentMixin {

    @ModifyExpressionValue(
            method = "use",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/world/entity/player/Player;isInWaterOrRain()Z"
            )
    )
    private boolean firstmod$allowRiptideUseAnywhere(
            boolean original,
            Level level,
            Player player,
            InteractionHand hand
    ) {
        return original || LegendaryTrident.isLegendary(player.getItemInHand(hand));
    }

    @ModifyExpressionValue(
            method = "releaseUsing",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/world/entity/player/Player;isInWaterOrRain()Z"
            )
    )
    private boolean firstmod$allowRiptideReleaseAnywhere(
            boolean original,
            ItemStack stack,
            Level level,
            LivingEntity entity,
            int timeLeft
    ) {
        return original || LegendaryTrident.isLegendary(stack);
    }

    @Inject(
            method = "releaseUsing",
            at = @At("RETURN")
    )
    private void firstmod$syncRiptideVelocityToClient(
            ItemStack stack,
            Level level,
            LivingEntity entity,
            int timeLeft,
            CallbackInfoReturnable<Boolean> cir
    ) {
        if (!cir.getReturnValue()) {
            return;
        }

        if (!(entity instanceof ServerPlayer serverPlayer)) {
            return;
        }

        if (!LegendaryTrident.isLegendary(stack)) {
            return;
        }

        if (serverPlayer.isInWaterOrRain()) {
            return;
        }

        if (EnchantmentHelper.getTridentSpinAttackStrength(stack, serverPlayer) > 0.0F) {
            serverPlayer.connection.send(
                    new ClientboundSetEntityMotionPacket(serverPlayer)
            );
        }
    }
}
