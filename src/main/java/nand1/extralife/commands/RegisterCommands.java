package nand1.extralife.commands;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import nand1.extralife.ExtraLifeUtil;
import nand1.extralife.capability.HardcoreLivesProvider;
import nand1.extralife.network.LivesPacketSender;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.GameType;
import net.minecraftforge.event.RegisterCommandsEvent;

public class RegisterCommands {

    /** EventBus 7 (Forge 1.21.6+) */
    public static void registerListener() {
        RegisterCommandsEvent.BUS.addListener(event -> register(event.getDispatcher()));
    }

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
                                                    if (!ExtraLifeUtil.isHardcore(target.level().getServer())) {
                                                        target.sendSystemMessage(Component.literal(
                                                                "The command is not available in normal survival mode."));
                                                        return 0;
                                                    }

                                                    target.getCapability(HardcoreLivesProvider.CAPABILITY).ifPresent(lives -> {
                                                        lives.setLives(lives.getLives() + amount);
                                                        LivesPacketSender.syncLivesTo(target, lives.getLives());
                                                        if (lives.getLives() > 0) target.setGameMode(GameType.SURVIVAL);

                                                        target.sendSystemMessage(Component.literal(
                                                                "Lives increased by " + amount + ". Total: " + lives.getLives()));
                                                    });
                                                    ctx.getSource().sendSuccess(() -> Component.literal("Lives added."), true);
                                                    return 1;
                                                })))));
    }
}
