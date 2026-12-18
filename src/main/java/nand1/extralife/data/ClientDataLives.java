package nand1.extralife.data;

/** Кількість життів на клієнті (синхронізується пакетом з сервера). */
public class ClientDataLives {

    // volatile: записується з мережевого потоку, читається з головного
    private static volatile int lives = 0;

    public static int getLives() {
        return lives;
    }

    public static void setLives(int value) {
        lives = value;
    }
}
