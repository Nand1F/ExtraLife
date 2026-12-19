package nand1.extralife.events;

import nand1.extralife.ExtraLifeUtil;
import nand1.extralife.config.ModConfigs;
import nand1.extralife.network.LivesPacketSender;
import nand1.extralife.player.LivesHolder;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.GameType;

public class HardcoreLivesEvents {

    public static void onJoin(ServerPlayer player) {
        MinecraftServer server = player.level().getServer();
        if (!ExtraLifeUtil.isHardcore(server)) return; // мод працює тільки в хардкорі

        LivesHolder lives = LivesHolder.of(player);

        // Не перевіряємо playerdata/<uuid>.dat: в одиночній грі дані хоста лежать у level.dat.
        if (!lives.extralife$isInitialized()) {
            player.sendSystemMessage(Component.literal("First time on this server."));
            lives.extralife$setLives(ModConfigs.hardcoreLives);
            lives.extralife$setInitialized(true);
            player.setGameMode(GameType.SURVIVAL);
        } else {
            player.sendSystemMessage(Component.literal("Welcome back."));
            if (lives.extralife$getLives() <= 0) {
                player.setGameMode(GameType.SPECTATOR);
            } else {
                player.setGameMode(GameType.SURVIVAL);
            }
        }
        LivesPacketSender.syncLivesTo(player, lives.extralife$getLives());

        server.getPlayerList().broadcastSystemMessage(
                Component.literal(player.getName().getString() + " joined. Lives left: " + lives.extralife$getLives()),
                false
        );
        player.sendSystemMessage(Component.literal("You have " + lives.extralife$getLives() + " lives remaining."));
    }

    /** Викликається з ServerPlayerMixin на початку ServerPlayer.die. */
    public static void onDeath(ServerPlayer player) {
        MinecraftServer server = player.level().getServer();
        if (!ExtraLifeUtil.isHardcore(server)) return;

        LivesHolder lives = LivesHolder.of(player);
        if (lives.extralife$getLives() > 0) {
            lives.extralife$setLives(lives.extralife$getLives() - 1);
        }
        LivesPacketSender.syncLivesTo(player, lives.extralife$getLives());

        server.getPlayerList().broadcastSystemMessage(
                Component.literal(player.getName().getString() + " died. Lives left: " + lives.extralife$getLives()),
                false
        );
    }

    /** Респаун або повернення з Енду: переносимо життя на новий об'єкт гравця. */
    public static void onCopy(ServerPlayer oldPlayer, ServerPlayer newPlayer, boolean alive) {
        LivesHolder from = LivesHolder.of(oldPlayer);
        LivesHolder to = LivesHolder.of(newPlayer);
        to.extralife$setLives(from.extralife$getLives());
        to.extralife$setInitialized(from.extralife$isInitialized());

        MinecraftServer server = newPlayer.level().getServer();
        if (ExtraLifeUtil.isHardcore(server)) {
            LivesPacketSender.syncLivesTo(newPlayer, to.extralife$getLives());
        }
    }
}
