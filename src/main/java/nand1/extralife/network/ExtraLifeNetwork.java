package nand1.extralife.network;

import nand1.extralife.ExtraLife;
import net.fabricmc.fabric.api.networking.v1.PacketByteBufs;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;

/** Сервер -> клієнт: кількість життів. (мережевий API Fabric для 1.20 - 1.20.4) */
public class ExtraLifeNetwork {

    public static final ResourceLocation LIVES_SYNC = new ResourceLocation(ExtraLife.MOD_ID, "lives_sync");

    public static void registerCommon() {
        // для 1.20 - 1.20.4 реєструвати тип пакета не потрібно
    }

    public static void sendLives(ServerPlayer player, int lives) {
        FriendlyByteBuf buf = PacketByteBufs.create();
        buf.writeVarInt(lives);
        ServerPlayNetworking.send(player, LIVES_SYNC, buf);
    }
}
