package com.parth.firstmod;

import com.google.gson.JsonParser;
import com.mojang.serialization.JsonOps;

import net.minecraft.world.item.component.ResolvableProfile;

public class GoldenHeadTextures {

    public static final ResolvableProfile PROFILE =
            ResolvableProfile.CODEC.parse(
                    JsonOps.INSTANCE,
                    JsonParser.parseString(
                            "{\"texture\":\"firstmod:entity/golden_head\",\"model\":\"wide\"}"
                    )
            ).getOrThrow();

    private GoldenHeadTextures() {}
}