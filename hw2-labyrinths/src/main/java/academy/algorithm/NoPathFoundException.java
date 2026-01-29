package academy.algorithm;

/** Exception thrown when no path can be found in a maze. */
public class NoPathFoundException extends RuntimeException {
    public NoPathFoundException(String message) {
        super(message);
    }
}
