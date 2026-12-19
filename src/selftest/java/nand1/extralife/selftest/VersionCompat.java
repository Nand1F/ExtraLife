package nand1.extralife.selftest;

import net.minecraft.client.Screenshot;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Difficulty;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.LevelSettings;
import net.minecraft.world.level.WorldDataConfiguration;
import net.minecraft.world.level.levelgen.WorldOptions;
import net.minecraft.world.level.levelgen.presets.WorldPresets;

/** Те, що відрізняється між версіями Minecraft (тут: 26.4.1). */
class VersionCompat {
    // З 26.1 hardcore і складність задаються через LevelSettings.DifficultySettings
    static LevelSettings levelSettings(String name, boolean hardcore) {
        return new LevelSettings(name, GameType.SURVIVAL,
                new LevelSettings.DifficultySettings(Difficulty.HARD, hardcore, false),
                false, WorldDataConfiguration.DEFAULT);
    }

    static void createWorld(Minecraft mc, String name, LevelSettings settings, WorldOptions options) {
        mc.createWorldOpenFlows().createFreshLevel(name, settings, options, WorldPresets::createNormalWorldDimensions, screen(mc));
    }

    static void leaveWorld(Minecraft mc) {
        mc.disconnectFromWorld(Component.literal("saving"));
    }

    static void openWorld(Minecraft mc, String name) {
        mc.createWorldOpenFlows().openWorld(name, () -> {});
    }

    static void kill(ServerPlayer player) {
        player.kill(player.level());
    }

    // З 26.2 поточний екран зберігається в Minecraft.gui
    static Screen screen(Minecraft mc) {
        return mc.gui.screen();
    }

    static void setScreen(Minecraft mc, Screen screen) {
        mc.gui.setScreen(screen);
    }

    static void screenshot(Minecraft mc, String name) {
        Screenshot.grab(mc, false); // з 26.3 ім'я файлу задає сама гра
    }
}
