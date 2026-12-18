package nand1.extralife.client;

import nand1.extralife.data.ClientDataLives;
import nand1.extralife.network.S2CLivesSyncPacket;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;

/** Тільки клієнт: приймає кількість життів від сервера. */
public class ExtraLifeClientNetwork {
    public static void register() {
        // З 1.20.5 Fabric викликає обробник уже в головному потоці клієнта.
        // Не можна обгортати в client.execute(): тоді значення оновиться ПІСЛЯ пакета смерті,
        // і екран смерті побачить стару кількість життів.
        ClientPlayNetworking.registerGlobalReceiver(S2CLivesSyncPacket.TYPE, (payload, context) ->
                ClientDataLives.setLives(payload.lives()));
    }
}
