package com.bedrocksmaster.forgeownfate.piglin;

import com.bedrocksmaster.forgeownfate.common.FateConstants;
import com.bedrocksmaster.forgeownfate.reforge.ForgeOwnFatePowers;
import io.github.edwinmindcraft.apoli.api.component.IPowerContainer;
import io.github.edwinmindcraft.apoli.api.configuration.NoConfiguration;
import io.github.edwinmindcraft.apoli.api.power.configuration.ConfiguredPower;
import net.minecraft.core.Holder;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.NeutralMob;
import net.minecraft.world.phys.AABB;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Runtime logic for piglin "screech":
 * when the marker power becomes active, nearby mobs are forced to aggro
 * the player.
 */
@Mod.EventBusSubscriber(modid = FateConstants.MOD_ID)
public final class PiglinScreechHandler {

    private static final double AGGRO_RADIUS = 64.0D;
    private static final Map<UUID, Boolean> LAST_ACTIVE = new ConcurrentHashMap<>();

    private PiglinScreechHandler() {}

    @SubscribeEvent
    public static void onPlayerTick(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;
        if (!(event.player instanceof ServerPlayer player)) return;

        UUID playerId = player.getUUID();
        boolean isActive = hasActiveScreech(player);
        boolean wasActive = LAST_ACTIVE.getOrDefault(playerId, false);

        if (isActive && !wasActive) {
            aggroNearbyMobs(player);
        }

        if (isActive) {
            LAST_ACTIVE.put(playerId, true);
        } else {
            LAST_ACTIVE.remove(playerId);
        }
    }

    @SubscribeEvent
    public static void onPlayerLoggedOut(PlayerEvent.PlayerLoggedOutEvent event) {
        LAST_ACTIVE.remove(event.getEntity().getUUID());
    }

    private static boolean hasActiveScreech(ServerPlayer player) {
        PiglinScreechPower factory = ForgeOwnFatePowers.PIGLIN_SCREECH.get();
        return IPowerContainer.get(player).map(container -> {
            List<Holder<ConfiguredPower<NoConfiguration, PiglinScreechPower>>> powers =
                    container.getPowers(factory, h -> true);
            for (Holder<ConfiguredPower<NoConfiguration, PiglinScreechPower>> holder : powers) {
                ConfiguredPower<NoConfiguration, PiglinScreechPower> power = holder.value();
                if (power.getFactory().isActive(power, player)) return true;
            }
            return false;
        }).orElse(false);
    }

    private static void aggroNearbyMobs(ServerPlayer player) {
        AABB area = player.getBoundingBox().inflate(AGGRO_RADIUS);
        for (Mob mob : player.level().getEntitiesOfClass(Mob.class, area, Mob::isAlive)) {
            mob.setTarget(player);
            mob.setLastHurtByMob(player);

            if (mob instanceof NeutralMob neutral) {
                neutral.setPersistentAngerTarget(player.getUUID());
                neutral.startPersistentAngerTimer();
            }
        }
    }
}
