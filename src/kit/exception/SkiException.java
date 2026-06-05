package kit.exception;

/**
 * Abstract base exception for the Skiroutenpl\u0430ner application. All
 * domain-specific errors must extend this class.
 *
 * @author uiumq
 */
public abstract class SkiException extends Exception {

    /**
     * Constructs a new SkiException with the specified detail message.
     *
     * @param message the detail message.
     */
    public SkiException(final String message) {
        super(message);
    }
}
