
package com.parth.firstmod;

import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.resources.Identifier;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;

public class DragonCrownPowers {

    private DragonCrownPowers() {}

    private static final Identifier CROWN_HEALTH_ID =
            FirstMod.id("dragon_crown_health");

    public static void initialize() {

        ServerTickEvents.END_SERVER_TICK.register(server -> {

            for (Player player : server.getPlayerList().getPlayers()) {

                boolean wearingCrown =
                        player.getItemBySlot(EquipmentSlot.HEAD)
                                .is(ModItems.DRAGON_CROWN);

                // SPEED II AND STRENGTH II
                if (wearingCrown) {

                    player.addEffect(new MobEffectInstance(
                            MobEffects.SPEED,
                            40,
                            1,
                            true,
                            false
                    ));

                    player.addEffect(new MobEffectInstance(
                            MobEffects.STRENGTH,
                            40,
                            1,
                            true,
                            false
                    ));
                }

                // EXTRA 5 HEARTS
                AttributeInstance maxHealth =
                        player.getAttribute(Attributes.MAX_HEALTH);

                if (maxHealth != null) {

                    if (wearingCrown) {

                        if (maxHealth.getModifier(CROWN_HEALTH_ID) == null) {

                            maxHealth.addPermanentModifier(
                                    new AttributeModifier(
                                            CROWN_HEALTH_ID,
                                            20.0,
                                            AttributeModifier.Operation.ADD_VALUE
                                    )
                            );
                        }

                    } else {

                        maxHealth.removeModifier(CROWN_HEALTH_ID);

                    }
                }
            }
        });
    }
}
