package com.bedrocksmaster.forgeownfate.reforge;

import com.mojang.serialization.Codec;
import io.github.edwinmindcraft.apoli.api.configuration.NoConfiguration;
import io.github.edwinmindcraft.apoli.api.power.factory.PowerFactory;

/**
 * Marker power used by {@link ArmorReforgeHandler}.
 *
 * The power has no configuration of its own. Its only job is to exist on the
 * player's power container so the handler can ask apoli "is this power active
 * right now?" via {@link PowerFactory#isActive} — which honours the standard
 * {@code condition} field on the configured power. We piggy-back on that
 * condition check instead of reading resource values manually, because
 * {@code origins:multiple} sub-power resources can't be queried reliably from
 * plain Java.
 */
public class ArmorReforgePower extends PowerFactory<NoConfiguration> {

    public ArmorReforgePower() {
        super(codec());
    }

    private static Codec<NoConfiguration> codec() {
        return NoConfiguration.CODEC;
    }
}
