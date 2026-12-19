package nand1.extralife.commands;

import com.mojang.brigadier.CommandDispatcher;
import net.minecraft.commands.arguments.IntegerArgument; // з 26.4 замість IntegerArgumentType з Brigadier
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import nand1.extralife.ExtraLifeUtil;
import nand1.extralife.capability.HardcoreLivesProvider;
import nand1.extralife.capability.IHardcoreLives;
import nand1.extralife.network.LivesPacketSender;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.permissions.PermissionCheck;
import net.minecraft.server.permissions.Permissions;
import net.minecraft.world.level.GameType;
import net.minecraftforge.event.RegisterCommandsEvent;

import java.util.function.IntUnaryOperator;

/**
 * /lives add    <player> <amount>  - додати життя
 * /lives set    <player> <amount>  - задати точну кількість (0 = спостерігач)
 * /lives remove <player> <amount>  - забрати життя (не менше 0)
 * Тільки для операторів (рівень 2) і тільки в хардкорі.
 */
public class RegisterCommands {

    /** EventBus 7 (Forge 1.21.6+) */
    public static void registerListener() {
        RegisterCommandsEvent.BUS.addListener(event -> register(event.getDispatcher()));
    }

    public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
        dispatcher.register(
                Commands.literal("lives")
                        .requires(Commands.hasPermission(new PermissionCheck.Require(Permissions.COMMANDS_GAMEMASTER))) // only admin (op level 2)
                        .then(Commands.literal("add")
                                .then(Commands.argument("player", EntityArgument.player())
                                        .then(Commands.argument("amount", IntegerArgument.integer(1))
                                                .executes(ctx -> {
                                                    int amount = IntegerArgument.getInteger(ctx, "amount");
                                                    return change(ctx, lives -> lives + amount,
                                                            total -> "Lives increased by " + amount + ". Total: " + total,
                                                            "Lives added.");
                                                }))))
                        .then(Commands.literal("set")
                                .then(Commands.argument("player", EntityArgument.player())
                                        .then(Commands.argument("amount", IntegerArgument.integer(0))
                                                .executes(ctx -> {
                                                    int amount = IntegerArgument.getInteger(ctx, "amount");
                                                    return change(ctx, lives -> amount,
                                                            total -> "Your lives were set to " + total + ".",
                                                            "Lives set.");
                                                }))))
                        .then(Commands.literal("remove")
                                .then(Commands.argument("player", EntityArgument.player())
                                        .then(Commands.argument("amount", IntegerArgument.integer(1))
                                                .executes(ctx -> {
                                                    int amount = IntegerArgument.getInteger(ctx, "amount");
                                                    return change(ctx, lives -> Math.max(0, lives - amount),
                                                            total -> "Lives decreased by " + amount + ". Total: " + total,
                                                            "Lives removed.");
                                                }))))
        );
    }

    private interface Message {
        String text(int total);
    }

    /** Спільна логіка для add / set / remove. */
    private static int change(CommandContext<CommandSourceStack> ctx, IntUnaryOperator newLives,
                              Message playerMessage, String sourceMessage) throws CommandSyntaxException {
        ServerPlayer target = EntityArgument.getPlayer(ctx, "player");

        // перевірка на хардкор
        if (!ExtraLifeUtil.isHardcore(target.level().getServer())) {
            target.sendSystemMessage(Component.literal("The command is not available in normal survival mode."));
            return 0;
        }

        IHardcoreLives lives = target.getCapability(HardcoreLivesProvider.CAPABILITY).orElse(null);
        if (lives == null) return 0;

        int total = newLives.applyAsInt(lives.getLives());
        lives.setLives(total);
        LivesPacketSender.syncLivesTo(target, total);

        // як при вході: є життя -> виживання, немає -> спостерігач
        target.setGameMode(total > 0 ? GameType.SURVIVAL : GameType.SPECTATOR);

        target.sendSystemMessage(Component.literal(playerMessage.text(total)));
        ctx.getSource().sendSuccess(() -> Component.literal(sourceMessage), true);
        return 1;
    }
}
