package kit.io;

import kit.exception.InvalidParameterException;
import kit.model.Enums.Difficulty;
import kit.model.Enums.LiftType;
import kit.model.Enums.Surface;

/**
 * Utility class for parsing and validating primitive attributes of ski area nodes.
 *
 * @author uiumq
 */
final class AttributeParser {

    /**
     * Seconds per minute; used to convert minute-based file values.
     */
    static final int SECONDS_PER_MINUTE = 60;

    /**
     * Seconds per hour.
     */
    private static final int SECONDS_PER_HOUR = 3600;

    /**
     * Separator used to split time strings.
     */
    private static final String TIME_SEPARATOR = ":";

    /**
     * Index for hours in the split time array.
     */
    private static final int INDEX_HOURS = 0;

    /**
     * Index for minutes in the split time array.
     */
    private static final int INDEX_MINUTES = 1;

    /**
     * Minimum valid hours.
     */
    private static final int MIN_HOURS = 0;

    /**
     * Maximum valid hours.
     */
    private static final int MAX_HOURS = 23;

    /**
     * Minimum valid minutes.
     */
    private static final int MIN_MINUTES = 0;

    /**
     * Maximum valid minutes.
     */
    private static final int MAX_MINUTES = 59;

    /**
     * Error message for invalid hours.
     */
    private static final String MSG_INVALID_HOURS = "invalid time (hours out of range 0-23): ";

    /**
     * Error message for invalid minutes.
     */
    private static final String MSG_INVALID_MINUTES = "invalid time (minutes out of range 0-59): ";

    /**
     * Error message prefix for invalid lift type.
     */
    private static final String MSG_INVALID_LIFT_TYPE = "invalid lift type: ";

    /**
     * Error message prefix for invalid slope difficulty.
     */
    private static final String MSG_INVALID_SLOPE_DIFF = "invalid slope difficulty: ";

    /**
     * Error message prefix for invalid slope surface.
     */
    private static final String MSG_INVALID_SLOPE_SURF = "invalid slope surface: ";

    /**
     * Exception message for utility class instantiation.
     */
    private static final String UTILITY_CLASS_MSG = "Utility class.";

    /**
     * Private constructor to prevent instantiation of this utility class.
     */
    private AttributeParser() {
        throw new UnsupportedOperationException(UTILITY_CLASS_MSG);
    }

    /**
     * Parses a {@code HH:MM} time string, validates the range (HH 0-23, MM
     * 0-59), and returns seconds from midnight.
     *
     * @param time the time string.
     * @return seconds from midnight.
     * @throws InvalidParameterException if hours or minutes are out of range.
     */
    static int parseAndValidateTime(final String time)
            throws InvalidParameterException {
        final String[] parts = time.split(TIME_SEPARATOR);
        final int hours = Integer.parseInt(parts[INDEX_HOURS]);
        final int minutes = Integer.parseInt(parts[INDEX_MINUTES]);
        if (hours < MIN_HOURS || hours > MAX_HOURS) {
            throw new InvalidParameterException(MSG_INVALID_HOURS + time);
        }
        if (minutes < MIN_MINUTES || minutes > MAX_MINUTES) {
            throw new InvalidParameterException(MSG_INVALID_MINUTES + time);
        }
        return hours * SECONDS_PER_HOUR + minutes * SECONDS_PER_MINUTE;
    }

    /**
     * Parses a lift type string, throwing if unrecognised.
     *
     * @param value the type string from the file.
     * @return the matching {@link LiftType}.
     * @throws InvalidParameterException if the type is not GONDOLA or CHAIRLIFT.
     */
    static LiftType parseLiftType(final String value)
            throws InvalidParameterException {
        for (final LiftType t : LiftType.values()) {
            if (t.name().equals(value)) {
                return t;
            }
        }
        throw new InvalidParameterException(MSG_INVALID_LIFT_TYPE + value);
    }

    /**
     * Parses a difficulty string, throwing if unrecognised.
     *
     * @param value the difficulty string from the file.
     * @return the matching {@link Difficulty}.
     * @throws InvalidParameterException if unrecognised.
     */
    static Difficulty parseDifficulty(final String value)
            throws InvalidParameterException {
        for (final Difficulty d : Difficulty.values()) {
            if (d.name().equals(value)) {
                return d;
            }
        }
        throw new InvalidParameterException(MSG_INVALID_SLOPE_DIFF + value);
    }

    /**
     * Parses a surface string, throwing if unrecognised.
     *
     * @param value the surface string from the file.
     * @return the matching {@link Surface}.
     * @throws InvalidParameterException if unrecognised.
     */
    static Surface parseSurface(final String value)
            throws InvalidParameterException {
        for (final Surface s : Surface.values()) {
            if (s.name().equals(value)) {
                return s;
            }
        }
        throw new InvalidParameterException(MSG_INVALID_SLOPE_SURF + value);
    }
}