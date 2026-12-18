package nand1.extralife.mixin;

import nand1.extralife.ExtraLifeUtil;
import nand1.extralife.capability.HardcoreLivesProvider;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.network.ServerGamePacketListenerImpl;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(ServerGamePacketListenerImpl.class)
public abstract class ServerGamePacketListenerImplMixin {

    @Shadow public ServerPlayer player;

    // Ваніла після респауну: if (server.isHardcore()) -> режим спостерігача.
    // Робимо спостерігачем тільки коли життя закінчились.
    @Redirect(
            method = "handleClientCommand",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/server/MinecraftServer;isHardcore()Z")
    )
    private boolean extralife$redirectHardcoreRespawn(MinecraftServer server) {
        if (!ExtraLifeUtil.isHardcore(server)) return false;

        int lives = player.getCapability(HardcoreLivesProvider.CAPABILITY).map(l -> l.getLives()).orElse(0);
        player.sendSystemMessage(Component.literal("You have " + lives + " lives remaining."));
        return lives <= 0;
    }
}
