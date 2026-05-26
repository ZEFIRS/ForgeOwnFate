package com.bedrocksmaster.forgeownfate.reforge;

import com.bedrocksmaster.forgeownfate.common.FateConstants;
import com.bedrocksmaster.forgeownfate.origins.power.ItemEdiblePower;
import com.bedrocksmaster.forgeownfate.piglin.PiglinPowerfulDashPower;
import com.bedrocksmaster.forgeownfate.piglin.PiglinScreechPower;
import io.github.edwinmindcraft.apoli.api.power.factory.PowerFactory;
import io.github.edwinmindcraft.apoli.api.registry.ApoliRegistries;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.RegistryObject;

/**
 * Registry for forgeownfate's custom apoli {@link PowerFactory} types.
 * Hooked into the mod's event bus from {@code ForgeOwnFate}.
 */
public final class ForgeOwnFatePowers {

    private static final DeferredRegister<PowerFactory<?>> POWER_FACTORIES =
            DeferredRegister.create(ApoliRegistries.POWER_FACTORY_KEY, FateConstants.MOD_ID);

    public static final RegistryObject<ArmorReforgePower> ARMOR_REFORGE =
            POWER_FACTORIES.register("armor_reforge", ArmorReforgePower::new);
    public static final RegistryObject<PiglinScreechPower> PIGLIN_SCREECH =
            POWER_FACTORIES.register("piglin_screech", PiglinScreechPower::new);
    public static final RegistryObject<PiglinPowerfulDashPower> PIGLIN_POWERFUL_DASH =
            POWER_FACTORIES.register("piglin_powerful_dash", PiglinPowerfulDashPower::new);
    public static final RegistryObject<ItemEdiblePower> ITEM_EDIBLE =
            POWER_FACTORIES.register("item_edible", ItemEdiblePower::new);

    private ForgeOwnFatePowers() {}

    public static void register(IEventBus modEventBus) {
        POWER_FACTORIES.register(modEventBus);
    }
}
