package nand1.extralife.selftest;

import net.minecraft.client.Screenshot;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.GenericMessageScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.gamerules.GameRules;
import net.minecraft.world.level.LevelSettings;
import net.minecraft.world.level.WorldDataConfiguration;
import net.minecraft.world.level.levelgen.WorldOptions;
import net.minecraft.world.level.levelgen.presets.WorldPresets;

/** Те, що відрізняється між версіями Minecraft (тут: 1.21.11). */
class VersionCompat {
    static void createWorld(Minecraft mc, String name, LevelSettings settings, WorldOptions options) {
        mc.createWorldOpenFlows().createFreshLevel(name, settings, options, WorldPresets::createNormalWorldDimensions, mc.screen);
    }

    static void leaveWorld(Minecraft mc) {
        mc.level.disconnect(Component.literal("Disconnected"));
        mc.disconnect(new GenericMessageScreen(Component.literal("saving")), false);
    }

    static void openWorld(Minecraft mc, String name) {
        mc.createWorldOpenFlows().openWorld(name, () -> {});
    }

    static void kill(ServerPlayer player) {
        player.kill(player.level());
    }

    static GameRules gameRules() {
        return new GameRules(WorldDataConfiguration.DEFAULT.enabledFeatures());
    }

    static void screenshot(Minecraft mc, String name) {
        Screenshot.grab(mc.gameDirectory, name, mc.getMainRenderTarget(), 1, msg -> {});
    }
}
