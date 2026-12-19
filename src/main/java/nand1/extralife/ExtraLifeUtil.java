package nand1.extralife;

import net.minecraft.server.MinecraftServer;

public class ExtraLifeUtil {

    /**
     * Чи це хардкор-світ.
     * На виділеному сервері MinecraftServer.isHardcore() читає server.properties (hardcore=...),
     * а клієнту (серця, екран смерті) відправляється прапорець зі світу (level.dat).
     * Якщо вони не збігаються, вважаємо світ хардкорним, коли хоч один з них увімкнений.
     */
    public static boolean isHardcore(MinecraftServer server) {
        return server != null && (server.isHardcore() || server.getWorldData().isHardcore());
    }
}
