
package com.parth.firstmod.mixin;

import com.parth.firstmod.LegendaryRegistry;

import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ServerPlayer.class)
public abstract class LegendaryPlayerRecoveryMixin {

    // Update the owner stored on the physical item.
    private static void updateItemOwner(ItemStack stack, ServerPlayer owner) {
        CustomData.update(
                DataComponents.CUSTOM_DATA,
                stack,
                tag -> tag.putString(
                        "firstmod_owner",
                        owner.getUUID().toString()
                )
        );
    }

    // Handle legendary items when a player dies.
    @Inject(method = "die", at = @At("HEAD"))
    private void handleLegendaryDeath(
            DamageSource source,
            CallbackInfo ci
    ) {
        ServerPlayer victim = (ServerPlayer) (Object) this;

        if (victim.level().isClientSide()) {
            return;
        }

        LegendaryRegistry registry =
                LegendaryRegistry.get(victim.level().getServer());

        // Use Minecraft's credited killer, not simply the last damage source.
        LivingEntity killCredit = victim.getKillCredit();

        ServerPlayer killer =
                killCredit instanceof ServerPlayer serverPlayer
                        && serverPlayer != victim
                        ? serverPlayer
                        : null;

        Inventory inventory = victim.getInventory();

        for (int slot = 0; slot < inventory.getContainerSize(); slot++) {
            ItemStack stack = inventory.getItem(slot);

            String legendaryId =
                    LegendaryRegistry.getLegendaryId(stack);

            if (legendaryId.isEmpty()) {
                continue;
            }

            // Remove the original before transferring or queueing it.
            ItemStack recovered = stack.copy();
            inventory.setItem(slot, ItemStack.EMPTY);

            if (killer != null) {
                // PvP: killer becomes the new owner.
                registry.setOwner(legendaryId, killer.getUUID());
                updateItemOwner(recovered, killer);

                ItemStack remaining = recovered.copy();

                killer.getInventory().add(remaining);

                // Drop any remainder if the killer's inventory is full.
                if (!remaining.isEmpty()) {
                    ItemEntity dropped = new ItemEntity(
                            killer.level(),
                            killer.getX(),
                            killer.getY(),
                            killer.getZ(),
                            remaining
                    );

                    dropped.setDefaultPickUpDelay();
                    killer.level().addFreshEntity(dropped);
                }

                killer.sendSystemMessage(
                        Component.literal(
                                "You claimed the Legendary " +
                                        legendaryId.replace('_', ' ') + "!"
                        )
                );

            } else {
                // Non-PvP: return the item to the victim after respawn.
                registry.setOwner(legendaryId, victim.getUUID());
                registry.addPendingRecovery(victim.getUUID(), recovered);
            }
        }
    }

    // Restore queued legendary items after the player respawns.
    @Inject(method = "restoreFrom", at = @At("TAIL"))
    private void restoreLegendaryItems(
            ServerPlayer oldPlayer,
            boolean alive,
            CallbackInfo ci
    ) {
        ServerPlayer player = (ServerPlayer) (Object) this;

        if (player.level().isClientSide()) {
            return;
        }

        LegendaryRegistry registry =
                LegendaryRegistry.get(player.level().getServer());

        for (ItemStack stack :
                registry.takePendingRecovery(player.getUUID())) {

            ItemStack remaining = stack.copy();

            player.getInventory().add(remaining);

            // Drop any remainder if the player's inventory is full.
            if (!remaining.isEmpty()) {
                ItemEntity dropped = new ItemEntity(
                        player.level(),
                        player.getX(),
                        player.getY(),
                        player.getZ(),
                        remaining
                );

                dropped.setDefaultPickUpDelay();
                player.level().addFreshEntity(dropped);
            }
        }
    }
}
