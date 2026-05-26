package com.bedrocksmaster.forgeownfate.reforge;

import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;

/**
 * One possible reforge that can be applied to crafted armor.
 *
 * The reforge contributes a single vanilla attribute modifier plus a pair of
 * translatable lore lines (name + description). Using a record keeps the list
 * of available reforges declarative and easy to rebalance in one place
 * (see {@link ArmorReforges#POOL}).
 */
public record Reforge(
        String id,
        String nameKey,
        String descKey,
        int weight,
        Attribute attribute,
        double amount,
        AttributeModifier.Operation operation
) {}
