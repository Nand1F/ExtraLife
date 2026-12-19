package nand1.extralife.network;

import net.minecraft.server.level.ServerPlayer;

public class LivesPacketSender {
    public static void syncLivesTo(ServerPlayer player, int lives) {
        ExtraLifeNetwork.sendLives(player, lives);
    }
}
