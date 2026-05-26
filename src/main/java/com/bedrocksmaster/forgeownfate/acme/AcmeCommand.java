package com.bedrocksmaster.forgeownfate.acme;

import com.mojang.brigadier.arguments.StringArgumentType;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(bus = Mod.EventBusSubscriber.Bus.FORGE)
public class AcmeCommand {

    @SubscribeEvent
    public static void onRegisterCommands(RegisterCommandsEvent event) {
        event.getDispatcher().register(
                Commands.literal("acme")
                        .requires(cs -> cs.hasPermission(2))

                        .then(Commands.literal("add")
                                .then(Commands.argument("type", StringArgumentType.word())
                                        .suggests((ctx, builder) -> {
                                            AcmeRegistry.ids().forEach(builder::suggest);
                                            return builder.buildFuture();
                                        })

                                        // /acme add <type>
                                        .executes(ctx -> {
                                            ServerPlayer player =
                                                    ctx.getSource().getPlayerOrException();
                                            String type =
                                                    StringArgumentType.getString(ctx, "type");

                                            Acme acme =
                                                    AcmeRegistry.get(type);
                                            if (acme == null) {
                                                ctx.getSource().sendFailure(
                                                        Component.literal("Unknown acme: " + type)
                                                );
                                                return 0;
                                            }

                                            AcmeHandler.start(player, acme);
                                            return 1;
                                        })

                                        // /acme add <type> <player>
                                        .then(Commands.argument("target", EntityArgument.player())
                                                .executes(ctx -> {
                                                    String type =
                                                            StringArgumentType.getString(ctx, "type");
                                                    ServerPlayer player =
                                                            EntityArgument.getPlayer(ctx, "target");

                                                    Acme acme =
                                                            AcmeRegistry.get(type);
                                                    if (acme == null) {
                                                        ctx.getSource().sendFailure(
                                                                Component.literal("Unknown acme: " + type)
                                                        );
                                                        return 0;
                                                    }

                                                    AcmeHandler.start(player, acme);
                                                    return 1;
                                                })
                                        )
                                )
                        )

                        // /acme clear ...
                        .then(Commands.literal("clear")

                                // /acme clear
                                .executes(ctx -> {
                                    ServerPlayer player =
                                            ctx.getSource().getPlayerOrException();
                                    AcmeHandler.clear(player);
                                    return 1;
                                })

                                // /acme clear <player>
                                .then(Commands.argument("target", EntityArgument.player())
                                        .executes(ctx -> {
                                            ServerPlayer player =
                                                    EntityArgument.getPlayer(ctx, "target");
                                            AcmeHandler.clear(player);
                                            return 1;
                                        })
                                )
                        )
        );
    }
}

