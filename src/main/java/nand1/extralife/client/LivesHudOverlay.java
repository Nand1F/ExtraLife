package nand1.extralife.client;

import nand1.extralife.ExtraLife;
import nand1.extralife.data.ClientDataLives;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.client.event.AddGuiOverlayLayersEvent;
import net.minecraftforge.eventbus.api.IEventBus;

/**
 * Малює біля рядка здоров'я іконку серця і "x<життя>", напр. [серце] x2.
 * Тільки в хардкорі і тільки коли видно звичайні серця (не креатив/спостерігач, не F1).
 */
public class LivesHudOverlay {

    private static final ResourceLocation HEART = ResourceLocation.fromNamespaceAndPath(ExtraLife.MOD_ID, "textures/gui/extra_life_heart.png");
    private static final int HEART_W = 11;
    private static final int HEART_H = 9;
    private static final int GAP = 2;      // між іконкою і текстом
    private static final int MARGIN = 4;   // між текстом і першим ванільним серцем

    // Що і де намальовано востаннє (перевіряє автотест)
    public static volatile int drawCount = 0;
    public static volatile int lastX, lastY;
    public static volatile String lastText = "";

    /** Новий шар HUD (малюється поверх ванільних). */
    public static void register(IEventBus modBus) {
        modBus.addListener((AddGuiOverlayLayersEvent event) ->
                event.getLayeredDraw().add(ResourceLocation.fromNamespaceAndPath(ExtraLife.MOD_ID, "lives"),
                        (graphics, delta) -> draw(graphics)));
    }

    public static void draw(GuiGraphics graphics) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.level == null || mc.gameMode == null) return;
        if (mc.options.hideGui) return;                         // F1
        if (!mc.gameMode.canHurtPlayer()) return;               // креатив / спостерігач: сердець немає
        if (!mc.level.getLevelData().isHardcore()) return;      // мод працює тільки в хардкорі

        Font font = mc.font;
        String text = "x" + ClientDataLives.getLives();
        int x = x(graphics.guiWidth(), font.width(text));
        int y = graphics.guiHeight() - 39;                      // рядок здоров'я

        graphics.blit(RenderType::guiTextured, HEART, x, y, 0, 0, HEART_W, HEART_H, HEART_W, HEART_H);
        graphics.drawString(font, text, x + HEART_W + GAP, y + 1, 0xFFFFFFFF, true);

        lastX = x;
        lastY = y;
        lastText = text;
        drawCount++;
    }

    /** Ванільні серця починаються з x = width/2 - 91; ставимо [серце][текст] лівіше від них. */
    public static int x(int guiWidth, int textWidth) {
        return guiWidth / 2 - 91 - MARGIN - textWidth - GAP - HEART_W;
    }
}
