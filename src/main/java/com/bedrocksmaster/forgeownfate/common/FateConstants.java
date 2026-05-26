package com.bedrocksmaster.forgeownfate.common;

import net.minecraft.resources.ResourceLocation;

public final class FateConstants {

    public static final String MOD_ID = "forgeownfate";

    public static ResourceLocation id(String path) {
        return new ResourceLocation(MOD_ID, path);
    }

    private FateConstants() {}
}
