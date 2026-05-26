package com.bedrocksmaster.forgeownfate.piglin;

import com.mojang.serialization.Codec;
import io.github.edwinmindcraft.apoli.api.configuration.NoConfiguration;
import io.github.edwinmindcraft.apoli.api.power.factory.PowerFactory;

/**
 * Marker power for piglin "powerful dash".
 */
public class PiglinPowerfulDashPower extends PowerFactory<NoConfiguration> {

    public PiglinPowerfulDashPower() {
        super(codec());
    }

    private static Codec<NoConfiguration> codec() {
        return NoConfiguration.CODEC;
    }
}
