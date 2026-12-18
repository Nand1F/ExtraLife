package nand1.extralife.capability;

import nand1.extralife.ExtraLife;
import nand1.extralife.ExtraLifeUtil;
import nand1.extralife.config.ModConfigs;
import nand1.extralife.network.LivesPacketSender;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.GameType;
import net.minecraftforge.event.AttachCapabilitiesEvent;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;

public class HardcoreLivesEvents {

    /** EventBus 7 (Forge 1.21.6+): слухачі реєструються через BUS кожної події. */
    public static void register() {
        AttachCapabilitiesEvent.Entities.BUS.addListener(HardcoreLivesEvents::attachCaps);
        PlayerEvent.PlayerLoggedInEvent.BUS.addListener(HardcoreLivesEvents::onJoin);
        LivingDeathEvent.BUS.addListener(HardcoreLivesEvents::onDeath); // Consumer = ніколи не скасовує смерть
        PlayerEvent.Clone.BUS.addListener(HardcoreLivesEvents::onClone);
    }

    public static void attachCaps(AttachCapabilitiesEvent.Entities event) {
        if (event.getObject() instanceof ServerPlayer) {
            event.addCapability(
                    Identifier.fromNamespaceAndPath(ExtraLife.MOD_ID, "hardcore_lives"),
                    new HardcoreLivesProvider()
            );
        }
    }

    public static void onJoin(PlayerEvent.PlayerLoggedInEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) return;
        MinecraftServer server = player.level().getServer();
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

    public static void onDeath(LivingDeathEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) return;
        MinecraftServer server = player.level().getServer();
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
    public static void onClone(PlayerEvent.Clone event) {
        if (!(event.getEntity() instanceof ServerPlayer newPlayer)) return;

        event.getOriginal().reviveCaps();
        try {
            event.getOriginal().getCapability(HardcoreLivesProvider.CAPABILITY).ifPresent(oldCap ->
                    newPlayer.getCapability(HardcoreLivesProvider.CAPABILITY).ifPresent(newCap -> {
                        newCap.setLives(oldCap.getLives());
                        newCap.setInitialized(oldCap.isInitialized());
                        if (ExtraLifeUtil.isHardcore(newPlayer.level().getServer())) {
                            LivesPacketSender.syncLivesTo(newPlayer, newCap.getLives());
                        }
                    }));
        } finally {
            event.getOriginal().invalidateCaps();
        }
    }
}
