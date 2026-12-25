package com.parth.firstmod;

import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.minecraft.core.Holder;
import net.minecraft.resources.Identifier;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class DragonCrownPowers {

    private DragonCrownPowers() {}

    private static final Identifier CROWN_HEALTH_ID =
            FirstMod.id("dragon_crown_health");

    private static final int EFFECT_DURATION_TICKS = 40;
    private static final int REFRESH_THRESHOLD_TICKS = 20;

    private static final Map<UUID, Integer> GRANTED_STRENGTH = new HashMap<>();
    private static final Map<UUID, Integer> GRANTED_SPEED = new HashMap<>();

    public static void initialize() {

        ServerPlayConnectionEvents.DISCONNECT.register((handler, server) -> {
            UUID uuid = handler.getPlayer().getUUID();
            GRANTED_STRENGTH.remove(uuid);
            GRANTED_SPEED.remove(uuid);
        });

        ServerTickEvents.END_SERVER_TICK.register(server -> {

            for (Player player : server.getPlayerList().getPlayers()) {

                boolean wearingCrown =
                        ModItems.isDragonCrown(
                                player.getItemBySlot(EquipmentSlot.HEAD)
                        );
                boolean wearingChestplate =
                        ModItems.isLegendaryChestplate(
                                player.getItemBySlot(EquipmentSlot.CHEST)
                        );
                boolean wearingLeggings =
                        ModItems.isLegendaryLeggings(
                                player.getItemBySlot(EquipmentSlot.LEGS)
                        );

                // Strength: Chestplate -> I (0), Crown + Chestplate -> II (1), Crown alone -> none (-1)
                int desiredStrength = wearingChestplate ? (wearingCrown ? 1 : 0) : -1;
                syncArmorEffect(player, MobEffects.STRENGTH, desiredStrength, GRANTED_STRENGTH);

                // Speed: Leggings -> I (0), Crown + Leggings -> II (1), Crown alone -> none (-1)
                int desiredSpeed = wearingLeggings ? (wearingCrown ? 1 : 0) : -1;
                syncArmorEffect(player, MobEffects.SPEED, desiredSpeed, GRANTED_SPEED);

                // Dragon Crown independent health bonus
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
                        if (maxHealth.removeModifier(CROWN_HEALTH_ID)) {
                            if (player.getHealth() > player.getMaxHealth()) {
                                player.setHealth(player.getMaxHealth());
                            }
                        }
                    }
                }
            }
        });
    }

    private static void syncArmorEffect(
            Player player,
            Holder<MobEffect> effect,
            int desiredAmplifier,
            Map<UUID, Integer> grantedMap
    ) {
        UUID uuid = player.getUUID();
        Integer previouslyGranted = grantedMap.get(uuid);
        MobEffectInstance existing = player.getEffect(effect);

        if (desiredAmplifier < 0) {
            if (previouslyGranted != null) {
                if (existing != null
                        && existing.getAmplifier() == previouslyGranted
                        && existing.getDuration() <= EFFECT_DURATION_TICKS) {
                    player.removeEffect(effect);
                }
                grantedMap.remove(uuid);
            }
            return;
        }

        if (existing == null) {
            player.addEffect(new MobEffectInstance(
                    effect,
                    EFFECT_DURATION_TICKS,
                    desiredAmplifier,
                    true,
                    false
            ));
            grantedMap.put(uuid, desiredAmplifier);
            return;
        }

        int existingAmp = existing.getAmplifier();

        if (existingAmp > desiredAmplifier) {
            // Downgrade only if the stronger effect was granted by our own armour combo.
            if (previouslyGranted != null
                    && existingAmp == previouslyGranted
                    && existing.getDuration() <= EFFECT_DURATION_TICKS) {
                player.removeEffect(effect);
                player.addEffect(new MobEffectInstance(
                        effect,
                        EFFECT_DURATION_TICKS,
                        desiredAmplifier,
                        true,
                        false
                ));
                grantedMap.put(uuid, desiredAmplifier);
            } else {
                grantedMap.remove(uuid);
            }
            return;
        }

        if (existingAmp < desiredAmplifier) {
            player.removeEffect(effect);
            player.addEffect(new MobEffectInstance(
                    effect,
                    EFFECT_DURATION_TICKS,
                    desiredAmplifier,
                    true,
                    false
            ));
            grantedMap.put(uuid, desiredAmplifier);
            return;
        }

        // Same amplifier: refresh only our own ambient effect when low on duration.
        if (previouslyGranted != null && previouslyGranted == desiredAmplifier) {
            if (existing.getDuration() <= REFRESH_THRESHOLD_TICKS) {
                player.addEffect(new MobEffectInstance(
                        effect,
                        EFFECT_DURATION_TICKS,
                        desiredAmplifier,
                        true,
                        false
                ));
            }
        }
    }
}
