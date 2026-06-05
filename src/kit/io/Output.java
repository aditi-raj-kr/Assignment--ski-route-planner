package kit.io;

import kit.model.SkiNode;

import java.util.List;

/**
 * Centralised output utility for the Skiroutenpl\u0430ner application. All
 * normal output is sent to {@code System.out}. This class must be the single
 * point of contact for console output so that test harnesses can rely on
 * consistent formatting.
 *
 * @author uiumq
 */
public final class Output {

    /**
     * Seconds contained in one hour; used by {@link #formatTime}.
     */
    private static final int SECONDS_PER_HOUR = 3600;

    /**
     * Seconds contained in one minute; used by {@link #formatTime}.
     */
    private static final int SECONDS_PER_MINUTE = 60;

    /**
     * Exception message for utility class instantiation.
     */
    private static final String UTILITY_CLASS_MSG = "Utility class.";

    /**
     * Format string for zero-padded HH:MM time output.
     */
    private static final String TIME_FORMAT = "%02d:%02d";

    /**
     * Index of the first element in a collection.
     */
    private static final int FIRST_INDEX = 0;

    /**
     * Space character used to separate node identifiers.
     */
    private static final char SPACE_CHAR = ' ';

    /**
     * Private constructor to prevent instantiation of this utility class.
     */
    private Output() {
        throw new UnsupportedOperationException(UTILITY_CLASS_MSG);
    }

    /**
     * Prints a single message followed by a newline to standard output.
     *
     * @param message the text to print; must not be {@code null}.
     */
    public static void printMessage(final String message) {
        System.out.println(message);
    }

    /**
     * Converts a time value given in seconds from midnight to a zero-padded
     * {@code HH:MM} string suitable for the list commands output.
     *
     * <p>
     * Examples: {@code 28800} &rarr; {@code "08:00"},
     * {@code 58500} &rarr; {@code "16:15"}.</p>
     *
     * @param totalSeconds the time in seconds from midnight.
     * @return the formatted time string in {@code HH:MM} format.
     */
    public static String formatTime(final int totalSeconds) {
        final int hours = totalSeconds / SECONDS_PER_HOUR;
        final int minutes = (totalSeconds % SECONDS_PER_HOUR) / SECONDS_PER_MINUTE;
        return String.format(TIME_FORMAT, hours, minutes);
    }

    /**
     * Prints the identifiers of the given node list as a single space-separated
     * line to standard output. Used by the {@code show route} command to
     * display remaining steps.
     *
     * @param nodes the ordered list of nodes whose IDs should be printed; must not be {@code null}; may be empty (prints a blank line).
     */
    public static void printRoute(final List<SkiNode> nodes) {
        final StringBuilder sb = new StringBuilder();
        for (int i = FIRST_INDEX; i < nodes.size(); i++) {
            if (i > FIRST_INDEX) {
                sb.append(SPACE_CHAR);
            }
            sb.append(nodes.get(i).getId());
        }
        System.out.println(sb);
    }
}
