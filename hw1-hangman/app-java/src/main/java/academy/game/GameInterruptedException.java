package academy.game;

public class GameInterruptedException extends RuntimeException {
    private final String result;

    public GameInterruptedException(String result) {
        this.result = result;
    }

    public String getResult() {
        return result;
    }
}
