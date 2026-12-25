package com.parth.firstmod.client;

import net.fabricmc.api.ClientModInitializer;

public class DragonCrownClient implements ClientModInitializer {

    @Override
    public void onInitializeClient() {
        // Model layer registration is handled in FirstModClient and rendered via DragonCrownArmorLayerMixin.
    }
}
