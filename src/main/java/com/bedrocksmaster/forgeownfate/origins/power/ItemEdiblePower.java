package com.bedrocksmaster.forgeownfate.origins.power;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.github.edwinmindcraft.apoli.api.IDynamicFeatureConfiguration;
import io.github.edwinmindcraft.apoli.api.power.configuration.ConfiguredEntityAction;
import io.github.edwinmindcraft.apoli.api.power.factory.PowerFactory;
import net.minecraft.core.Holder;
import net.minecraft.resources.ResourceLocation;

/**
 * Generic custom power that marks an item id as edible and stores an
 * entity_action payload to execute after consumption.
 */
public class ItemEdiblePower extends PowerFactory<ItemEdiblePower.Configuration> {

    public record Configuration(
            ResourceLocation item,
            Holder<ConfiguredEntityAction<?, ?>> entityAction
    ) implements IDynamicFeatureConfiguration {}

    public ItemEdiblePower() {
        super(codec());
    }

    private static Codec<Configuration> codec() {
        return RecordCodecBuilder.create(instance -> instance.group(
                ResourceLocation.CODEC.fieldOf("item").forGetter(Configuration::item),
                ConfiguredEntityAction.HOLDER.fieldOf("entity_action").forGetter(Configuration::entityAction)
        ).apply(instance, Configuration::new));
    }
}
