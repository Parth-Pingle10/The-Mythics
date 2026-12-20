
package com.parth.firstmod.mixin;

import net.minecraft.core.component.DataComponents;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.ResolvableProfile;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ServerPlayer.class)
public abstract class PlayerHeadDropMixin {

    @Inject(method = "die", at = @At("HEAD"))
    private void dropVictimPlayerHead(
            net.minecraft.world.damagesource.DamageSource source,
            CallbackInfo ci
    ) {
        ServerPlayer victim = (ServerPlayer) (Object) this;

        if (victim.level().isClientSide()) {
            return;
        }

        LivingEntity killer = victim.getKillCredit();

        // Only drop a head when another player kills this player.
        if (!(killer instanceof ServerPlayer) || killer == victim) {
            return;
        }

        ItemStack head = new ItemStack(Items.PLAYER_HEAD);

        // Preserve the victim's actual Minecraft skin.
        head.set(
                DataComponents.PROFILE,
                ResolvableProfile.createResolved(victim.getGameProfile())
        );

        ItemEntity droppedHead = new ItemEntity(
                victim.level(),
                victim.getX(),
                victim.getY(),
                victim.getZ(),
                head
        );

        droppedHead.setDefaultPickUpDelay();
        victim.level().addFreshEntity(droppedHead);
    }
}
