package com.bedrocksmaster.forgeownfate.origins;

import com.bedrocksmaster.forgeownfate.common.FateConstants;
import net.minecraft.resources.ResourceLocation;

/**
 * Central registry of all origin, power and layer identifiers used by forgeownfate.
 * Values correspond to JSON file paths under data/forgeownfate/.
 */
public final class OriginsRegistry {

    // --- Origin Layers ---
    public static final ResourceLocation LAYER_RACE      = FateConstants.id("race");
    public static final ResourceLocation LAYER_CLASS     = FateConstants.id("class");
    public static final ResourceLocation LAYER_BACKSTORY = FateConstants.id("backstory");

    // --- Race Origins ---
    public static final ResourceLocation RACE_HUMAN    = FateConstants.id("human");
    public static final ResourceLocation RACE_forgeownfate = FateConstants.id("forgeownfate");
    public static final ResourceLocation RACE_ILLAGER  = FateConstants.id("illager");

    // --- Tempered Race Origins ---
    public static final ResourceLocation RACE_HUMAN_V2    = FateConstants.id("human_v2");
    public static final ResourceLocation RACE_forgeownfate_V2 = FateConstants.id("forgeownfate_v2");
    public static final ResourceLocation RACE_ILLAGER_V2  = FateConstants.id("illager_v2");

    // --- Class Origins ---
    public static final ResourceLocation CLASS_MAGE        = FateConstants.id("mage");
    public static final ResourceLocation CLASS_CLERIC      = FateConstants.id("cleric");
    public static final ResourceLocation CLASS_NECROMANCER = FateConstants.id("necromancer");

    // --- Backstory Origins ---
    public static final ResourceLocation BACKSTORY_LEADER = FateConstants.id("leader");
    public static final ResourceLocation BACKSTORY_THIEF  = FateConstants.id("thief");
    public static final ResourceLocation BACKSTORY_MANIAC = FateConstants.id("maniac");

    private OriginsRegistry() {}
}
