package kit.exception;

/**
 * Thrown when a command is semantically invalid in the current program state.
 *
 * @author uiumq
 */
public final class IllegalMoveException extends SkiException {

    /** The mandatory error prefix required by the specification. */
    private static final String PREFIX = "Error, ";

    /**
    * Constructs a new IllegalMoveException with the specified message.
    * The message is automatically prefixed with "Error, ".
    *
    * @param message a description of the illegal operation.
    */
    public IllegalMoveException(final String message) {
        super(PREFIX + message);
    }
}