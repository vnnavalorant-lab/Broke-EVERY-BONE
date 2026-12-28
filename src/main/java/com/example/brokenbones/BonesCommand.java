package com.example.brokenbones;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;

import java.util.Collection;
import java.util.List;
import java.util.function.Consumer;

public class BonesCommand {

    public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
        LiteralArgumentBuilder<CommandSourceStack> multiplier = Commands.literal("multiplier");
        for (int value : new int[]{1, 3, 5, 7, 10, 20, 50, 100}) {
            multiplier.then(action(String.valueOf(value),
                    player -> BoneData.setMultiplier(player, value),
                    "Multiplier: +" + value));
        }

        dispatcher.register(Commands.literal("bones")
                .requires(source -> source.hasPermission(2))
                .then(multiplier)
                .then(action("reset", player -> BoneData.setBones(player, 0), "Broken Bones: 0")));
    }

    // Accepts "/bones ..." (yourself) or "/bones ... <players>"
    private static LiteralArgumentBuilder<CommandSourceStack> action(
            String name, Consumer<ServerPlayer> change, String message) {
        return Commands.literal(name)
                .executes(ctx -> run(ctx.getSource(),
                        List.of(ctx.getSource().getPlayerOrException()), change, message))
                .then(Commands.argument("targets", EntityArgument.players())
                        .executes(ctx -> run(ctx.getSource(),
                                EntityArgument.getPlayers(ctx, "targets"), change, message)));
    }

    private static int run(CommandSourceStack source, Collection<ServerPlayer> players,
                           Consumer<ServerPlayer> change, String message) throws CommandSyntaxException {
        players.forEach(change);
        source.sendSuccess(() -> Component.literal(message), true);
        return players.size();
    }
}
