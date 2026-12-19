package nand1.extralife.player;

import net.minecraft.server.level.ServerPlayer;

/**
 * Життя гравця. Реалізується через ServerPlayerMixin
 * (у Forge-версії це capability IHardcoreLives).
 */
public interface LivesHolder {
    int extralife$getLives();
    void extralife$setLives(int lives);

    // true після того, як гравцю вперше видали життя з конфігу
    boolean extralife$isInitialized();
    void extralife$setInitialized(boolean initialized);

    static LivesHolder of(ServerPlayer player) {
        return (LivesHolder) player;
    }
}
