package com.bedrocksmaster.forgeownfate.origins.temper;

import com.bedrocksmaster.forgeownfate.origins.OriginsRegistry;
import net.minecraft.resources.ResourceLocation;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

/**
 * Maps base race origins to their tempered (v2) counterparts.
 * The mapping is read-only at runtime; extend by adding entries in the static block.
 */
public final class TemperMapping {

    private static final Map<ResourceLocation, ResourceLocation> UPGRADES;

    static {
        Map<ResourceLocation, ResourceLocation> map = new HashMap<>();
        map.put(OriginsRegistry.RACE_HUMAN,    OriginsRegistry.RACE_HUMAN_V2);
        map.put(OriginsRegistry.RACE_forgeownfate, OriginsRegistry.RACE_forgeownfate_V2);
        map.put(OriginsRegistry.RACE_ILLAGER,  OriginsRegistry.RACE_ILLAGER_V2);
        UPGRADES = Collections.unmodifiableMap(map);
    }

    public static Optional<ResourceLocation> getUpgrade(ResourceLocation baseRace) {
        return Optional.ofNullable(UPGRADES.get(baseRace));
    }

    public static Map<ResourceLocation, ResourceLocation> allUpgrades() {
        return UPGRADES;
    }

    private TemperMapping() {}
}
