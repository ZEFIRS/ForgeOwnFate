package com.bedrocksmaster.forgeownfate.origins.temper;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;

/**
 * Extension point for temper (race evolution) triggers.
 * Implementations will define the condition under which a player's race
 * is upgraded to its tempered variant via {@link TemperMapping}.
 *
 * No gameplay logic is implemented at this stage — this interface exists
 * solely to establish the contract for future trigger implementations.
 */
public interface TemperTrigger {

    ResourceLocation getId();

    boolean shouldActivate(ServerPlayer player);

    ResourceLocation getBaseRace();

    default ResourceLocation getTargetRace() {
        return TemperMapping.getUpgrade(getBaseRace()).orElseThrow(
                () -> new IllegalStateException("No temper upgrade registered for " + getBaseRace())
        );
    }
}
