package com.parth.firstmod.mixin;

import com.parth.firstmod.LegendaryTrident;

import net.minecraft.network.protocol.game.ClientboundSetEntityMotionPacket;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TridentItem;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.level.Level;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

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
