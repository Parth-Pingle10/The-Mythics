package com.parth.firstmod.mixin;

import com.mojang.authlib.GameProfile;
import com.mojang.authlib.properties.PropertyMap;
import com.parth.firstmod.ModItems;
import com.parth.firstmod.PlayerTrackerManager;

import net.minecraft.core.component.DataComponents;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.ResolvableProfile;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.List;

@Mixin(ServerPlayer.class)
public abstract class PlayerHeadDropMixin {

    @Unique
    private boolean firstmod$headDropped;

    @Inject(method = "die", at = @At("TAIL"))
    private void dropVictimPlayerHead(
            DamageSource source,
            CallbackInfo ci
    ) {
        ServerPlayer victim = (ServerPlayer) (Object) this;

        if (victim.level().isClientSide() || firstmod$headDropped) {
            return;
        }
        firstmod$headDropped = true;

        LivingEntity killer = victim.getKillCredit();

        // Only drop a head when another player kills this player.
        if (!(killer instanceof ServerPlayer serverKiller) || serverKiller == victim) {
            return;
        }

        PlayerTrackerManager.onPlayerKilled(victim, serverKiller);

        // Deduplicate if another loot table / datapack already dropped a fresh Player Head on this death.
        List<ItemEntity> existingHeads = victim.level().getEntitiesOfClass(
                ItemEntity.class,
                victim.getBoundingBox().inflate(3.0),
                entity -> entity.isAlive()
                        && entity.getAge() <= 1
                        && entity.getItem().is(Items.PLAYER_HEAD)
                        && !ModItems.isGoldenHead(entity.getItem())
        );
        if (!existingHeads.isEmpty()) {
            return;
        }

        GameProfile victimProfile = victim.getGameProfile();
        if (victimProfile == null) {
            return;
        }

        PropertyMap properties = victimProfile.properties() != null
                ? victimProfile.properties()
                : PropertyMap.EMPTY;

        GameProfile copiedProfile = new GameProfile(
                victimProfile.id(),
                victimProfile.name(),
                properties
        );

        ItemStack head = new ItemStack(Items.PLAYER_HEAD);
        head.set(
                DataComponents.PROFILE,
                ResolvableProfile.createResolved(copiedProfile)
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
