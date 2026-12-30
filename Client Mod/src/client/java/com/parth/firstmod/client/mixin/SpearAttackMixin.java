package com.parth.firstmod.client.mixin;

import com.parth.firstmod.ModItems;
import com.parth.firstmod.WeaponUltimateNetworking;
import com.parth.firstmod.client.MythicsClientAbilities;

import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Minecraft.class)
public abstract class SpearAttackMixin {

    @Shadow
    public LocalPlayer player;

    @Inject(
            method = "startAttack",
            at = @At("HEAD"),
            cancellable = true
    )
    private void firstmod$triggerArmedSpearDash(CallbackInfoReturnable<Boolean> cir) {
        if (this.player == null) {
            return;
        }
        if (MythicsClientAbilities.isSpearArmed()
                && ModItems.isLegendarySpear(this.player.getMainHandItem())) {
            MythicsClientAbilities.consumeLocalSpearArmed();
            ClientPlayNetworking.send(new WeaponUltimateNetworking.SpearDashAttackPayload());
            cir.setReturnValue(false);
        }
    }
}
