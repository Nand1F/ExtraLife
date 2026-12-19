package nand1.extralife.selftest;

import nand1.extralife.client.LivesHudOverlay;

import nand1.extralife.data.ClientDataLives;
import nand1.extralife.capability.HardcoreLivesProvider;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.DeathScreen;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Difficulty;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.LevelSettings;
import net.minecraft.world.level.WorldDataConfiguration;
import net.minecraft.world.level.levelgen.WorldOptions;

import java.io.PrintWriter;
import java.lang.reflect.Field;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.function.BooleanSupplier;

/**
 * Автотест у грі: gradlew runClient -Pselftest
 * Створює хардкор-світ і звичайний світ, вмирає, тисне "Відродитися", додає життя з консолі.
 * Результат: run/extralife-selftest.txt. До jar мода не потрапляє.
 */
@Mod.EventBusSubscriber(modid = "extralife", value = Dist.CLIENT)
public class SelfTest {

    private static final long STAMP = System.currentTimeMillis();
    private static final String WORLD = "ELTest-" + STAMP;
    private static final String WORLD_NORMAL = "ELTestNormal-" + STAMP;
    private static final List<String> report = new ArrayList<>();
    private static final List<Step> steps = new ArrayList<>();
    private static int stepIndex = 0, waited = 0, failures = 0, delay;

    record Step(String name, BooleanSupplier action, int timeoutTicks) {}

    private static boolean built = false;

    @SubscribeEvent
    public static void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;
        if (!built) { built = true; build(); }
        tick();
    }

    private static Minecraft mc() { return Minecraft.getInstance(); }
    private static MinecraftServer server() { return mc().getSingleplayerServer(); }
    private static ServerPlayer sp() {
        var s = server();
        if (s == null || s.getPlayerList().getPlayers().isEmpty()) return null;
        return s.getPlayerList().getPlayers().get(0);
    }
    private static int serverLives() { return sp().getCapability(HardcoreLivesProvider.CAPABILITY).map(l -> l.getLives()).orElse(-999); }
    private static void log(String s) { System.out.println("[ELTEST] " + s); report.add(s); }
    private static void check(String what, Object expected, Object actual) {
        boolean ok = String.valueOf(expected).equals(String.valueOf(actual));
        if (!ok) failures++;
        log((ok ? "PASS " : "FAIL ") + what + " | expected=" + expected + " actual=" + actual);
    }
    private static BooleanSupplier wait(int ticks) {
        return () -> { if (delay == 0) delay = ticks; return --delay <= 0; };
    }
    private static void add(String n, BooleanSupplier a) { steps.add(new Step(n, a, 1200)); }
    private static Object deathScreenField(String name) {
        try {
            Field f = DeathScreen.class.getDeclaredField(name);
            f.setAccessible(true);
            return f.get(mc().screen);
        } catch (Exception e) { throw new RuntimeException(e); }
    }
    private static boolean inWorld() {
        return mc().player != null && mc().level != null && sp() != null && mc().screen == null;
    }
    private static void consoleCmd(String cmd) {
        var s = server();
        s.execute(() -> s.getCommands().performPrefixedCommand(s.createCommandSourceStack(), cmd));
        log("console> /" + cmd);
    }

    /** Команда з консолі сервера + перевірка життів на сервері/клієнті та режиму гри. PLAYER = ім'я гравця. */
    private static void commandStep(String cmd, int expectLives, GameType expectMode) {
        add("cmd " + cmd, () -> { consoleCmd(cmd.replace("PLAYER", sp().getName().getString())); return true; });
        add("settle", wait(40));
        add("check " + cmd, () -> {
            check("/" + cmd + " -> server lives", expectLives, serverLives());
            check("/" + cmd + " -> client lives", expectLives, ClientDataLives.getLives());
            check("/" + cmd + " -> gamemode", expectMode, sp().gameMode.getGameModeForPlayer());
            return true;
        });
    }

    private static void deathCycle(String n, Integer expectLivesAfter, boolean expectHardcoreScreen, GameType expectMode) {
        add("death " + n + ": kill", () -> { server().execute(() -> VersionCompat.kill(sp())); return true; });
        add("death " + n + ": wait death screen", () -> mc().screen instanceof DeathScreen);
        add("death " + n + ": check", () -> {
            if (expectLivesAfter != null) {
                check("death " + n + " server lives", expectLivesAfter, serverLives());
                check("death " + n + " client lives", expectLivesAfter, ClientDataLives.getLives());
            }
            check("death " + n + " death screen hardcore(no respawn btn)", expectHardcoreScreen, deathScreenField("hardcore"));
            Object cause = deathScreenField("causeOfDeath");
            log("     death message on screen: " + (cause == null ? "null" : ((Component) cause).getString()));
            return true;
        });
        add("death " + n + ": wait", wait(30));
        add("death " + n + ": press respawn", () -> { mc().player.respawn(); return true; });
        add("death " + n + ": wait respawned", () ->
                !(mc().screen instanceof DeathScreen) && mc().player != null && mc().player.isAlive());
        add("death " + n + ": settle", wait(40));
        add("death " + n + ": check mode", () -> {
            check("after respawn " + n + " gamemode", expectMode, sp().gameMode.getGameModeForPlayer());
            check("after respawn " + n + " alive", true, sp().isAlive());
            return true;
        });
    }

    private static void createWorld(String name, boolean hardcore) {
        add("create world " + name, () -> {
            log("creating " + (hardcore ? "HARDCORE" : "NORMAL") + " world " + name);
            VersionCompat.createWorld(mc(), name,
                    new LevelSettings(name, GameType.SURVIVAL, hardcore, Difficulty.HARD, false,
                            VersionCompat.gameRules(), WorldDataConfiguration.DEFAULT),
                    new WorldOptions(12345L, false, false));
            return true;
        });
        steps.add(new Step("wait in world", SelfTest::inWorld, 6000));
        add("settle", wait(60));
    }

    private static void leaveWorld() {
        add("leave world", () -> { VersionCompat.leaveWorld(mc()); mc().setScreen(new TitleScreen()); return true; });
        add("wait title", () -> mc().screen instanceof TitleScreen && mc().level == null && server() == null);
    }

    // ===== Короткий тест HUD: у теці run файл extralife-selftest-mode з текстом "hud" =====
    private static boolean hudMode() {
        try {
            return Files.readString(Path.of("extralife-selftest-mode")).trim().equals("hud");
        } catch (Exception e) {
            return false;
        }
    }

    private static int hudMark;

    /** Серце з текстом намальоване саме зліва від ванільних сердець, у рядку здоров'я. */
    private static void hudCheck(String name, String expectedText) {
        add("hud mark " + name, () -> { hudMark = LivesHudOverlay.drawCount; return true; });
        add("hud wait " + name, wait(20));
        add("hud check " + name, () -> {
            int w = mc().getWindow().getGuiScaledWidth();
            int h = mc().getWindow().getGuiScaledHeight();
            check("hud " + name + " drawn", true, LivesHudOverlay.drawCount > hudMark);
            check("hud " + name + " text", expectedText, LivesHudOverlay.lastText);
            check("hud " + name + " y = health row", h - 39, LivesHudOverlay.lastY);
            check("hud " + name + " x = left of hearts", LivesHudOverlay.x(w, mc().font.width(expectedText)), LivesHudOverlay.lastX);
            check("hud " + name + " inside screen", true, LivesHudOverlay.lastX >= 0);
            return true;
        });
    }

    private static void buildHud() {
        createWorld(WORLD, true);
        hudCheck("join", "x3");
        add("screenshot join", () -> { VersionCompat.screenshot(mc(), "extralife-hud-1-join.png"); return true; });
        add("wait screenshot", wait(20));
        add("hud: kill", () -> { server().execute(() -> VersionCompat.kill(sp())); return true; });
        add("hud: wait death screen", () -> mc().screen instanceof DeathScreen);
        add("hud: wait", wait(30));
        add("hud: respawn", () -> { mc().player.respawn(); return true; });
        add("hud: wait respawned", () -> !(mc().screen instanceof DeathScreen) && mc().player != null && mc().player.isAlive());
        add("hud: settle", wait(60));
        hudCheck("after death", "x2");
        add("screenshot after death", () -> { VersionCompat.screenshot(mc(), "extralife-hud-2-after-death.png"); return true; });
        add("wait screenshot 2", wait(40));
    }

    private static void build() {
        add("wait title", () -> {
            // при першому запуску Minecraft спершу показує екран доступності - пропускаємо його
            if (mc().screen != null && mc().screen.getClass().getSimpleName().equals("AccessibilityOnboardingScreen")) {
                mc().setScreen(new TitleScreen());
            }
            return mc().screen instanceof TitleScreen;
        });

        if (hudMode()) { buildHud(); return; }

        // ===== HARDCORE =====
        createWorld(WORLD, true);
        add("join check", () -> {
            check("world is hardcore", true, server().isHardcore());
            check("join server lives", 3, serverLives());
            check("join client lives", 3, ClientDataLives.getLives());
            check("join gamemode", GameType.SURVIVAL, sp().gameMode.getGameModeForPlayer());
            return true;
        });
        deathCycle("1", 2, false, GameType.SURVIVAL);
        deathCycle("2", 1, false, GameType.SURVIVAL);
        deathCycle("3", 0, true, GameType.SPECTATOR);
        add("add lives via console", () -> { consoleCmd("lives add " + sp().getName().getString() + " 2"); return true; });
        add("settle", wait(40));
        add("after add check", () -> {
            check("after /lives add server lives", 2, serverLives());
            check("after /lives add client lives", 2, ClientDataLives.getLives());
            check("after /lives add gamemode", GameType.SURVIVAL, sp().gameMode.getGameModeForPlayer());
            return true;
        });

        // /lives set і /lives remove
        commandStep("lives set PLAYER 5", 5, GameType.SURVIVAL);
        commandStep("lives remove PLAYER 2", 3, GameType.SURVIVAL);
        commandStep("lives set PLAYER 0", 0, GameType.SPECTATOR);
        commandStep("lives set PLAYER 4", 4, GameType.SURVIVAL);
        commandStep("lives remove PLAYER 10", 0, GameType.SPECTATOR); // не менше 0
        commandStep("lives set PLAYER 2", 2, GameType.SURVIVAL);
        deathCycle("4", 1, false, GameType.SURVIVAL);
        deathCycle("5", 0, true, GameType.SPECTATOR);

        // перезахід у світ з 0 життів: не повинно знову видати 3 життя
        leaveWorld();
        add("reopen world", () -> { VersionCompat.openWorld(mc(), WORLD); return true; });
        steps.add(new Step("wait in world 2", SelfTest::inWorld, 6000));
        add("settle", wait(60));
        add("rejoin check", () -> {
            check("rejoin server lives", 0, serverLives());
            check("rejoin client lives", 0, ClientDataLives.getLives());
            check("rejoin gamemode", GameType.SPECTATOR, sp().gameMode.getGameModeForPlayer());
            return true;
        });
        add("add lives after rejoin", () -> { consoleCmd("lives add " + sp().getName().getString() + " 1"); return true; });
        add("settle", wait(40));
        add("after add 2 check", () -> {
            check("after rejoin+add server lives", 1, serverLives());
            check("after rejoin+add gamemode", GameType.SURVIVAL, sp().gameMode.getGameModeForPlayer());
            return true;
        });
        deathCycle("6", 0, true, GameType.SPECTATOR);

        // ===== NORMAL (not hardcore): мод нічого не змінює =====
        leaveWorld();
        createWorld(WORLD_NORMAL, false);
        add("normal join check", () -> {
            check("normal world is hardcore", false, server().isHardcore());
            check("normal gamemode", GameType.SURVIVAL, sp().gameMode.getGameModeForPlayer());
            return true;
        });
        deathCycle("N1", null, false, GameType.SURVIVAL);
        deathCycle("N2", null, false, GameType.SURVIVAL);
        add("normal lives untouched", () -> {
            check("normal world server lives (not used)", 0, serverLives());
            return true;
        });
        add("normal /lives add", () -> { consoleCmd("lives add " + sp().getName().getString() + " 2"); return true; });
        add("settle", wait(40));
        add("normal after add", () -> {
            check("normal world lives after /lives add (blocked)", 0, serverLives());
            check("normal gamemode after /lives add", GameType.SURVIVAL, sp().gameMode.getGameModeForPlayer());
            return true;
        });
        // у звичайному режимі set/remove теж заблоковані
        commandStep("lives set PLAYER 5", 0, GameType.SURVIVAL);
        commandStep("lives remove PLAYER 1", 0, GameType.SURVIVAL);
    }

    private static void finish(String why) {
        log("=== DONE (" + why + "), failures=" + failures + " ===");
        try (PrintWriter w = new PrintWriter(Files.newBufferedWriter(Path.of("extralife-selftest.txt")))) {
            report.forEach(w::println);
        } catch (Exception e) { e.printStackTrace(); }
        stepIndex = Integer.MAX_VALUE;
        mc().stop();
    }

    private static void tick() {
        if (stepIndex >= steps.size()) {
            if (stepIndex == steps.size()) finish("all steps");
            return;
        }
        Step s = steps.get(stepIndex);
        try {
            if (s.action().getAsBoolean()) { stepIndex++; waited = 0; }
            else if (++waited > s.timeoutTicks()) {
                failures++;
                log("FAIL timeout on step: " + s.name() + " (screen: " + (mc().screen == null ? "none" : mc().screen.getClass().getName()) + ")");
                finish("timeout");
            }
        } catch (Throwable t) {
            failures++;
            log("FAIL exception on step " + s.name() + ": " + t);
            t.printStackTrace();
            finish("exception");
        }
    }
}
