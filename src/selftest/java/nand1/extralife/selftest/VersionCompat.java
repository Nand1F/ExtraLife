package nand1.extralife.selftest;

import net.minecraft.client.Screenshot;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.GameRules;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.GenericDirtMessageScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.LevelSettings;
import net.minecraft.world.level.levelgen.WorldOptions;
import net.minecraft.world.level.levelgen.presets.WorldPresets;

/** Те, що відрізняється між версіями Minecraft (тут: 1.20 - 1.20.1). */
class VersionCompat {
    static void createWorld(Minecraft mc, String name, LevelSettings settings, WorldOptions options) {
        mc.createWorldOpenFlows().createFreshLevel(name, settings, options, WorldPresets::createNormalWorldDimensions);
    }

    static void leaveWorld(Minecraft mc) {
        mc.level.disconnect();
        mc.clearLevel(new GenericDirtMessageScreen(Component.literal("saving")));
    }

    static void openWorld(Minecraft mc, String name) {
        mc.createWorldOpenFlows().loadLevel(mc.screen, name);
    }

    static void kill(ServerPlayer player) {
        player.kill();
    }

    static GameRules gameRules() {
        return new GameRules();
    }

    static void screenshot(Minecraft mc, String name) {
        Screenshot.grab(mc.gameDirectory, name, mc.getMainRenderTarget(), msg -> {});
    }
}
