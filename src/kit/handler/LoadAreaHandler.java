package kit.handler;

import kit.exception.InvalidParameterException;
import kit.exception.SkiException;
import kit.io.SkiAreaParser;
import kit.main.PlannerContext;
import kit.model.SkiArea;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Paths;

/**
 * Handles the {@code load area <path>} command.
 * <p>
 * Reads the given file, prints its content verbatim to standard output, parses
 * and validates the ski area. If valid, the old area is replaced and any active
 * route is aborted. If invalid, an error is thrown and the old area is
 * preserved.
 * </p>
 *
 * @author uiumq
 */
public class LoadAreaHandler implements CommandHandler {

    /**
     * Minimum number of arguments for the load area command.
     */
    private static final int MIN_ARGS_LENGTH = 1;

    /**
     * Index of the path argument in the arguments array.
     */
    private static final int ARG_INDEX_PATH = 0;

    /**
     * Character used to join path segments.
     */
    private static final String PATH_SEPARATOR = " ";

    /**
     * Offset to get the last character of a string.
     */
    private static final int LAST_CHAR_OFFSET = 1;

    /**
     * Newline character.
     */
    private static final char NEWLINE_CHAR = '\n';

    /**
     * Error message for incorrect usage.
     */
    private static final String MSG_USAGE = "usage: load area <path>";

    /**
     * Prefix for the file read error message.
     */
    private static final String MSG_CANNOT_READ_PREFIX = "cannot read file: ";

    /**
     * Executes the load area command.
     *
     * @param args must contain exactly one element: the file path.
     * @param context the current planner state.
     * @throws SkiException if the path is missing, the file cannot be read, or the ski area is invalid.
     */
    @Override
    public void execute(final String[] args,
            final PlannerContext context) throws SkiException {
        if (args.length < MIN_ARGS_LENGTH || args[ARG_INDEX_PATH].isEmpty()) {
            throw new InvalidParameterException(MSG_USAGE);
        }
        final String filePath = String.join(PATH_SEPARATOR, args);
        final String content;
        try {
            content = Files.readString(
                    Paths.get(filePath), StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new InvalidParameterException(MSG_CANNOT_READ_PREFIX + filePath);
        }
        System.out.print(content);
        if (!content.isEmpty() && content.charAt(content.length() - LAST_CHAR_OFFSET) != NEWLINE_CHAR) {
            System.out.println();
        }
        final SkiArea newArea = SkiAreaParser.parse(content);
        context.setSkiArea(newArea);
    }
}
