package nand1.extralife.config;

import nand1.extralife.ExtraLife;
import net.fabricmc.loader.api.FabricLoader;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.Reader;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;

/** config/extralife.properties */
public class ModConfigs {

    private static final Logger LOGGER = LoggerFactory.getLogger(ExtraLife.MOD_ID);
    private static final int DEFAULT_LIVES = 3;
    private static final int MIN_LIVES = 1;
    private static final int MAX_LIVES = 100;

    /** Amount of lives per player in hardcore mode */
    public static int hardcoreLives = DEFAULT_LIVES;

    public static void load() {
        Path file = FabricLoader.getInstance().getConfigDir().resolve(ExtraLife.MOD_ID + ".properties");
        Properties props = new Properties();

        if (Files.exists(file)) {
            try (Reader reader = Files.newBufferedReader(file)) {
                props.load(reader);
            } catch (Exception e) {
                LOGGER.error("Failed to read {}, using defaults", file, e);
            }
        }

        hardcoreLives = parse(props.getProperty("lives"));
        props.setProperty("lives", String.valueOf(hardcoreLives));

        try (Writer writer = Files.newBufferedWriter(file)) {
            props.store(writer, "Amount of lives per player in hardcore mode (" + MIN_LIVES + " - " + MAX_LIVES + ")");
        } catch (Exception e) {
            LOGGER.error("Failed to write {}", file, e);
        }
    }

    private static int parse(String value) {
        if (value == null) return DEFAULT_LIVES;
        try {
            int lives = Integer.parseInt(value.trim());
            return Math.max(MIN_LIVES, Math.min(MAX_LIVES, lives));
        } catch (NumberFormatException e) {
            LOGGER.warn("Invalid lives value '{}', using {}", value, DEFAULT_LIVES);
            return DEFAULT_LIVES;
        }
    }
}
