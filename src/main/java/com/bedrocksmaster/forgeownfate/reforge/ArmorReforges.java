package com.bedrocksmaster.forgeownfate.reforge;

import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;

import java.util.List;

/**
 * Single source of truth for the armor reforge pool.
 *
 * To add a new reforge: append one more entry to {@link #POOL} and add matching
 * translation keys in lang files. To rebalance: change the {@code weight} or
 * {@code DUD_WEIGHT} value. Nothing else needs to change.
 */
public final class ArmorReforges {

    /** Weight of the no-reforge outcome. Kept separate so it's easy to tune. */
    public static final int DUD_WEIGHT = 50;

    public static final List<Reforge> POOL = List.of(
            new Reforge(
                    "sturdy",
                    "reforge.forgeownfate.sturdy.name",
                    "reforge.forgeownfate.sturdy.desc",
                    15,
                    Attributes.ARMOR,
                    1.0,
                    AttributeModifier.Operation.ADDITION
            ),
            new Reforge(
                    "swift",
                    "reforge.forgeownfate.swift.name",
                    "reforge.forgeownfate.swift.desc",
                    10,
                    Attributes.MOVEMENT_SPEED,
                    0.02,
                    AttributeModifier.Operation.MULTIPLY_BASE
            ),
            new Reforge(
                    "hardy",
                    "reforge.forgeownfate.hardy.name",
                    "reforge.forgeownfate.hardy.desc",
                    10,
                    Attributes.MAX_HEALTH,
                    2.0,
                    AttributeModifier.Operation.ADDITION
            )
    );

    public static int totalWeight() {
        int sum = DUD_WEIGHT;
        for (Reforge r : POOL) sum += r.weight();
        return sum;
    }

    private ArmorReforges() {}
}
