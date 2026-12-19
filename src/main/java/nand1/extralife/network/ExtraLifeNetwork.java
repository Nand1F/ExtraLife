package nand1.extralife.network;

import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.server.level.ServerPlayer;

/** Сервер -> клієнт: кількість життів. (мережевий API Fabric для 1.20.5+) */
public class ExtraLifeNetwork {

    public static void registerCommon() {
        // з 1.20.5 тип пакета треба зареєструвати на обох сторонах
        PayloadTypeRegistry.clientboundPlay().register(S2CLivesSyncPacket.TYPE, S2CLivesSyncPacket.CODEC);
    }

    public static void sendLives(ServerPlayer player, int lives) {
        ServerPlayNetworking.send(player, new S2CLivesSyncPacket(lives));
    }
}
