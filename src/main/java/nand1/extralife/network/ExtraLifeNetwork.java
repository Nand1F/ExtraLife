package nand1.extralife.network;

import nand1.extralife.ExtraLife;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.network.Channel;
import net.minecraftforge.network.ChannelBuilder;
import net.minecraftforge.network.NetworkDirection;
import net.minecraftforge.network.SimpleChannel;

public class ExtraLifeNetwork {

    private static final int PROTOCOL = 1;

    public static final SimpleChannel CHANNEL = ChannelBuilder
            .named(ResourceLocation.fromNamespaceAndPath(ExtraLife.MOD_ID, "main"))
            .networkProtocolVersion(PROTOCOL)
            .acceptedVersions(Channel.VersionTest.exact(PROTOCOL))
            .simpleChannel();

    public static void register() {
        CHANNEL.messageBuilder(S2CLivesSyncPacket.class, NetworkDirection.PLAY_TO_CLIENT)
                .encoder(S2CLivesSyncPacket::encode)
                .decoder(S2CLivesSyncPacket::decode)
                .consumerMainThread(S2CLivesSyncPacket::handle)
                .add();
    }
}
