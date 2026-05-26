package com.bedrocksmaster.forgeownfate.origins.layer;

import com.bedrocksmaster.forgeownfate.origins.OriginsRegistry;
import net.minecraft.resources.ResourceLocation;

/**
 * Typed accessors for the three forgeownfate origin layers.
 * Each layer corresponds to a JSON file in data/forgeownfate/origin_layers/.
 */
public final class FateLayers {

    public static ResourceLocation race() {
        return OriginsRegistry.LAYER_RACE;
    }

    public static ResourceLocation playerClass() {
        return OriginsRegistry.LAYER_CLASS;
    }

    public static ResourceLocation backstory() {
        return OriginsRegistry.LAYER_BACKSTORY;
    }

    private FateLayers() {}
}
