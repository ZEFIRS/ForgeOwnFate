package com.bedrocksmaster.forgeownfate.piglin;

import com.mojang.serialization.Codec;
import io.github.edwinmindcraft.apoli.api.configuration.NoConfiguration;
import io.github.edwinmindcraft.apoli.api.power.factory.PowerFactory;

/**
 * Marker power for piglin "screech".
 *
 * The power itself holds no config and no behaviour. Runtime behaviour is
 * implemented in {@link PiglinScreechHandler}: whenever this power becomes
 * active (driven by its JSON condition), nearby mobs are forced to target the
 * player.
 */
public class PiglinScreechPower extends PowerFactory<NoConfiguration> {

    public PiglinScreechPower() {
        super(codec());
    }

    private static Codec<NoConfiguration> codec() {
        return NoConfiguration.CODEC;
    }
}
