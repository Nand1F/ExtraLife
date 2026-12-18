package nand1.extralife.commands;

import nand1.extralife.ExtraLifeUtil;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import nand1.extralife.network.LivesPacketSender;
import nand1.extralife.player.LivesHolder;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.GameType;

public class RegisterCommands {

    public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
        dispatcher.register(
                Commands.literal("lives")
                        .requires(Commands.hasPermission(Commands.LEVEL_GAMEMASTERS)) // only admin (op level 2)
                        .then(Commands.literal("add")
                                .then(Commands.argument("player", EntityArgument.player())
                                        .then(Commands.argument("amount", IntegerArgumentType.integer(1))
                                                .executes(ctx -> {
                                                    ServerPlayer target = EntityArgument.getPlayer(ctx, "player");
                                                    int amount = IntegerArgumentType.getInteger(ctx, "amount");

                                                    // перевірка на хардкор
                                                    MinecraftServer server = target.level().getServer();
                                                    if (!ExtraLifeUtil.isHardcore(server)) {
                                                        target.sendSystemMessage(Component.literal(
                                                                "The command is not available in normal survival mode."));
                                                        return 0;
                                                    }

                                                    LivesHolder lives = LivesHolder.of(target);
                                                    lives.extralife$setLives(lives.extralife$getLives() + amount);
                                                    LivesPacketSender.syncLivesTo(target, lives.extralife$getLives());
                                                    if (lives.extralife$getLives() > 0) target.setGameMode(GameType.SURVIVAL);

                                                    target.sendSystemMessage(Component.literal(
                                                            "Lives increased by " + amount + ". Total: " + lives.extralife$getLives()));
                                                    ctx.getSource().sendSuccess(() -> Component.literal("Lives added."), true);
                                                    return 1;
                                                })))));
    }
}
