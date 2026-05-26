package com.bedrocksmaster.forgeownfate.origins.temper;

import com.mojang.logging.LogUtils;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import org.slf4j.Logger;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Service that manages registered {@link TemperTrigger}s and will
 * eventually orchestrate the race upgrade flow.
 *
 * At this stage the service only stores triggers; the actual
 * origin-swap logic will be added once the Origins Java API
 * integration layer is wired up.
 */
public final class TemperService {

    private static final Logger LOGGER = LogUtils.getLogger();
    private static final List<TemperTrigger> TRIGGERS = new ArrayList<>();

    public static void registerTrigger(TemperTrigger trigger) {
        TRIGGERS.add(trigger);
        LOGGER.debug("Registered temper trigger: {}", trigger.getId());
    }

    public static List<TemperTrigger> getTriggers() {
        return Collections.unmodifiableList(TRIGGERS);
    }

    /**
     * Placeholder — will iterate triggers and call Origins API to swap the race origin.
     * Currently logs intent only.
     */
    public static void evaluate(ServerPlayer player) {
        for (TemperTrigger trigger : TRIGGERS) {
            if (trigger.shouldActivate(player)) {
                ResourceLocation target = trigger.getTargetRace();
                LOGGER.info("Temper trigger {} activated for {}. Target race: {}",
                        trigger.getId(), player.getName().getString(), target);
                // TODO: call Origins API to set player's race-layer origin to target
            }
        }
    }

    private TemperService() {}
}
