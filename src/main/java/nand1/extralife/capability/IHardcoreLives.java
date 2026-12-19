package nand1.extralife.capability;

public interface IHardcoreLives {
    int getLives();
    void setLives(int lives);
    void removeLife();

    // true після того, як гравцю вперше видали життя з конфігу
    boolean isInitialized();
    void setInitialized(boolean initialized);
}
