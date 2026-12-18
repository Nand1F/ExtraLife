package nand1.extralife.capability;

import nand1.extralife.ExtraLife;
import nand1.extralife.ExtraLifeUtil;
import nand1.extralife.config.ModConfigs;
import nand1.extralife.network.LivesPacketSender;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.GameType;
import net.minecraftforge.event.AttachCapabilitiesEvent;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;

public class HardcoreLivesEvents {

    @SubscribeEvent
    public static void attachCaps(AttachCapabilitiesEvent<Entity> event) {
        if (event.getObject() instanceof ServerPlayer) {
            event.addCapability(
                    ResourceLocation.fromNamespaceAndPath(ExtraLife.MOD_ID, "hardcore_lives"),
                    new HardcoreLivesProvider()
            );
        }
    }

    @SubscribeEvent
    public static void onJoin(PlayerEvent.PlayerLoggedInEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) return;
        MinecraftServer server = player.getServer();
        if (!ExtraLifeUtil.isHardcore(server)) return; // мод працює тільки в хардкорі

        player.getCapability(HardcoreLivesProvider.CAPABILITY).ifPresent(lives -> {
            // Не перевіряємо playerdata/<uuid>.dat: в одиночній грі дані хоста лежать у level.dat.
            if (!lives.isInitialized()) {
                player.sendSystemMessage(Component.literal("First time on this server."));
                lives.setLives(ModConfigs.COMMON.hardcoreLives.get());
                lives.setInitialized(true);
                player.setGameMode(GameType.SURVIVAL);
            } else {
                player.sendSystemMessage(Component.literal("Welcome back."));
                if (lives.getLives() <= 0) {
                    player.setGameMode(GameType.SPECTATOR);
                } else {
                    player.setGameMode(GameType.SURVIVAL);
                }
            }
            LivesPacketSender.syncLivesTo(player, lives.getLives());

            server.getPlayerList().broadcastSystemMessage(
                    Component.literal(player.getName().getString() + " joined. Lives left: " + lives.getLives()),
                    false
            );
            player.sendSystemMessage(Component.literal("You have " + lives.getLives() + " lives remaining."));
        });
    }

    @SubscribeEvent
    public static void onDeath(LivingDeathEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) return;
        MinecraftServer server = player.getServer();
        if (!ExtraLifeUtil.isHardcore(server)) return;

        player.getCapability(HardcoreLivesProvider.CAPABILITY).ifPresent(lives -> {
            if (lives.getLives() > 0) {
                lives.removeLife();
            }
            LivesPacketSender.syncLivesTo(player, lives.getLives());

            server.getPlayerList().broadcastSystemMessage(
                    Component.literal(player.getName().getString() + " died. Lives left: " + lives.getLives()),
                    false
            );
        });
    }

    /** Респаун або повернення з Енду: переносимо життя на новий об'єкт гравця. */
    @SubscribeEvent
    public static void onClone(PlayerEvent.Clone event) {
        if (!(event.getEntity() instanceof ServerPlayer newPlayer)) return;

        event.getOriginal().reviveCaps();
        try {
            event.getOriginal().getCapability(HardcoreLivesProvider.CAPABILITY).ifPresent(oldCap ->
                    newPlayer.getCapability(HardcoreLivesProvider.CAPABILITY).ifPresent(newCap -> {
                        newCap.setLives(oldCap.getLives());
                        newCap.setInitialized(oldCap.isInitialized());
                        if (ExtraLifeUtil.isHardcore(newPlayer.getServer())) {
                            LivesPacketSender.syncLivesTo(newPlayer, newCap.getLives());
                        }
                    }));
        } finally {
            event.getOriginal().invalidateCaps();
        }
    }
}
