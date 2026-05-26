package com.bedrocksmaster.forgeownfate.progression;

import com.bedrocksmaster.forgeownfate.common.FateConstants;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.scores.Objective;
import net.minecraft.world.scores.Score;
import net.minecraft.world.scores.Scoreboard;
import net.minecraft.world.scores.criteria.ObjectiveCriteria;
import net.minecraftforge.event.entity.player.AdvancementEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * Tracks how many advancements each player has completed and derives the
 * Human {@code resolve} resource cap from it.
 * <p>
 * Two scoreboard objectives are maintained per player:
 * <ul>
 *     <li>{@code forgeownfate.adv_count} — total number of earned advancements.</li>
 *     <li>{@code forgeownfate.resolve_max} — derived cap used by the
 *     {@code resolve_regen} datapack function: {@code min(15, adv_count / 20 + 1)}.</li>
 * </ul>
 * The cap is recalculated whenever a player earns a new advancement and on login,
 * so the datapack function only reads {@code forgeownfate.resolve_max} and does
 * not perform any arithmetic itself.
 */
@Mod.EventBusSubscriber(modid = FateConstants.MOD_ID)
public final class AdvancementTracker {

    public static final String OBJECTIVE_ID = "forgeownfate.adv_count";
    public static final String RESOLVE_MAX_ID = "forgeownfate.resolve_max";

    private static final int ADVANCEMENTS_PER_RESOLVE = 20;
    private static final int RESOLVE_CAP = 15;
    private static final int RESOLVE_BASE = 1;

    private AdvancementTracker() {}

    @SubscribeEvent
    public static void onAdvancementEarn(AdvancementEvent.AdvancementEarnEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) {
            return;
        }
        if (event.getAdvancement() == null || event.getAdvancement().getDisplay() == null) {
            return;
        }

        Scoreboard scoreboard = player.getScoreboard();
        Objective advObjective = getOrCreateObjective(scoreboard, OBJECTIVE_ID, "ForgeOwnFate Advancements");
        Score advScore = scoreboard.getOrCreatePlayerScore(player.getScoreboardName(), advObjective);
        advScore.increment();

        updateResolveMax(player, advScore.getScore());
    }

    @SubscribeEvent
    public static void onPlayerLoggedIn(PlayerEvent.PlayerLoggedInEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) {
            return;
        }

        Scoreboard scoreboard = player.getScoreboard();
        Objective advObjective = getOrCreateObjective(scoreboard, OBJECTIVE_ID, "ForgeOwnFate Advancements");
        Score advScore = scoreboard.getOrCreatePlayerScore(player.getScoreboardName(), advObjective);

        updateResolveMax(player, advScore.getScore());
    }

    private static void updateResolveMax(ServerPlayer player, int advCount) {
        Scoreboard scoreboard = player.getScoreboard();
        Objective maxObjective = getOrCreateObjective(scoreboard, RESOLVE_MAX_ID, "ForgeOwnFate Resolve Max");
        Score maxScore = scoreboard.getOrCreatePlayerScore(player.getScoreboardName(), maxObjective);

        int safeCount = Math.max(0, advCount);
        int max = Math.min(RESOLVE_CAP, safeCount / ADVANCEMENTS_PER_RESOLVE + RESOLVE_BASE);
        maxScore.setScore(max);
    }

    private static Objective getOrCreateObjective(Scoreboard scoreboard, String id, String displayName) {
        Objective objective = scoreboard.getObjective(id);
        if (objective == null) {
            objective = scoreboard.addObjective(
                    id,
                    ObjectiveCriteria.DUMMY,
                    Component.literal(displayName),
                    ObjectiveCriteria.RenderType.INTEGER
            );
        }
        return objective;
    }
}
