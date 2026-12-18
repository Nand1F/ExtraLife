package nand1.extralife.network;

import nand1.extralife.ExtraLife;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

/** Сервер -> клієнт: кількість життів. */
public record S2CLivesSyncPacket(int lives) implements CustomPacketPayload {

    public static final Type<S2CLivesSyncPacket> TYPE =
            new Type<>(ResourceLocation.fromNamespaceAndPath(ExtraLife.MOD_ID, "lives_sync"));

    public static final StreamCodec<FriendlyByteBuf, S2CLivesSyncPacket> CODEC =
            StreamCodec.composite(ByteBufCodecs.VAR_INT, S2CLivesSyncPacket::lives, S2CLivesSyncPacket::new);

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
