package nand1.extralife.client;

import nand1.extralife.data.ClientDataLives;
import nand1.extralife.network.ExtraLifeNetwork;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;

/** Тільки клієнт: приймає кількість життів від сервера. */
public class ExtraLifeClientNetwork {
    public static void register() {
        ClientPlayNetworking.registerGlobalReceiver(ExtraLifeNetwork.LIVES_SYNC, (client, handler, buf, responseSender) -> {
            int lives = buf.readVarInt();
            client.execute(() -> ClientDataLives.setLives(lives));
        });
    }
}
