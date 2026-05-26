package com.bedrocksmaster.forgeownfate;

import com.bedrocksmaster.forgeownfate.acme.AcmeRegistry;
import com.bedrocksmaster.forgeownfate.acme.acmes.Human;
import com.bedrocksmaster.forgeownfate.common.FateConstants;
import com.bedrocksmaster.forgeownfate.fx.network.PhotonFxNetwork;
import com.bedrocksmaster.forgeownfate.integration.origins.OriginsIntegration;
import com.bedrocksmaster.forgeownfate.reforge.ForgeOwnFatePowers;
import com.mojang.logging.LogUtils;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import org.slf4j.Logger;

@Mod(FateConstants.MOD_ID)
public class ForgeOwnFate {

    public static final String MODID = FateConstants.MOD_ID;
    private static final Logger LOGGER = LogUtils.getLogger();

    public ForgeOwnFate( FMLJavaModLoadingContext context ) {
        var modEventBus = context . getModEventBus ();
        modEventBus.addListener(this::commonSetup);
        ForgeOwnFatePowers.register(modEventBus);
        MinecraftForge.EVENT_BUS.register(this);
        ModSounds.SOUNDS.register(modEventBus);
    }

    private void commonSetup(final FMLCommonSetupEvent event) {
        LOGGER.info("forgeownfate common setup — Origins addon initializing");
        OriginsIntegration.init();
        event.enqueueWork(() -> {
            PhotonFxNetwork.register();
            AcmeRegistry.register(new Human());
            // acmeRegistry.register(new ...
        });
    }
}
