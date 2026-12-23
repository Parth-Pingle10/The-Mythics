
package com.parth.firstmod.mixin;

import java.util.Collection;

import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.arguments.item.ItemInput;
import net.minecraft.network.chat.Component;
import net.minecraft.server.commands.GiveCommand;
import net.minecraft.server.level.ServerPlayer;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(GiveCommand.class)
public class BlockModGiveMixin {

    @Inject(
            method = "giveItem",
            at = @At("HEAD"),
            cancellable = true
    )
    private static void firstmod$blockModItems(
            CommandSourceStack source,
            ItemInput item,
            Collection<ServerPlayer> targets,
            int count,
            CallbackInfoReturnable<Integer> cir
    ) {
        var itemKey = item.item().unwrapKey().orElse(null);

        String namespace = itemKey == null
                ? ""
                : itemKey.identifier().getNamespace();


            source.sendSuccess(
                    () -> Component.literal("DEBUG: /give detected namespace: " + namespace),
                    false
            );

            if (namespace.equals("firstmod")) {
                source.sendFailure(
                        Component.literal(
                                "Mod items must be obtained through /legendaryspawn give!"
                        )
                );

                cir.setReturnValue(0);
                return;
            }
        }
    }

