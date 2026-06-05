package kit.handler;

import java.util.List;

import kit.exception.IllegalMoveException;
import kit.exception.InvalidParameterException;
import kit.exception.SkiException;
import kit.io.Output;
import kit.main.PlannerContext;
import kit.model.SkiNode;

/**
 * Handles the {@code show route} command.
 * <p>
 * Prints all remaining segments of the active route on one line, separated by
 * spaces. The final transit station is excluded from the display.
 * </p>
 *
 * @author uiumq
 */
public class ShowRouteHandler implements CommandHandler {

    /**
     * Expected number of arguments for the show route command.
     */
    private static final int EXPECTED_ARGS_LENGTH = 0;

    /**
     * Error message for incorrect usage.
     */
    private static final String MSG_USAGE = "usage: show route";

    /**
     * Error message when no active route is present.
     */
    private static final String MSG_NO_ROUTE = "no active route to show";

    /**
     * Executes the show route command.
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
        context.setLastCommandWasNext(false);
        final int stepIndex = context.getCurrentStepIndex();
        if (context.getActiveRoute().isFinished(stepIndex)) {
            throw new IllegalMoveException(MSG_NO_ROUTE);
        }
        final List<SkiNode> remaining
                = context.getActiveRoute().getRemainingDisplay(stepIndex);
        Output.printRoute(remaining);
    }
}