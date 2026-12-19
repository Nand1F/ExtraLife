package nand1.extralife.mixin;

import nand1.extralife.client.LivesHudOverlay;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiGraphics;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Gui.class)
public class GuiMixin {

    // Forge 1.21 (51) не має API для шарів HUD, тому малюємо після ванільного Gui.render
    @Inject(method = "render", at = @At("TAIL"))
    private void extralife$renderLives(GuiGraphics graphics, DeltaTracker deltaTracker, CallbackInfo ci) {
        LivesHudOverlay.draw(graphics);
    }
}
