package kit.handler;

import kit.exception.InvalidParameterException;
import kit.exception.SkiException;
import kit.main.PlannerContext;
import kit.model.Enums.Difficulty;
import kit.model.Enums.Surface;

/**
 * Handles the {@code dislike <difficulty>|<surface>} command.
 * <p>
 * Records a negative preference for a difficulty or surface. If the value was
 * previously liked it is moved atomically to disliked. If a route is active it
 * is re-planned from the current position.
 * </p>
 *
 * @author uiumq
 */
public class DislikeHandler implements CommandHandler {

    /**
     * Expected number of arguments for the dislike command.
     */
    private static final int EXPECTED_ARGS_LENGTH = 1;

    /**
     * Index of the value argument in the arguments array.
     */
    private static final int ARG_INDEX_VALUE = 0;

    /**
     * Error message for incorrect usage.
     */
    private static final String MSG_USAGE = "usage: dislike <difficulty>|<surface>";

    /**
     * Prefix for the unknown value error message.
     */
    private static final String MSG_UNKNOWN_PREFIX = "unknown difficulty or surface: ";

    /**
     * Executes the dislike command.
     *
     * @param args must contain exactly one element: a difficulty or surface name.
     * @param context the current planner state.
     * @throws SkiException if the argument is missing or not a recognised value.
     */
    @Override
    public void execute(final String[] args,
            final PlannerContext context) throws SkiException {
        if (args.length < EXPECTED_ARGS_LENGTH || args[ARG_INDEX_VALUE].isEmpty()) {
            throw new InvalidParameterException(MSG_USAGE);
        }
        if (args.length > EXPECTED_ARGS_LENGTH) {
            throw new InvalidParameterException(MSG_USAGE);
        }
        final String value = args[ARG_INDEX_VALUE].toUpperCase();
        if (applyDifficulty(value, context)) {
            context.replanIfActive();
            return;
        }
        if (applySurface(value, context)) {
            context.replanIfActive();
            return;
        }
        throw new InvalidParameterException(MSG_UNKNOWN_PREFIX + args[ARG_INDEX_VALUE]);
    }

    /**
     * Tries to parse {@code value} as a {@link Difficulty} and dislike it.
     *
     * @param value upper-cased token to match.
     * @param context the planner context.
     * @return {@code true} if the value was recognised and applied.
     */
    private static boolean applyDifficulty(final String value,
            final PlannerContext context) {
        for (final Difficulty d : Difficulty.values()) {
            if (d.name().equals(value)) {
                context.getProfile().dislikeDifficulty(d);
                return true;
            }
        }
        return false;
    }

    /**
     * Tries to parse {@code value} as a {@link Surface} and dislike it.
     *
     * @param value upper-cased token to match.
     * @param context the planner context.
     * @return {@code true} if the value was recognised and applied.
     */
    private static boolean applySurface(final String value,
            final PlannerContext context) {
        for (final Surface s : Surface.values()) {
            if (s.name().equals(value)) {
                context.getProfile().dislikeSurface(s);
                return true;
            }
        }
        return false;
    }
}
