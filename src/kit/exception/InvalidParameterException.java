package kit.exception;

/**
 * Thrown when a command argument or input format is syntactically invalid.
 *
 * @author uiumq
 */
public final class InvalidParameterException extends SkiException {

    /**
     * The mandatory error prefix required by the specification.
     */
    private static final String PREFIX = "Error, ";

    /**
     * Constructs a new InvalidParameterException with the specified message.
     * The message is automatically prefixed with "Error, ".
     *
     * @param message a description of the invalid parameter or format.
     */
    public InvalidParameterException(final String message) {
        super(PREFIX + message);
    }
}
