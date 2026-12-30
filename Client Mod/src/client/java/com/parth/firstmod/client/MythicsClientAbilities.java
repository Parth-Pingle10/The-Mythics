package com.parth.firstmod.client;

import com.mojang.blaze3d.platform.InputConstants;
import com.parth.firstmod.ModItems;
import com.parth.firstmod.WeaponUltimateNetworking;

import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;

public final class MythicsClientAbilities {

    private MythicsClientAbilities() {}

    private static final long MACE_DOUBLE_TAP_WINDOW_TICKS = 7L;

    private static KeyMapping ultimateKey;

    private static boolean weaponsEnabled = false;
    private static boolean spearArmed = false;

    private static long clientTickCounter = 0L;
    private static long lastSpaceTapTick = -100L;
    private static boolean wasJumpDown = false;
    private static boolean doubleJumpTriggeredThisFlight = false;

    public static void initialize() {
        ultimateKey = KeyMappingHelper.registerKeyMapping(new KeyMapping(
                "key.firstmod.weapon_ultimate",
                InputConstants.KEY_R,
                KeyMapping.Category.GAMEPLAY
        ));

        ClientPlayNetworking.registerGlobalReceiver(
                WeaponUltimateNetworking.SyncMythicsStatePayload.TYPE,
                (payload, context) -> context.client().execute(() -> {
                    weaponsEnabled = payload.weaponsEnabled();
                    spearArmed = payload.spearArmed();
                })
        );

        ClientPlayConnectionEvents.DISCONNECT.register((handler, client) -> resetState());
        ClientTickEvents.END_CLIENT_TICK.register(MythicsClientAbilities::onClientTick);
    }

    public static boolean isSpearArmed() {
        return spearArmed;
    }

    public static void consumeLocalSpearArmed() {
        spearArmed = false;
    }

    private static void resetState() {
        weaponsEnabled = false;
        spearArmed = false;
        lastSpaceTapTick = -100L;
        wasJumpDown = false;
        doubleJumpTriggeredThisFlight = false;
    }

    private static void onClientTick(Minecraft client) {
        clientTickCounter++;
        if (client.player == null || !client.mouseHandler.isMouseGrabbed()) {
            wasJumpDown = false;
            return;
        }

        if (client.player.onGround()) {
            doubleJumpTriggeredThisFlight = false;
        }

        ItemStack held = client.player.getMainHandItem();

        // Keybind (R): Sword, Axe, and Spear arming only (Mace uses double-tap SPACE)
        while (ultimateKey.consumeClick()) {
            if (!ModItems.isLegendarySword(held)
                    && !ModItems.isLegendaryAxe(held)
                    && !ModItems.isLegendarySpear(held)) {
                continue;
            }
            if (ClientPlayNetworking.canSend(WeaponUltimateNetworking.ActivateUltimatePayload.TYPE)) {
                ClientPlayNetworking.send(new WeaponUltimateNetworking.ActivateUltimatePayload());
            }
        }

        // Mace Double-Tap SPACE detection
        boolean jumpDown = client.options.keyJump.isDown();
        if (jumpDown && !wasJumpDown) {
            boolean isDoubleTap = (clientTickCounter - lastSpaceTapTick) <= MACE_DOUBLE_TAP_WINDOW_TICKS;
            lastSpaceTapTick = clientTickCounter;

            if (isDoubleTap
                    && ModItems.isLegendaryMace(held)
                    && !doubleJumpTriggeredThisFlight
                    && !client.player.isInWater()
                    && !client.player.isFallFlying()
                    && !client.player.getAbilities().flying
                    && ClientPlayNetworking.canSend(WeaponUltimateNetworking.MaceDoubleJumpPayload.TYPE)) {
                doubleJumpTriggeredThisFlight = true;
                lastSpaceTapTick = -100L;
                ClientPlayNetworking.send(new WeaponUltimateNetworking.MaceDoubleJumpPayload());
            }
        }
        wasJumpDown = jumpDown;
    }
}
