package kit.handler;

import kit.exception.InvalidParameterException;
import kit.exception.SkiException;
import kit.main.PlannerContext;

/**
 * Handles the {@code reset preferences} command.
 * <p>
 * Clears all liked and disliked difficulty and surface preferences. The skill
 * level and goal are not affected. If a route is active it is re-planned from
 * the current position.
 * </p>
 *
 * @author uiumq
 */
public class ResetPreferencesHandler implements CommandHandler {

    /**
     * Expected number of arguments for the reset preferences command.
     */
    private static final int EXPECTED_ARGS_LENGTH = 0;

    /**
     * Error message for incorrect usage.
     */
    private static final String MSG_USAGE = "usage: reset preferences";

    /**
     * Executes the reset preferences command.
     *
     * @param args ignored (no arguments expected).
     * @param context the current planner state.
     * @throws SkiException never thrown by this handler.
     */
    @Override
    public void execute(final String[] args,
            final PlannerContext context) throws SkiException {
        if (args.length > EXPECTED_ARGS_LENGTH) {
            throw new InvalidParameterException(MSG_USAGE);
        }
        context.getProfile().resetPreferences();
        context.replanIfActive();
    }
}
