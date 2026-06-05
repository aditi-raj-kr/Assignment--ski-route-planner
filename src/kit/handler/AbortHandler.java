package kit.handler;

import kit.exception.IllegalMoveException;
import kit.exception.InvalidParameterException;
import kit.exception.SkiException;
import kit.io.Output;
import kit.main.PlannerContext;

/**
 * Handles the {@code abort} command.
 * <p>
 * Aborts the currently planned or in-progress route and removes the skier from
 * the ski area. Requires an active route; otherwise an error is thrown.
 * </p>
 *
 * @author uiumq
 */
public class AbortHandler implements CommandHandler {

    /**
     * Expected number of arguments for the abort command.
     */
    private static final int EXPECTED_ARGS_LENGTH = 0;

    /**
     * Error message for incorrect usage.
     */
    private static final String MSG_USAGE = "usage: abort";

    /**
     * Error message when no active route is present.
     */
    private static final String MSG_NO_ROUTE = "no active route to abort";

    /**
     * Success message when the route is aborted.
     */
    private static final String MSG_SUCCESS = "route aborted";

    /**
     * Executes the abort command.
     *
     * @param args ignored (no arguments expected).
     * @param context the current planner state.
     * @throws SkiException if no route is currently active.
     */
    @Override
    public void execute(final String[] args,
            final PlannerContext context) throws SkiException {
        
        if (args.length > EXPECTED_ARGS_LENGTH) {
            throw new InvalidParameterException(MSG_USAGE);
        }
        if (!context.hasActiveRoute()) {
            throw new IllegalMoveException(MSG_NO_ROUTE);
        }
        context.clearRoute();
        Output.printMessage(MSG_SUCCESS);
    }
}
