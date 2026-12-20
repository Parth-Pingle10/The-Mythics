
package com.parth.firstmod.mixin;

import net.minecraft.core.component.DataComponents;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.decoration.Mannequin;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Mannequin.class)
public abstract class MannequinHeadDropMixin {

    @Inject(method = "die", at = @At("HEAD"))
    private void firstmod$dropMannequinHead(
            DamageSource source,
            CallbackInfo ci
    ) {
        Mannequin mannequin = (Mannequin) (Object) this;

        if (mannequin.level().isClientSide()) return;

        // Only drop a head when killed by a real player.
        if (!(mannequin.getKillCredit() instanceof ServerPlayer)) return;

        ItemStack head = new ItemStack(Items.PLAYER_HEAD);

        // Copy the mannequin's actual skin profile.
        head.set(DataComponents.PROFILE, mannequin.getProfile());

        ItemEntity droppedHead = new ItemEntity(
                mannequin.level(),
                mannequin.getX(),
                mannequin.getY(),
                mannequin.getZ(),
                head
        );

        droppedHead.setDefaultPickUpDelay();
        mannequin.level().addFreshEntity(droppedHead);
    }
}
