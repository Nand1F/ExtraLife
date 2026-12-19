package nand1.extralife.mixin;

import nand1.extralife.data.ClientDataLives;
import net.minecraft.client.multiplayer.ClientPacketListener;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

@Mixin(ClientPacketListener.class)
public class ClientPacketListenerMixin {

    // Ваніла: new DeathScreen(message, level.getLevelData().isHardcore(), player)
    // Міняємо тільки аргумент "hardcore": клієнт сам знає, чи світ хардкорний
    // (працює і на виділеному сервері), а повідомлення про смерть лишається.
    @ModifyArg(
            method = "handlePlayerCombatKill",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/client/gui/screens/DeathScreen;<init>(Lnet/minecraft/network/chat/Component;ZLnet/minecraft/client/player/LocalPlayer;)V"
            ),
            index = 1
    )
    private boolean extralife$hardcoreDeathScreen(boolean hardcore) {
        if (!hardcore) return false; // звичайний режим: мод нічого не змінює
        return ClientDataLives.getLives() <= 0; // є життя -> кнопка "Відродитися"
    }
}
