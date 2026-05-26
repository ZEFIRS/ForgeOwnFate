package com.bedrocksmaster.forgeownfate.command;

import com.bedrocksmaster.forgeownfate.common.FateConstants;
import com.bedrocksmaster.forgeownfate.integration.ironspells.IronSpellsIntegration;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.logging.LogUtils;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.fml.common.Mod;
import org.slf4j.Logger;

import java.util.Collection;
import java.util.Collections;

/**
 * Registers the {@code /forgefate ironspells_cd_reset [targets]} command.
 *
 * Directly wipes every active spell cooldown on the target players using
 * Iron's Spells'n Spellbooks' own {@code MagicData} / {@code PlayerCooldowns}
 * API — the same path its built-in {@code /spellbooks cooldowns clear} uses.
 *
 * The previous implementation added a huge transient modifier to
 * {@code irons_spellbooks:cooldown_reduction}. That attribute is capped at
 * {@code 1.0} on the mod side and only affects spells cast <em>during</em>
 * the boosted window, not ones already on cooldown, so it never actually
 * "reset" anything. The new implementation clears the cooldown map
 * outright.
 */
@Mod.EventBusSubscriber(modid = FateConstants.MOD_ID)
public final class ForgefateCommands {

    private static final Logger LOGGER = LogUtils.getLogger();

    private ForgefateCommands() {}

    @SubscribeEvent
    public static void onRegisterCommands(RegisterCommandsEvent event) {
        LiteralArgumentBuilder<CommandSourceStack> root = Commands.literal("forgefate")
                .requires(src -> src.hasPermission(2))
                .then(Commands.literal("ironspells_cd_reset")
                        .executes(ctx -> run(ctx.getSource(),
                                Collections.singleton(ctx.getSource().getPlayerOrException())))
                        .then(Commands.argument("targets", EntityArgument.players())
                                .executes(ctx -> run(ctx.getSource(),
                                        EntityArgument.getPlayers(ctx, "targets")))));
        event.getDispatcher().register(root);
    }

    private static int run(CommandSourceStack source, Collection<ServerPlayer> targets) {
        if (!ModList.get().isLoaded(IronSpellsIntegration.MOD_ID)) {
            source.sendFailure(Component.literal(
                    "Iron's Spells'n Spellbooks is not loaded; cannot reset spell cooldowns."));
            return 0;
        }

        int totalCleared = 0;
        int affectedPlayers = 0;
        for (ServerPlayer player : targets) {
            int cleared;
            try {
                cleared = IronSpellsIntegration.clearAllCooldowns(player);
            } catch (Throwable t) {
                LOGGER.error("Failed to clear iron spells cooldowns for {}", player.getScoreboardName(), t);
                source.sendFailure(Component.literal(
                        "Internal error while clearing cooldowns for " + player.getScoreboardName()
                                + ": " + t.getClass().getSimpleName()));
                continue;
            }

            totalCleared += cleared;
            affectedPlayers++;

            String name = player.getScoreboardName();
            source.sendSuccess(
                    () -> Component.literal("ironspells_cd_reset: " + name + " — cleared " + cleared + " spell cooldown(s)"),
                    true);
            LOGGER.info("ForgefateCommands: cleared {} iron spells cooldown(s) for {}", cleared, name);
        }

        int finalTotal = totalCleared;
        int finalPlayers = affectedPlayers;
        if (affectedPlayers > 1) {
            source.sendSuccess(
                    () -> Component.literal("Total: " + finalTotal + " cooldown(s) cleared across " + finalPlayers + " player(s)"),
                    true);
        }
        return totalCleared;
    }
}
