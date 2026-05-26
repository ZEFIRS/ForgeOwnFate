package com.bedrocksmaster.forgeownfate.integration.origins;

import com.mojang.logging.LogUtils;
import net.minecraftforge.fml.ModList;
import org.slf4j.Logger;

/**
 * Checks that the Origins mod is present and provides
 * a single entry-point for any future API calls.
 */
public final class OriginsIntegration {

    private static final Logger LOGGER = LogUtils.getLogger();
    private static final String ORIGINS_MODID = "origins";

    public static boolean isLoaded() {
        return ModList.get().isLoaded(ORIGINS_MODID);
    }

    public static void init() {
        if (isLoaded()) {
            LOGGER.info("Origins detected — forgeownfate addon layers will be active");
        } else {
            LOGGER.warn("Origins is NOT loaded — forgeownfate requires Origins to function");
        }
    }

    private OriginsIntegration() {}
}
