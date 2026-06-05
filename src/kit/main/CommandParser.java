package kit.main;

import kit.exception.InvalidParameterException;
import kit.exception.SkiException;
import kit.handler.CommandHandler;

import java.util.Map;

/**
 * Parses raw string input and delegates execution to the appropriate
 * {@link CommandHandler}.
 * <p>
 * Uses longest-prefix matching so that multi-word command keys such as
 * {@code "show route"} take precedence over shorter keys.
 * </p>
 *
 * @author uiumq
 */
public class CommandParser {

    /**
     * Initial maximum length for command matching.
     */
    private static final int INITIAL_MAX_LEN = 0;

    /**
     * Space character used to separate command from arguments.
     */
    private static final char SPACE_CHAR = ' ';

    /**
     * Exception message for unknown commands.
     */
    private static final String UNKNOWN_COMMAND_MSG = "unknown command";

    /**
     * Size of an empty array.
     */
    private static final int EMPTY_ARRAY_SIZE = 0;

    /**
     * Regex for matching whitespace characters.
     */
    private static final String WHITESPACE_REGEX = "\\s+";

    /**
     * Registered command handlers keyed by their command prefix.
     */
    private final Map<String, CommandHandler> handlers;

    /**
     * Constructs a CommandParser with the given handler map.
     *
     * @param handlers the map of command prefix to handler; must not be null.
     */
    public CommandParser(final Map<String, CommandHandler> handlers) {
        this.handlers = handlers;
    }

    /**
     * Parses the input line, resolves the longest matching command key, and
     * delegates to the corresponding handler.
     *
     * @param input the raw input line (may be whitespace-trimmed by the caller).
     * @param context the current planner state passed to the handler.
     * @throws SkiException if execution fails.
     * @throws InvalidParameterException if the command is unknown.
     */
    public void processInput(final String input,
            final PlannerContext context) throws SkiException {
        final String trimmed = input.trim();
        String matchedKey = null;
        int maxLen = INITIAL_MAX_LEN;

        for (final String key : handlers.keySet()) {
            if (trimmed.startsWith(key)) {
                final boolean fullMatch = trimmed.length() == key.length();
                final boolean spaceAfter = trimmed.length() > key.length()
                        && trimmed.charAt(key.length()) == SPACE_CHAR;
                if ((fullMatch || spaceAfter) && key.length() > maxLen) {
                    matchedKey = key;
                    maxLen = key.length();
                }
            }
        }

        if (matchedKey == null) {
            throw new InvalidParameterException(UNKNOWN_COMMAND_MSG);
        }
        final String remaining = trimmed.substring(matchedKey.length()).trim();
        final String[] args = remaining.isEmpty()
                ? new String[EMPTY_ARRAY_SIZE] : remaining.split(WHITESPACE_REGEX);
        handlers.get(matchedKey).execute(args, context);
    }
}
