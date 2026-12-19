package nand1.extralife.capability;

public class HardcoreLives implements IHardcoreLives {
    private int lives;
    private boolean initialized;

    public HardcoreLives() {
        lives = 0;
        initialized = false;
    }

    @Override
    public int getLives() {
        return lives;
    }

    @Override
    public void setLives(int lives) {
        this.lives = lives;
    }

    @Override
    public void removeLife() {
        lives--;
    }

    @Override
    public boolean isInitialized() {
        return initialized;
    }

    @Override
    public void setInitialized(boolean initialized) {
        this.initialized = initialized;
    }
}
